package com.shortreel.controller;

import com.shortreel.dto.*;
import com.shortreel.service.UserProfileService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * All paths and HTTP methods confirmed from the researched client's own
 * Retrofit interface. Covers /quint/user/email/*, /quint/user/mobile/email/*,
 * /quint/user/coinAgency/captcha/*, /quint/user/facebookBind/*,
 * /quint/user/interest/*, /quint/user/loginReward/*, /quint/user/popup/*,
 * /quint/user/shield/setInfo, /quint/user/qrcode/{path}, /quint/user/uid2/*.
 */
@RestController
public class EmailProfileController {

    private final UserProfileService service;

    public EmailProfileController(UserProfileService service) {
        this.service = service;
    }

    @PostMapping("/quint/user/email/login")
    public LoginInfoDto emailLogin(@RequestBody Map<String, String> body) {
        return service.emailLoginOrRegister(body.get("email"), body.get("deviceId"));
    }

    @PostMapping("/quint/user/email/registerAndLogin")
    public LoginInfoDto emailRegisterAndLogin(@RequestBody Map<String, String> body) {
        return service.emailLoginOrRegister(body.get("email"), body.get("deviceId"));
    }

    @PostMapping("/quint/user/email/proof/captcha/checkAndLogin")
    public LoginInfoDto emailProofCaptchaCheckAndLogin(@RequestBody Map<String, String> body) {
        return service.emailLoginOrRegister(body.get("email"), body.get("deviceId"));
    }

    @PostMapping("/quint/user/mobile/email/captcha/login")
    public LoginInfoDto mobileEmailCaptchaLogin(@RequestBody Map<String, String> body) {
        return service.emailLoginOrRegister(body.getOrDefault("email", body.get("mobile")), body.get("deviceId"));
    }

    @PostMapping("/quint/user/email/exist/check")
    public List<ThirdLoginBeanDto> emailExistCheck(@RequestBody Map<String, String> body) {
        return service.checkEmailExists(body.get("email"));
    }

    @GetMapping("/quint/user/email/login/history/accounts")
    public List<HistoryLoginAccountDto> emailLoginHistory(@RequestParam Long userId) {
        return service.emailLoginHistory(userId);
    }

    @PostMapping("/quint/user/email/pwd/reset")
    public BaseEntryDto emailPwdReset(@RequestBody Map<String, String> body) {
        return service.resetEmailPassword(body.get("email"));
    }

    @PostMapping("/quint/user/email/forgot/captcha/send")
    public BaseEntryDto emailForgotCaptchaSend() {
        return BaseEntryDto.ok();
    }

    @PostMapping("/quint/user/email/forgot/captcha/check")
    public BaseEntryDto emailForgotCaptchaCheck(@RequestBody Map<String, String> body) {
        return BaseEntryDto.ok();
    }

    @PostMapping("/quint/user/email/register/captcha/send")
    public BaseEntryDto emailRegisterCaptchaSend() {
        return BaseEntryDto.ok();
    }

    @PostMapping("/quint/user/email/register/captcha/check")
    public BaseEntryDto emailRegisterCaptchaCheck(@RequestBody Map<String, String> body) {
        return BaseEntryDto.ok();
    }

    @PostMapping("/quint/user/email/register/newCheck")
    public BaseEntryDto emailRegisterNewCheck(@RequestBody Map<String, String> body) {
        return BaseEntryDto.ok();
    }

    @PostMapping("/quint/user/email/proof/captcha/send")
    public BaseEntryDto emailProofCaptchaSend() {
        return BaseEntryDto.ok();
    }

    @PostMapping("/quint/user/mobile/email/captcha/send")
    public BaseEntryDto mobileEmailCaptchaSend() {
        return BaseEntryDto.ok();
    }

    @PostMapping("/quint/user/mobile/email/check")
    public PhoneNumCheckEmailDto mobileEmailCheck(@RequestBody Map<String, String> body) {
        return service.checkPhoneEmail(body.get("mobile"));
    }

    @GetMapping("/quint/user/mobile/email/check/email")
    public PhoneNumCheckEmailDto mobileEmailCheckEmail(@RequestParam String mobile) {
        return service.checkPhoneEmail(mobile);
    }

    @PostMapping("/quint/user/coinAgency/captcha/send")
    public BaseEntryDto coinAgencyCaptchaSend() {
        return BaseEntryDto.ok();
    }

    @PostMapping("/quint/user/coinAgency/captcha/bind/check")
    public BaseEntryDto coinAgencyCaptchaBindCheck(@RequestBody Map<String, String> body) {
        return BaseEntryDto.ok();
    }

    @PostMapping("/quint/user/coinAgency/captcha/sale/check")
    public String coinAgencyCaptchaSaleCheck(@RequestBody Map<String, String> body) {
        return "ok";
    }

    @PostMapping("/quint/user/facebookBind/checkFacebookLogin")
    public Boolean checkFacebookLogin(@RequestBody Map<String, String> body) {
        return service.checkFacebookLogin(body.get("facebookId"));
    }

    @GetMapping("/quint/user/interest/my/labels")
    public List<ContentPreferenceDto> myInterestLabels() {
        return service.myInterestLabels();
    }

    @GetMapping("/quint/user/interest/user/labels")
    public List<ContentPreferenceDto> userInterestLabels(@RequestParam(required = false) Long userId) {
        return service.myInterestLabels();
    }

    @PostMapping("/quint/user/interest/setting")
    public BaseEntryDto setInterest(@RequestBody(required = false) Map<String, Object> body) {
        return service.setInterest();
    }

    @GetMapping("/quint/user/loginReward/get")
    public UserLoginAwardInfoDto loginReward(@RequestParam Long userId) {
        return service.loginReward(userId);
    }

    @GetMapping("/quint/user/loginReward/popupAck")
    public BaseEntryDto ackLoginRewardPopup() {
        return service.ackLoginRewardPopup();
    }

    @PostMapping("/quint/user/loginReward/receive")
    public BaseEntryDto receiveLoginReward(@RequestParam Long userId) {
        return service.receiveLoginReward(userId);
    }

    @GetMapping("/quint/user/popup/info")
    public List<AppPopupInfoConfigDto> popupInfo() {
        return service.popupInfo();
    }

    @GetMapping("/quint/user/popup/expiredVipDiscount/info")
    public DetailVipPromoLabelDto expiredVipDiscountInfo() {
        return service.expiredVipDiscountInfo();
    }

    @GetMapping("/quint/user/popup/location/home")
    public AppLocationPopupResponseDto locationHomePopup() {
        return service.locationHomePopup();
    }

    @PostMapping("/quint/user/popup/location/log")
    public BaseEntryDto locationPopupLog(@RequestBody(required = false) Map<String, Object> body) {
        return BaseEntryDto.ok();
    }

    @GetMapping("/quint/user/popup/location/vpn")
    public Boolean locationVpnCheck() {
        return service.locationVpnCheck();
    }

    @GetMapping("/quint/user/qrcode/{path}")
    public String qrcode(@PathVariable String path) {
        return service.qrcodeContent(path);
    }

    @PostMapping("/quint/user/shield/setInfo")
    public BaseEntryDto setShieldInfo(@RequestBody(required = false) Map<String, Object> body) {
        return service.setShieldInfo();
    }

    @GetMapping("/quint/user/uid2/token/generate")
    public GenerateTokenDto generateUid2Token() {
        return service.generateUid2Token();
    }
}
