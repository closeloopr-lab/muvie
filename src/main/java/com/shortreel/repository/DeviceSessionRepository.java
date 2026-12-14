package com.shortreel.repository;

import com.shortreel.model.DeviceSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeviceSessionRepository extends JpaRepository<DeviceSession, Long> {
    List<DeviceSession> findByAppUserIdAndRevokedFalse(Long appUserId);
    Optional<DeviceSession> findBySessionToken(String sessionToken);
}
