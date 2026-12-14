package com.shortreel.model;

import jakarta.persistence.*;
import java.time.Instant;

/** This project's own session model — the real app's actual session-store internals were never observable from the client side. */
@Entity
@Table(name = "device_session")
public class DeviceSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long appUserId;

    private String deviceId;
    private String deviceModel;
    private String system;
    private String loginPlatform;
    private String fcmToken;

    @Column(nullable = false, unique = true)
    private String sessionToken;

    private boolean master = false;
    private boolean revoked = false;
    private Instant lastActiveTime = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getAppUserId() { return appUserId; }
    public void setAppUserId(Long appUserId) { this.appUserId = appUserId; }
    public String getDeviceId() { return deviceId; }
    public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
    public String getDeviceModel() { return deviceModel; }
    public void setDeviceModel(String deviceModel) { this.deviceModel = deviceModel; }
    public String getSystem() { return system; }
    public void setSystem(String system) { this.system = system; }
    public String getLoginPlatform() { return loginPlatform; }
    public void setLoginPlatform(String loginPlatform) { this.loginPlatform = loginPlatform; }
    public String getFcmToken() { return fcmToken; }
    public void setFcmToken(String fcmToken) { this.fcmToken = fcmToken; }
    public String getSessionToken() { return sessionToken; }
    public void setSessionToken(String sessionToken) { this.sessionToken = sessionToken; }
    public boolean isMaster() { return master; }
    public void setMaster(boolean master) { this.master = master; }
    public boolean isRevoked() { return revoked; }
    public void setRevoked(boolean revoked) { this.revoked = revoked; }
    public Instant getLastActiveTime() { return lastActiveTime; }
    public void setLastActiveTime(Instant lastActiveTime) { this.lastActiveTime = lastActiveTime; }
}
