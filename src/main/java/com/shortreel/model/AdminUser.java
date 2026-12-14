package com.shortreel.model;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * Login identity for the internal admin/upload tool — entirely separate
 * from {@link AppUser} (the mobile client's account model) and from its
 * auth (device/session tokens + the request-signing handshake). AdminUser
 * authenticates with a username/password and gets back a JWT; see
 * com.shortreel.security.admin.*.
 *
 * v1 scope: a single flat Admin role, no granular permissions (phase 2).
 */
@Entity
@Table(name = "admin_user")
public class AdminUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    /** BCrypt hash — never the raw password. */
    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
