package com.splitkaro.controller;

import com.splitkaro.entity.Notification;
import com.splitkaro.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notification")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public ResponseEntity<List<Notification>> getNotifications(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(notificationService.getNotifications(userDetails.getUsername()));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Long> getUnreadCount(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(notificationService.getUnreadCount(userDetails.getUsername()));
    }

    @PutMapping("/mark-read")
    public ResponseEntity<Void> markRead(
            @RequestBody Map<String, Object> body,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long id = Long.valueOf(body.get("id").toString());
        notificationService.markOneRead(id, userDetails.getUsername());
        return ResponseEntity.ok().build();
    }
    @PostMapping("/remind")
    public ResponseEntity<?> sendReminder(@RequestBody Map<String, Object> body, Principal principal) {
        String toPhone = body.get("toPhone").toString();
        String message = body.get("message").toString();
        Long expenseId = body.get("expenseId") != null ? Long.valueOf(body.get("expenseId").toString()) : null;
        notificationService.sendReminderByPhone(toPhone, message, expenseId);
        return ResponseEntity.ok().build();
    }

}