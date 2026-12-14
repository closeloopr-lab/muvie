package com.shortreel.controller;

import com.shortreel.dto.*;
import com.shortreel.model.AppUser;
import com.shortreel.repository.AppUserRepository;
import com.shortreel.service.AuthService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.NoSuchElementException;

/**
 * All 15 /quint/auth/* paths and their HTTP methods are confirmed from the
 * researched client's own Retrofit service-interface annotations (every one
 * here is POST except loggedIn/devices, which is GET — verb choice per
 * endpoint is the real app's own design, not a pattern we're extrapolating).
 */
@RestController
@RequestMapping("/quint/auth")
public class AuthController {

    private final AuthService authService;
    private final AppUserRepository appUserRepository;

    public AuthController(AuthService authService, AppUserRepository appUserRepository) {
        this.authService = authService;
        this.appUserRepository = appUserRepository;
    }

    @PostMapping("/mobile/login")
    public LoginInfoDto mobileLogin(@RequestBody Map<String, String> body) {
        return authService.loginOrRegister(body.get("mobile"), body.get("deviceId"), "mobile");
    }

    @PostMapping("/third/login")
    public LoginInfoDto thirdLogin(@RequestBody Map<String, String> body) {
        String provider = body.getOrDefault("loginType", "third");
        return authService.loginOrRegister(provider + ":" + body.get("token"), body.get("deviceId"), provider);
    }

    @PostMapping("/refresh")
    public String refresh(@RequestParam String sessionToken) {
        return authService.refresh(sessionToken);
    }

    // POST /quint/auth/userInfo is implemented in UserController, not here
    // (kept there since it shares logic with the GET-based user-info DTO
    // mapping already built out). Mapping it twice would be a Spring Boot
    // ambiguous-mapping startup error, so it's deliberately absent here.

    @PostMapping("/sendCaptcha")
    public BaseEntryDto sendCaptcha() {
        return authService.sendCaptcha();
    }

    @PostMapping("/masterDevice/sendCaptcha")
    public BaseEntryDto sendMasterDeviceCaptcha() {
        return authService.sendCaptcha();
    }

    @PostMapping("/masterDevice/checkCaptcha")
    public BaseEntryDto checkMasterDeviceCaptcha(@RequestBody Map<String, String> body) {
        return authService.checkCaptcha(body.get("captcha"));
    }

    @PostMapping("/sendCancelCaptcha")
    public BaseEntryDto sendCancelCaptcha() {
        return authService.sendCaptcha();
    }

    @PostMapping("/sendEmailCancelCaptcha")
    public BaseEntryDto sendEmailCancelCaptcha() {
        return authService.sendCaptcha();
    }

    @PostMapping("/verifyEmailCancelCaptcha")
    public BaseEntryDto verifyEmailCancelCaptcha(@RequestParam String captcha) {
        return authService.checkCaptcha(captcha);
    }

    @PostMapping("/cancel")
    public BaseEntryDto cancelAccount(@RequestParam Long userId, @RequestBody(required = false) Map<String, String> body) {
        return authService.cancelAccount(userId);
    }

    @PostMapping("/checkVipSubscription")
    public CheckVipSubscribeDto checkVipSubscription(@RequestParam Long userId) {
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("unknown userId"));
        return authService.checkVipSubscription(user);
    }

    @GetMapping("/loggedIn/devices")
    public DeviceManagerDto loggedInDevices(@RequestParam Long userId) {
        return authService.loggedInDevices(userId);
    }

    @PostMapping("/loggedIn/logout")
    public BaseEntryDto loggedInLogout(@RequestParam Long userId, @RequestBody LoggedInLogoutRequestDto body) {
        return authService.logoutByDeviceId(userId, body.deviceId);
    }

    @PostMapping("/logoutWithFcmToken")
    public BaseEntryDto logoutWithFcmToken(@RequestParam String sessionToken, @RequestBody(required = false) Map<String, Object> body) {
        return authService.logoutSession(sessionToken);
    }
}
