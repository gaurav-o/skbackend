package com.splitkaro.repository;

import com.splitkaro.entity.Notification;
import com.splitkaro.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findAllByUserOrderByCreatedAtDesc(User user);
    long countByUserAndIsReadFalse(User user);
    List<Notification> findAllByReferenceIdAndUser(Long referenceId, User user);
}