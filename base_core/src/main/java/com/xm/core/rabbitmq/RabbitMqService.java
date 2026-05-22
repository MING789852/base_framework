package com.xm.core.rabbitmq;

import com.xm.util.rabbitmq.RabbitMqRegister;

public interface RabbitMqService{
    void deleteListener(String queueName, String exchangeName, String routingKey);
    void addListener(RabbitMqRegister register);
    void convertAndSend(String exchangeName, String routingKey, RabbitMqMsg<?> msg);
}
