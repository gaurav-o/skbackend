package com.splitkaro.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String phone;

    @Column(nullable = false)
    private String name;

    private String profilePicUrl;

    @Column(nullable = false)
    private String password;

    private boolean isActive = true;

    private LocalDateTime lastLoginAt;

    private LocalDateTime createdAt = LocalDateTime.now();
}