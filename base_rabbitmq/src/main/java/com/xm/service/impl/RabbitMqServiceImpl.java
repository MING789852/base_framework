package com.xm.service.impl;

import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.util.StrUtil;
import com.xm.advice.exception.exception.CommonException;
import com.xm.core.rabbitmq.*;
import com.xm.util.id.SnowIdUtil;
import com.xm.util.lock.LockUtil;
import com.xm.util.rabbitmq.RabbitMqRegister;
import com.xm.util.retry.RetryUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

/**
 * RabbitMQ 动态监听服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RabbitMqServiceImpl implements RabbitMqService {

    private final RabbitAdmin rabbitAdmin;
    private final ConnectionFactory connectionFactory;

    private final Map<String, MessageListenerContainerResult> listenerContainerMap = new ConcurrentHashMap<>();

    /**
     * 内部方法：安全声明队列（防止 PRECONDITION_FAILED 错误）
     */
    private Queue safeDeclareQueue(String queueName, Map<String, Object> arguments) {
        // 1. 先检查远程属性
        Properties props = rabbitAdmin.getQueueProperties(queueName);
        Queue queue = new Queue(queueName, true, false, false, arguments);

        if (props == null) {
            // 2. 不存在才创建
            rabbitAdmin.declareQueue(queue);
            log.info("【消息队列】创建新队列成功: {}", queueName);
        } else {
            // 3. 已存在则跳过，避免参数不一致导致报错
            log.debug("【消息队列】队列 {} 已存在，跳过声明以确保幂等", queueName);
        }
        return queue;
    }

    /**
     * 内部方法：安全声明交换机
     */
    private DirectExchange safeDeclareExchange(String exchangeName) {
        DirectExchange exchange = new DirectExchange(exchangeName, true, false);
        rabbitAdmin.declareExchange(exchange); // Exchange 声明在 RabbitMQ 协议中天然幂等
        return exchange;
    }

    @Override
    public void deleteListener(String queueName, String exchangeName, String routingKey) {
        String key = StrUtil.format("addDirectListener:{}#{}#{}", exchangeName, queueName, routingKey);
        LockUtil.lock(key, () -> {
            MessageListenerContainerResult result = listenerContainerMap.get(key);
            if (result != null) {
                // 高可用：必须调用 destroy() 彻底释放 160 核服务器的线程与内存资源
                if (result.getHandler() != null) {
                    result.getHandler().stop();
                    result.getHandler().destroy();
                }
                if (result.getDeadLetterHandler() != null) {
                    result.getDeadLetterHandler().stop();
                    result.getDeadLetterHandler().destroy();
                }

                // 清理 RabbitMQ 物理资源
                rabbitAdmin.deleteQueue(result.getQueue().getName());
                rabbitAdmin.deleteExchange(result.getExchange().getName());
                rabbitAdmin.removeBinding(result.getBinding());

                rabbitAdmin.deleteQueue(result.getXDeadLetterQueue().getName());
                rabbitAdmin.deleteExchange(result.getXDeadLetterExchange().getName());
                rabbitAdmin.removeBinding(result.getXxDeadLetterBinding());

                listenerContainerMap.remove(key);
                log.info("【注销消息队列】成功，Key: {}", key);
            }
            return null;
        }, (e) -> {
            throw new CommonException(e.getMessage());
        });
    }

    @Override
    public void addListener(RabbitMqRegister register) {
        RabbitMqParams params = register.getParams();
        String exchangeName = register.getExchangeName();
        String queueName = register.getQueueName();
        String routingKey = register.getRoutingKey();
        RabbitMqActionListener listener = register.getListener();
        if (params == null) throw new CommonException("params不能为空");

        String key = StrUtil.format("addDirectListener:{}#{}#{}", exchangeName, queueName, routingKey);
        LockUtil.lock(key, () -> {
            MessageListenerContainerResult result = listenerContainerMap.get(key);
            if (result == null) {
                // --- 1. 死信资源安全声明 ---
                String xExName = "xDeadLetter_" + exchangeName;
                String xQueueName = "xDeadLetter_" + queueName;
                String xRoutingKey = "xDeadLetter_" + routingKey;

                Queue xQueue = safeDeclareQueue(xQueueName, null);
                DirectExchange xExchange = safeDeclareExchange(xExName);
                Binding xBinding = BindingBuilder.bind(xQueue).to(xExchange).with(xRoutingKey);
                rabbitAdmin.declareBinding(xBinding);

                // --- 2. 业务资源安全声明 ---
                Map<String, Object> args = new HashMap<>();
                args.put("x-dead-letter-exchange", xExName);
                args.put("x-dead-letter-routing-key", xRoutingKey);

                Queue queue = safeDeclareQueue(queueName, args);
                DirectExchange exchange = safeDeclareExchange(exchangeName);
                Binding binding = BindingBuilder.bind(queue).to(exchange).with(routingKey);
                rabbitAdmin.declareBinding(binding);

                // --- 3. 创建消费者容器 (主队列与死信) ---
                SimpleMessageListenerContainer handler = createContainer(queueName, params, listener, false);
                SimpleMessageListenerContainer deadHandler = createContainer(xQueueName, params, listener, true);

                handler.start();
                deadHandler.start();

                // --- 4. 封装结果 ---
                MessageListenerContainerResult container = new MessageListenerContainerResult();
                container.setHandler(handler);
                container.setDeadLetterHandler(deadHandler);
                container.setXDeadLetterExchange(xExchange);
                container.setXDeadLetterQueue(xQueue);
                container.setXxDeadLetterBinding(xBinding);
                container.setBinding(binding);
                container.setQueue(queue);
                container.setExchange(exchange);

                listenerContainerMap.put(key, container);
                log.info("\n【注册消息队列监听】成功\nKey: {}\nexchangeName: {}\nqueueName: {}\nroutingKey: {}\n", key, exchangeName, queueName, routingKey);
            }
            return "";
        }, (e) -> {
            throw new CommonException(ExceptionUtil.stacktraceToString(e));
        });
    }

    private SimpleMessageListenerContainer createContainer(String qName, RabbitMqParams params, RabbitMqActionListener listener, boolean isDead) {
        SimpleMessageListenerContainer container = new SimpleMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.setQueueNames(qName);

        RetryTemplate retry = isDead ?
                (params.getDeadLetterRetryParams() != null ? RetryUtil.getRetryTemplate(params.getDeadLetterRetryParams(), "死信重试") : null) :
                (params.getHandlerRetryParams() != null ? RetryUtil.getRetryTemplate(params.getHandlerRetryParams(), "业务重试") : null);

        // 核心：适配器必须手动注入 messageConverter 才能正确处理 RabbitMqMsg 泛型
        RabbitMqListenerAdapter adapter = new RabbitMqListenerAdapter(listener, isDead, retry);
        adapter.setMessageConverter(rabbitAdmin.getRabbitTemplate().getMessageConverter());

        container.setMessageListener(adapter);
        container.setConcurrentConsumers(params.getConcurrentConsumers());
        container.setMaxConcurrentConsumers(params.getMaxConcurrentConsumers());
        container.setPrefetchCount(params.getPrefetchCount());
        container.setAcknowledgeMode(AcknowledgeMode.MANUAL);
        return container;
    }

    @Override
    public void convertAndSend(String exchangeName, String routingKey, RabbitMqMsg<?> msg) {
        if (StrUtil.isBlank(msg.getId())) msg.setId(SnowIdUtil.getSnowId());
        rabbitAdmin.getRabbitTemplate().convertAndSend(exchangeName, routingKey, msg, new CorrelationData(msg.getId()));
    }
}