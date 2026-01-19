package com.slimup.controller;

import com.slimup.common.response.ApiResponse;
import com.slimup.service.SettlementService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/v1/settlement")
@RequiredArgsConstructor
public class SettlementController {

    private final SettlementService settlementService;

    @GetMapping("/detail")
    public ApiResponse<Map<String, Object>> getDetail(
            Authentication auth,
            @RequestParam("plan_id") Long planId) {
        Long userId = (Long) auth.getPrincipal();
        return ApiResponse.success(settlementService.getSettlementDetail(userId, planId));
    }

    @PostMapping("/verify-weight")
    public ApiResponse<Void> verifyWeight(
            Authentication auth,
            @RequestParam("photo") MultipartFile photo,
            @RequestParam("weight") BigDecimal weight,
            @RequestParam("plan_id") Long planId) {
        Long userId = (Long) auth.getPrincipal();
        // TODO: Upload photo and verify face
        settlementService.verifyFinalWeight(userId, planId, weight);
        return ApiResponse.success("体重验证成功", null);
    }
}
