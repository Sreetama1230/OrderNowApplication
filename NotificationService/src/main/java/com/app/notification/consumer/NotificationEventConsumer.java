package com.app.notification.consumer;

import com.app.core.entity.event.NotificationEvent;

import com.app.notification.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class NotificationEventConsumer {

    @Autowired
    private NotificationService notificationService;

    @KafkaListener(groupId = "${spring.kafka.consumer.group-id}", topics = { "${app.kafka.topic.notification-sent}" })
    public void consume(NotificationEvent notificationEvent){

        notificationService.add(notificationEvent);

    }
}
