package com.slimup.controller;

import com.slimup.common.response.ApiResponse;
import com.slimup.dto.request.CreatePlanRequest;
import com.slimup.dto.response.TrackingPlanResponse;
import com.slimup.service.PlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/v1/plan")
@RequiredArgsConstructor
public class PlanController {

    private final PlanService planService;

    @GetMapping("/current")
    public ApiResponse<TrackingPlanResponse> getCurrentPlan(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        TrackingPlanResponse plan = planService.getCurrentPlan(userId);
        if (plan == null) {
            return ApiResponse.error("NO_PLAN", "暂无追踪计划");
        }
        return ApiResponse.success(plan);
    }

    @PostMapping("/create")
    public ApiResponse<TrackingPlanResponse> createPlan(
            Authentication auth,
            @Valid @RequestBody CreatePlanRequest request) {
        Long userId = (Long) auth.getPrincipal();
        TrackingPlanResponse plan = planService.createPlan(userId, request);

        // For paid mode, include payment URL
        if ("paid".equals(request.getMode())) {
            // TODO: Generate payment URL
        }

        return ApiResponse.success(plan);
    }

    @PostMapping("/{planId}/upgrade")
    public ApiResponse<Map<String, Object>> upgradePlan(
            Authentication auth,
            @PathVariable Long planId) {
        Long userId = (Long) auth.getPrincipal();
        planService.upgradeToPaid(userId, planId);

        // TODO: Generate actual payment URL
        String paymentUrl = "https://pay.example.com/order?plan_id=" + planId;

        return ApiResponse.success(Map.of("payment_url", paymentUrl));
    }
}
