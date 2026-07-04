package com.smartlife.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfiguration {

    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public org.springframework.amqp.rabbit.core.RabbitTemplate rabbitTemplate(
            ConnectionFactory connectionFactory,
            Jackson2JsonMessageConverter messageConverter
    ) {
        org.springframework.amqp.rabbit.core.RabbitTemplate rabbitTemplate =
                new org.springframework.amqp.rabbit.core.RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(messageConverter);
        return rabbitTemplate;
    }

    @Bean
    public DirectExchange flashSaleExchange(SmartLifeProperties properties) {
        return new DirectExchange(properties.getFlashsale().getExchange(), true, false);
    }

    @Bean
    public Queue flashSaleQueue(SmartLifeProperties properties) {
        return new Queue(properties.getFlashsale().getQueueName(), true);
    }

    @Bean
    public Binding flashSaleBinding(
            Queue flashSaleQueue,
            DirectExchange flashSaleExchange,
            SmartLifeProperties properties
    ) {
        return BindingBuilder.bind(flashSaleQueue)
                .to(flashSaleExchange)
                .with(properties.getFlashsale().getRoutingKey());
    }
}
