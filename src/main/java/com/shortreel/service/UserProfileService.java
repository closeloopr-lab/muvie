package com.shortreel.service;

import com.shortreel.dto.*;
import com.shortreel.model.AppUser;
import com.shortreel.repository.AppUserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

/**
 * Backs the /quint/user/email/*, /quint/user/mobile/email/*, /quint/user/
 * coinAgency/captcha/*, /quint/user/facebookBind/*, /quint/user/interest/*,
 * /quint/user/loginReward/*, /quint/user/popup/*, /quint/user/shield/*,
 * /quint/user/qrcode/*, and /quint/user/uid2/* endpoints. All business logic
 * here is this project's own design — these are read-light "info/config"
 * endpoints in the real app and we never observed their actual server-side
 * contents, only the client POJOs they deserialize into.
 */
@Service
public class UserProfileService {

    private final AppUserRepository appUserRepository;
    private final AuthService authService;

    public UserProfileService(AppUserRepository appUserRepository, AuthService authService) {
        this.appUserRepository = appUserRepository;
        this.authService = authService;
    }

    @Transactional
    public LoginInfoDto emailLoginOrRegister(String email, String deviceId) {
        return authService.loginOrRegister("email:" + email, deviceId, "email");
    }

    public List<ThirdLoginBeanDto> checkEmailExists(String email) {
        // Real response is a list of linked third-party login methods for
        // this email; we have no third-party-link table, so this always
        // reports none linked.
        return List.of();
    }

    public List<HistoryLoginAccountDto> emailLoginHistory(Long userId) {
        return List.of(); // placeholder — no login-history table in this project
    }

    public BaseEntryDto resetEmailPassword(String email) {
        return BaseEntryDto.ok();
    }

    public Boolean checkFacebookLogin(String facebookId) {
        return appUserRepository.findByDeviceOrAccountId("facebook:" + facebookId).isPresent();
    }

    public List<ContentPreferenceDto> myInterestLabels() {
        return List.of(); // placeholder — no content-taxonomy/label catalog built
    }

    public BaseEntryDto setInterest() {
        return BaseEntryDto.ok();
    }

    public UserLoginAwardInfoDto loginReward(Long userId) {
        UserLoginAwardInfoDto dto = new UserLoginAwardInfoDto();
        dto.needPopup = false;
        dto.rewardNum = 0;
        dto.rewardType = 0;
        return dto;
    }

    public BaseEntryDto ackLoginRewardPopup() {
        return BaseEntryDto.ok();
    }

    @Transactional
    public BaseEntryDto receiveLoginReward(Long userId) {
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("unknown userId"));
        user.setCoinBalance(user.getCoinBalance()); // placeholder: real reward amount never captured, award 0
        appUserRepository.save(user);
        return BaseEntryDto.ok();
    }

    public PhoneNumCheckEmailDto checkPhoneEmail(String mobile) {
        PhoneNumCheckEmailDto dto = new PhoneNumCheckEmailDto();
        dto.hasEmail = false;
        return dto;
    }

    public List<AppPopupInfoConfigDto> popupInfo() {
        return List.of();
    }

    public DetailVipPromoLabelDto expiredVipDiscountInfo() {
        DetailVipPromoLabelDto dto = new DetailVipPromoLabelDto();
        dto.showPromo = false;
        return dto;
    }

    public AppLocationPopupResponseDto locationHomePopup() {
        AppLocationPopupResponseDto dto = new AppLocationPopupResponseDto();
        dto.showPopup = false;
        return dto;
    }

    public Boolean locationVpnCheck() {
        return false; // placeholder — real VPN-detection logic never observed
    }

    public String qrcodeContent(String path) {
        return "shortreel://this-project/" + path;
    }

    public BaseEntryDto setShieldInfo() {
        return BaseEntryDto.ok();
    }

    public GenerateTokenDto generateUid2Token() {
        GenerateTokenDto dto = new GenerateTokenDto();
        dto.advertisingToken = UUID.randomUUID().toString();
        dto.refreshToken = UUID.randomUUID().toString();
        dto.identityExpires = System.currentTimeMillis() + 3600_000L;
        dto.refreshExpires = System.currentTimeMillis() + 86_400_000L;
        return dto;
    }
}
