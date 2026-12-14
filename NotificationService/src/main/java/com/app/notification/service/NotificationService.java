package com.app.notification.service;

import com.app.core.entity.event.NotificationEvent;
import com.app.notification.dao.NotificationRepository;
import com.app.notification.model.Notification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {
    @Autowired
    private NotificationRepository notificationRepository;

    public Notification add(NotificationEvent notificationEvent){
     Notification newNotification= convertToNotification(notificationEvent);
        return notificationRepository.save(newNotification);
    }

    public List<String> getNotificationsByUserId(Long userId){
     List<Notification> notifications =     notificationRepository.findByUserId(userId);
     return notifications.stream().map(Notification::getMessage).toList();
    }

    public static Notification convertToNotification(NotificationEvent notificationEvent){
        return new Notification(notificationEvent.getUserId(),
                notificationEvent.getTransactionId(), notificationEvent.getMessage()
                ,true);
    }

}
