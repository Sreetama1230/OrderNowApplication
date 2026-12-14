package com.app.notification.controller;


import com.app.notification.jwt.dto.JwtUserPrincipal;
import com.app.notification.service.NotificationService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/notification")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public List<String> getNotifications(@AuthenticationPrincipal JwtUserPrincipal jwtUserPrincipal){
        return notificationService.getNotificationsByUserId(jwtUserPrincipal.getUserId());
    }
}
