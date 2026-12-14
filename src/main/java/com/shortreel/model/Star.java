package com.shortreel.model;

import jakarta.persistence.*;

/**
 * An actor/star profile. Did not exist anywhere in this project before the
 * admin/upload tool's data-model work — the real client's star-homepage
 * and voting endpoints (StarBehaviorController, HomeDiscoveryController's
 * cmsGroupDetailByStarId) were built as placeholders with nothing behind
 * them precisely because this entity was missing.
 *
 * v1 scope note: this entity exists so it CAN be modeled/queried, but
 * admin CRUD screens for managing stars are explicitly phase 2 (per the
 * admin/upload requirements doc) — no /admin/stars controller yet.
 */
@Entity
@Table(name = "star")
public class Star {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(length = 4000)
    private String bio;

    private String photoUrl;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
}
