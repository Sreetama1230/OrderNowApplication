package com.app.product.kafka.service.producer;

import com.app.core.entity.event.NotificationEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class NotificationEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String topic;

    Logger logger = LoggerFactory.getLogger(NotificationEventProducer.class);

    public NotificationEventProducer(KafkaTemplate<String, Object> kafkaTemplate,
                                     @Value("${app.kafka.topic.notification-sent}")	String topic) {
        super();
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void publishNotificationEvent(NotificationEvent event) {
        kafkaTemplate.send(topic , String.valueOf(event.getTransactionId())
                , event).whenComplete((result , exception)->{
            if(exception != null) {
                logger.error(exception.getMessage());
            }else {
                logger.info("published a notification for transaction id:  "+event.getTransactionId());
            }
        });


    }
}
