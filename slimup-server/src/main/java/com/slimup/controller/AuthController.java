package com.slimup.controller;

import com.slimup.common.response.ApiResponse;
import com.slimup.dto.request.LoginRequest;
import com.slimup.dto.request.SendSmsRequest;
import com.slimup.dto.request.WxLoginRequest;
import com.slimup.dto.response.LoginResponse;
import com.slimup.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/sms/send")
    public ApiResponse<Void> sendSmsCode(@Valid @RequestBody SendSmsRequest request) {
        authService.sendSmsCode(request.getPhone());
        return ApiResponse.success("验证码已发送", null);
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ApiResponse.success(response);
    }

    /**
     * 微信小程序登录
     */
    @PostMapping("/wx/login")
    public ApiResponse<LoginResponse> wxLogin(@Valid @RequestBody WxLoginRequest request) {
        LoginResponse response = authService.wxLogin(request);
        return ApiResponse.success(response);
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        // JWT is stateless, client just needs to discard the token
        return ApiResponse.success("退出成功", null);
    }
}
