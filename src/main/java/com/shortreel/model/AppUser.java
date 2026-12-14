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

    // PLACEHOLDER: the researched client has a full coin economy (sign-in
    // bonuses, task rewards, per-episode prices) but we never captured the
    // server's actual starting balance or pricing — only that the wire
    // contract uses a `price` (long) field per UnlockPaidVideoRequestDto.
    // Pick real values when you decide your own economy.
    private int coinBalance = 0;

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
