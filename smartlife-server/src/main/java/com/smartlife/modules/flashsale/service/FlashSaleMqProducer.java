package com.smartlife.modules.flashsale.service;

import com.smartlife.config.SmartLifeProperties;
import com.smartlife.modules.flashsale.dto.FlashSalePurchaseMessage;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class FlashSaleMqProducer {

    private final RabbitTemplate rabbitTemplate;
    private final SmartLifeProperties properties;

    public FlashSaleMqProducer(RabbitTemplate rabbitTemplate, SmartLifeProperties properties) {
        this.rabbitTemplate = rabbitTemplate;
        this.properties = properties;
    }

    public void sendPurchaseMessage(FlashSalePurchaseMessage message) {
        rabbitTemplate.convertAndSend(
                properties.getFlashsale().getExchange(),
                properties.getFlashsale().getRoutingKey(),
                message
        );
    }
}
