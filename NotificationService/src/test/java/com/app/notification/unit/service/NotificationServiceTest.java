package com.app.notification.unit.service;

import com.app.core.entity.event.NotificationEvent;
import com.app.notification.dao.NotificationRepository;
import com.app.notification.model.Notification;
import com.app.notification.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private NotificationService notificationService;

    private Notification notification;
    private NotificationEvent notificationEvent;

    @BeforeEach
    void setUp(){
        notificationEvent = new NotificationEvent(1L, "new notification", 1L);
        notification = new Notification(1L, 1L,  "new notification", true);

    }

    @Test
    void testAdd(){
        when(notificationRepository.save(any(Notification.class))).thenReturn(notification);
        Notification newNotification = notificationService.add(notificationEvent);
        assertEquals("new notification" , newNotification.getMessage());
        assertEquals(1L,newNotification.getTransactionId());

    }

    @Test
    void testGetNotificationsByUserId(){

        when(notificationRepository.findByUserId(1L)).thenReturn(List.of(notification));
        List<String> notificationList = notificationService.getNotificationsByUserId(1L);
        assertEquals("new notification",notificationList.get(0) );
    }

}
