package com.slimup.controller;

import com.slimup.common.response.ApiResponse;
import com.slimup.service.RewardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/v1/reward")
@RequiredArgsConstructor
public class RewardController {

    private final RewardService rewardService;

    @GetMapping("/pool")
    public ApiResponse<Map<String, Object>> getPoolInfo(Authentication auth) {
        return ApiResponse.success(rewardService.getPoolInfo());
    }

    @GetMapping("/my")
    public ApiResponse<Map<String, Object>> getMyRewards(
            Authentication auth,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {
        Long userId = (Long) auth.getPrincipal();
        return ApiResponse.success(rewardService.getUserRewards(userId, page, size));
    }
}
