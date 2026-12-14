package com.shortreel.service;

import com.shortreel.dto.*;
import com.shortreel.model.AppUser;
import com.shortreel.model.DeviceSession;
import com.shortreel.repository.AppUserRepository;
import com.shortreel.repository.DeviceSessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Backs every /quint/auth/*, /user/mobile/*, and /user/mobileBind/* endpoint.
 * This is entirely this project's own design: the real app's actual
 * SMS/email-captcha provider, token format, and session-store internals
 * were never observable from the client side (we only ever saw request/
 * response shapes). Captcha send/check here always succeeds — there is no
 * real SMS/email integration — which is an explicitly-flagged placeholder,
 * not a captured behavior.
 */
@Service
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final DeviceSessionRepository sessionRepository;

    public AuthService(AppUserRepository appUserRepository, DeviceSessionRepository sessionRepository) {
        this.appUserRepository = appUserRepository;
        this.sessionRepository = sessionRepository;
    }

    @Transactional
    public LoginInfoDto loginOrRegister(String identityKey, String deviceId, String loginPlatform) {
        boolean[] isNew = {false};
        AppUser user = appUserRepository.findByDeviceOrAccountId(identityKey).orElseGet(() -> {
            isNew[0] = true;
            AppUser u = new AppUser();
            u.setDeviceOrAccountId(identityKey);
            u.setNewUser(true);
            return appUserRepository.save(u);
        });

        DeviceSession session = new DeviceSession();
        session.setAppUserId(user.getId());
        session.setDeviceId(deviceId);
        session.setLoginPlatform(loginPlatform);
        session.setSessionToken(UUID.randomUUID().toString());
        sessionRepository.save(session);

        LoginInfoDto dto = new LoginInfoDto();
        dto.token = session.getSessionToken();
        dto.userInfo = toUserInfoDto(user);
        return dto;
    }

    public BaseEntryDto sendCaptcha() {
        // Placeholder: no real SMS/email provider wired up. Always "succeeds".
        return BaseEntryDto.ok();
    }

    public BaseEntryDto checkCaptcha(String submittedCode) {
        // Placeholder: accepts any non-blank code. The real app's actual
        // captcha verification (provider, code length/expiry) was never observed.
        BaseEntryDto d = BaseEntryDto.ok();
        if (submittedCode == null || submittedCode.isBlank()) {
            d.code = "1";
            d.message = "invalid captcha";
        }
        return d;
    }

    public MobileQueryDto queryMobile(String mobile) {
        MobileQueryDto dto = new MobileQueryDto();
        var existing = appUserRepository.findByDeviceOrAccountId(mobile);
        dto.isExist = existing.isPresent();
        dto.isPwd = false;
        dto.isVerifyAccount = existing.isPresent();
        existing.ifPresent(u -> {
            dto.userId = u.getId();
            dto.nickName = u.getNickName();
            dto.avatar = u.getHeadImgUrl();
        });
        return dto;
    }

    @Transactional
    public BaseEntryDto resetPassword(String identityKey) {
        // This project has no password storage yet (login is token-based,
        // not password-based) — acknowledges the request without changing state.
        return BaseEntryDto.ok();
    }

    public DeviceManagerDto loggedInDevices(Long appUserId) {
        List<DeviceSession> sessions = sessionRepository.findByAppUserIdAndRevokedFalse(appUserId);
        DeviceManagerDto dto = new DeviceManagerDto();
        dto.deviceLimit = 5; // placeholder — real per-plan device limit was never captured
        dto.devices = sessions.stream().map(s -> {
            DeviceDto d = new DeviceDto();
            d.deviceId = s.getDeviceId();
            d.deviceModel = s.getDeviceModel();
            d.system = s.getSystem();
            d.loginPlatform = s.getLoginPlatform();
            d.lastActiveTime = s.getLastActiveTime().toString();
            d.currentDevice = s.isMaster();
            return d;
        }).collect(Collectors.toList());
        dto.isMaster = sessions.stream().anyMatch(DeviceSession::isMaster) ? 1 : 0;
        return dto;
    }

    @Transactional
    public BaseEntryDto logoutByDeviceId(Long appUserId, String deviceId) {
        sessionRepository.findByAppUserIdAndRevokedFalse(appUserId).stream()
                .filter(s -> s.getDeviceId() != null && s.getDeviceId().equals(deviceId))
                .forEach(s -> { s.setRevoked(true); sessionRepository.save(s); });
        return BaseEntryDto.ok();
    }

    @Transactional
    public BaseEntryDto logoutSession(String sessionToken) {
        sessionRepository.findBySessionToken(sessionToken).ifPresent(s -> {
            s.setRevoked(true);
            sessionRepository.save(s);
        });
        return BaseEntryDto.ok();
    }

    public String refresh(String sessionToken) {
        return sessionRepository.findBySessionToken(sessionToken)
                .map(DeviceSession::getSessionToken)
                .orElseThrow(() -> new NoSuchElementException("unknown session"));
    }

    @Transactional
    public BaseEntryDto cancelAccount(Long appUserId) {
        // Placeholder: real account-deletion flow (grace period, data purge
        // policy) was never captured; this just acknowledges the request.
        return BaseEntryDto.ok();
    }

    public CheckVipSubscribeDto checkVipSubscription(AppUser user) {
        CheckVipSubscribeDto dto = new CheckVipSubscribeDto();
        dto.hasActiveSubscription = user.isVip();
        dto.subscriptionType = user.isVip() ? "coin_wallet_vip" : null;
        dto.canCancel = user.isVip() ? "true" : "false";
        return dto;
    }

    private UserInfoDto toUserInfoDto(AppUser user) {
        UserInfoDto dto = new UserInfoDto();
        dto.userId = user.getId() == null ? null : user.getId().intValue();
        dto.nickName = user.getNickName();
        dto.headImgUrl = user.getHeadImgUrl();
        dto.newUser = user.isNewUser();
        dto.userAccountInfo = new UserInfoDto.UserAccountInfoDto();
        dto.userAccountInfo.coinCount = (long) user.getCoinBalance();
        dto.userVipInfo = new UserInfoDto.UserVipInfoDto();
        dto.userVipInfo.vipLevel = user.getVipLevel();
        dto.userVipInfo.status = user.isVip() ? 1 : 0;
        return dto;
    }
}
