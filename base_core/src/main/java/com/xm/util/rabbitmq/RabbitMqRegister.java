package com.xm.util.rabbitmq;

import com.xm.core.rabbitmq.RabbitMqActionListener;
import com.xm.core.rabbitmq.RabbitMqParams;
import lombok.Data;

@Data
public class RabbitMqRegister {
    private final String queueName;
    private final String exchangeName;
    private final String routingKey;
    private final RabbitMqActionListener listener;
    private RabbitMqParams params;
    private RabbitMqExchangeType exchangeType;


    public RabbitMqRegister(String queueName, String exchangeName, String routingKey, RabbitMqActionListener listener) {
        this.queueName = queueName;
        this.exchangeName = exchangeName;
        this.routingKey = routingKey;
        this.listener = listener;
        this.exchangeType = RabbitMqExchangeType.Direct_Exchange;
        this.params = new RabbitMqParams();
    }

    public RabbitMqRegister(String queueName, String exchangeName, String routingKey, RabbitMqActionListener listener, RabbitMqParams params) {
        this.queueName = queueName;
        this.exchangeName = exchangeName;
        this.routingKey = routingKey;
        this.listener = listener;
        this.exchangeType = RabbitMqExchangeType.Direct_Exchange;
        this.params = params;
    }
}
