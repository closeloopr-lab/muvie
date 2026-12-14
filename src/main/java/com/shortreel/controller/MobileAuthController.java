package com.shortreel.controller;

import com.shortreel.dto.*;
import com.shortreel.service.AuthService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * All paths and HTTP methods confirmed from the researched client's own
 * Retrofit interface. /user/mobile/countryCode/get is the one GET in this
 * group; everything else here is POST.
 */
@RestController
public class MobileAuthController {

    private final AuthService authService;

    public MobileAuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/user/mobile/login")
    public LoginInfoDto login(@RequestBody Map<String, String> body) {
        return authService.loginOrRegister(body.get("mobile"), body.get("deviceId"), "mobile");
    }

    @PostMapping("/user/mobile/registerAndLogin")
    public LoginInfoDto registerAndLogin(@RequestBody Map<String, Object> body) {
        Object mobile = body.get("mobile");
        return authService.loginOrRegister(String.valueOf(mobile), String.valueOf(body.get("deviceId")), "mobile");
    }

    @PostMapping("/user/mobile/query")
    public MobileQueryDto query(@RequestBody Map<String, String> body) {
        return authService.queryMobile(body.get("mobile"));
    }

    @PostMapping("/user/mobile/captcha/send")
    public BaseEntryDto sendCaptcha(@RequestBody(required = false) Map<String, String> body) {
        return authService.sendCaptcha();
    }

    @PostMapping("/user/mobile/captcha/check")
    public BaseEntryDto checkCaptcha(@RequestBody Map<String, String> body) {
        return authService.checkCaptcha(body.get("captcha"));
    }

    @PostMapping("/user/mobile/forgot/captcha/send")
    public BaseEntryDto forgotCaptchaSend(@RequestBody(required = false) Map<String, String> body) {
        return authService.sendCaptcha();
    }

    @PostMapping("/user/mobile/forgot/captcha/check")
    public BaseEntryDto forgotCaptchaCheck(@RequestBody Map<String, String> body) {
        return authService.checkCaptcha(body.get("captcha"));
    }

    @PostMapping("/user/mobile/pwd/reset")
    public BaseEntryDto resetPassword(@RequestBody Map<String, String> body) {
        return authService.resetPassword(body.get("mobile"));
    }

    @GetMapping("/user/mobile/countryCode/get")
    public CountryCodeDto[] countryCodes() {
        // Placeholder: the real list of supported country codes was never
        // captured server-side. A real deployment should fill this from a
        // maintained country/area-code table.
        return new CountryCodeDto[0];
    }

    @PostMapping("/user/mobileBind/captcha/send")
    public BaseEntryDto mobileBindCaptchaSend(@RequestBody(required = false) Map<String, String> body) {
        return authService.sendCaptcha();
    }

    @PostMapping("/user/mobileBind/bind/submit")
    public BaseEntryDto mobileBindSubmit(@RequestBody Map<String, String> body) {
        return authService.checkCaptcha(body.get("captcha"));
    }
}
