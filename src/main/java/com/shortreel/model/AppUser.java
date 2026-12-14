package com.shortreel.model;

import jakarta.persistence.*;

@Entity
@Table(name = "app_user")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String deviceOrAccountId;

    private int coinBalance = 120; // matches the frontend prototype's starting balance

    private boolean vip = false;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getDeviceOrAccountId() { return deviceOrAccountId; }
    public void setDeviceOrAccountId(String deviceOrAccountId) { this.deviceOrAccountId = deviceOrAccountId; }
    public int getCoinBalance() { return coinBalance; }
    public void setCoinBalance(int coinBalance) { this.coinBalance = coinBalance; }
    public boolean isVip() { return vip; }
    public void setVip(boolean vip) { this.vip = vip; }
}
