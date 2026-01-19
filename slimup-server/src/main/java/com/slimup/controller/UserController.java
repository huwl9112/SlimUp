package com.slimup.controller;

import com.slimup.common.response.ApiResponse;
import com.slimup.dto.request.UpdateProfileRequest;
import com.slimup.dto.response.UserProfileResponse;
import com.slimup.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/v1/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/profile")
    public ApiResponse<UserProfileResponse> getProfile(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return ApiResponse.success(userService.getProfile(userId));
    }

    @PutMapping("/profile")
    public ApiResponse<UserProfileResponse> updateProfile(
            Authentication auth,
            @Valid @RequestBody UpdateProfileRequest request) {
        Long userId = (Long) auth.getPrincipal();
        return ApiResponse.success(userService.updateProfile(userId, request));
    }

    @PostMapping("/avatar/upload")
    public ApiResponse<Map<String, String>> uploadAvatar(
            Authentication auth,
            @RequestParam("avatar") MultipartFile file) {
        Long userId = (Long) auth.getPrincipal();
        String avatarUrl = userService.uploadAvatar(userId, file);
        return ApiResponse.success(Map.of("avatar_url", avatarUrl));
    }

    @PostMapping("/face/register")
    public ApiResponse<Void> registerFace(
            Authentication auth,
            @RequestParam("face_image") MultipartFile file) {
        Long userId = (Long) auth.getPrincipal();
        userService.registerFace(userId, file);
        return ApiResponse.success("人脸注册成功", null);
    }

    @GetMapping("/settings/reminder")
    public ApiResponse<Map<String, Object>> getReminderSettings(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        UserProfileResponse profile = userService.getProfile(userId);
        return ApiResponse.success(Map.of(
                "reminder_time", profile.getReminderTime().toString(),
                "enabled", true
        ));
    }

    @PutMapping("/settings/reminder")
    public ApiResponse<Void> updateReminderSettings(
            Authentication auth,
            @RequestBody Map<String, String> request) {
        Long userId = (Long) auth.getPrincipal();
        userService.updateReminderTime(userId, request.get("reminder_time"));
        return ApiResponse.success("提醒设置已更新", null);
    }
}
