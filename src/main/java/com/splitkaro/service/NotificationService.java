package com.splitkaro.service;

import com.splitkaro.entity.Notification;
import com.splitkaro.entity.User;
import com.splitkaro.repository.NotificationRepository;
import com.splitkaro.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public void createNotification(User user, Notification.NotificationType type,
                                   String message, Long referenceId) {
        Notification notification = Notification.builder()
                .user(user)
                .type(type)
                .message(message)
                .referenceId(referenceId)
                .isRead(false)
                .build();
        notificationRepository.save(notification);
    }

    public void sendReminder(Long toUserId, String message) {
        User toUser = userRepository.findById(toUserId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        createNotification(toUser, Notification.NotificationType.REMINDER, message, null);
    }

    public List<Notification> getNotifications(String phone) {
        User user = userRepository.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return notificationRepository.findAllByUserOrderByCreatedAtDesc(user);
    }

    public long getUnreadCount(String phone) {
        User user = userRepository.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return notificationRepository.countByUserAndIsReadFalse(user);
    }

    public void markAllRead(String phone) {
        User user = userRepository.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("User not found"));
        List<Notification> notifications =
                notificationRepository.findAllByUserOrderByCreatedAtDesc(user);
        notifications.forEach(n -> n.setIsRead(true));
        notificationRepository.saveAll(notifications);
    }

    public void sendReminderByPhone(String phone, String message, Long expenseId) {
        User toUser = userRepository.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("User not found"));
        createNotification(toUser, Notification.NotificationType.REMINDER, message, expenseId);
    }

    public void markReadByReferenceId(Long referenceId, User user) {
        List<Notification> notifications =
                notificationRepository.findAllByReferenceIdAndUser(referenceId, user);
        notifications.forEach(n -> n.setIsRead(true));
        notificationRepository.saveAll(notifications);
    }

    public void markOneRead(Long id, String phone) {
        notificationRepository.findById(id).ifPresent(n -> {
            n.setIsRead(true);
            notificationRepository.save(n);
        });
    }
}