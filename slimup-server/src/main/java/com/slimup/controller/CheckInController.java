package com.slimup.controller;

import com.slimup.common.response.ApiResponse;
import com.slimup.dto.response.CheckInResponse;
import com.slimup.service.CheckInService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/checkin")
@RequiredArgsConstructor
public class CheckInController {

    private final CheckInService checkInService;

    @PostMapping("/upload")
    public ApiResponse<CheckInResponse> uploadCheckIn(
            Authentication auth,
            @RequestParam("photo") MultipartFile photo,
            @RequestParam(value = "note", required = false) String note) {
        Long userId = (Long) auth.getPrincipal();
        CheckInResponse response = checkInService.uploadCheckIn(userId, photo, note);
        return ApiResponse.success("打卡成功", response);
    }

    @GetMapping("/today")
    public ApiResponse<Map<String, Object>> getTodayCheckIn(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        CheckInResponse checkIn = checkInService.getTodayCheckIn(userId);

        return ApiResponse.success(Map.of(
                "checked", checkIn != null,
                "record", checkIn != null ? checkIn : Map.of()
        ));
    }

    @GetMapping("/list")
    public ApiResponse<Map<String, Object>> getCheckInList(
            Authentication auth,
            @RequestParam(value = "plan_id", required = false) Long planId,
            @RequestParam(value = "month", required = false) String month) {
        Long userId = (Long) auth.getPrincipal();
        List<CheckInResponse> records = checkInService.getCheckInList(userId, planId, month);

        return ApiResponse.success(Map.of(
                "total_days", 30,
                "checked_days", records.size(),
                "records", records
        ));
    }

    @GetMapping("/calendar")
    public ApiResponse<Map<String, Object>> getCalendarData(
            Authentication auth,
            @RequestParam("month") String month) {
        Long userId = (Long) auth.getPrincipal();
        Map<String, Object> data = checkInService.getCalendarData(userId, month);
        return ApiResponse.success(data);
    }
}
