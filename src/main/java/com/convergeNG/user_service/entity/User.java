package com.convergeNG.user_service.entity;

// import java.security.Timestamp;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

import com.convergeNG.user_service.entity.enums.UserStatus;
import com.convergeNG.user_service.entity.enums.UserRole;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "users")
public class User implements java.io.Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private String first_name;
    private String last_name;
    @Column(unique = true)
    private String email;
    @JsonIgnore
    private String password;
    private String bvn;
    private String nin;
    private String postalCode;
    // OAuth2 fields
    @Column(name = "provider")
    private String provider; // GOOGLE, LOCAL, etc.

    @Column(name = "provider_id")
    private String providerId; // Google user ID
    @Column(name = "email_verified")
    private Boolean emailVerified = false;
    private String address;
    private String profile_image;
    private String phone_number;
    private String country;
    private String state;
    private String lga;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserStatus status = UserStatus.ACTIVE;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role = UserRole.USER;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // Constructor for OAuth users
    public User(String email, String firstName, String lastName, String provider,
            String providerId, String profilePictureUrl, Boolean emailVerified) {
        this.email = email;
        this.first_name = firstName;
        this.last_name = lastName;
        this.provider = provider;
        this.providerId = providerId;
        this.profile_image = profilePictureUrl;
        this.emailVerified = emailVerified;
        this.username = email; // Use email as username for OAuth users
        this.country = "Nigeria"; // Default country
        this.state = "Lagos"; // Default state
        this.lga = "Ikeja"; // Default LGA
        this.address = "Not provided"; // Default address
    }

}