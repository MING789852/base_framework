package com.xm.core.rabbitmq;

import com.xm.util.retry.params.RetryParams;
import lombok.Data;

@Data
public class RabbitMqParams {
    private int concurrentConsumers=1;
    private int maxConcurrentConsumers=5;
    private int prefetchCount=100;

    private RetryParams handlerRetryParams=new RetryParams();
    private RetryParams deadLetterRetryParams;
}
