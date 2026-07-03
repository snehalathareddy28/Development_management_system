package com.devops.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String username;
    @Column(nullable = false)
    private String passwordHash; // BCrypt
    private String email;
    @Enumerated(EnumType.STRING)
    private Role role = Role.VIEWER;
    private LocalDateTime createdAt = LocalDateTime.now();

    public enum Role { ADMIN, DEVELOPER, VIEWER }
}