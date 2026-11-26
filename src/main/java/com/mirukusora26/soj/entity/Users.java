package com.mirukusora26.soj.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
public class Users {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(length = 6, nullable = false, unique = true)
    private String name;

    @Column(nullable = false)
    private String passwordHash;

    @Column(length = 10)
    @Enumerated(EnumType.STRING)
    private UserRoles role;

    private boolean isActive;

    private LocalDateTime lastLoginAt;

    private int submissionCount;
}

enum UserRoles {
    ADMIN,
    STUDENT,
    TEACHER,
}
