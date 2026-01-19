package com.slimup.service;

import com.slimup.common.exception.BusinessException;
import com.slimup.dto.response.CheckInResponse;
import com.slimup.entity.CheckIn;
import com.slimup.entity.TrackingPlan;
import com.slimup.entity.User;
import com.slimup.integration.face.FaceRecognitionService;
import com.slimup.integration.oss.OssUploadService;
import com.slimup.repository.CheckInRepository;
import com.slimup.repository.TrackingPlanRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CheckInService {

    private final CheckInRepository checkInRepository;
    private final TrackingPlanRepository planRepository;
    private final OssUploadService ossUploadService;
    private final FaceRecognitionService faceRecognitionService;
    private final UserService userService;

    public CheckInResponse getTodayCheckIn(Long userId) {
        LocalDate today = LocalDate.now();
        return checkInRepository.findByUserIdAndCheckDate(userId, today)
                .map(CheckInResponse::fromEntity)
                .orElse(null);
    }

    public boolean hasCheckedInToday(Long userId, Long planId) {
        return checkInRepository.existsByPlanIdAndCheckDate(planId, LocalDate.now());
    }

    @Transactional
    public CheckInResponse uploadCheckIn(Long userId, MultipartFile photo, String note) {
        // Get active plan
        TrackingPlan plan = planRepository.findActiveByUserId(userId)
                .orElseThrow(() -> new BusinessException("NO_ACTIVE_PLAN", "请先创建追踪计划"));

        // Check if already checked in today
        LocalDate today = LocalDate.now();
        if (checkInRepository.existsByPlanIdAndCheckDate(plan.getId(), today)) {
            throw new BusinessException("ALREADY_CHECKED_IN", "今日已打卡");
        }

        // Upload photo
        String photoUrl = ossUploadService.uploadCheckInPhoto(userId, photo);

        // Face verification for paid mode
        boolean faceVerified = false;
        BigDecimal faceScore = null;

        if (plan.isPaid()) {
            User user = userService.getUserById(userId);
            if (user.getFaceFeature() == null || user.getFaceFeature().isEmpty()) {
                throw new BusinessException("FACE_NOT_REGISTERED", "请先注册人脸");
            }

            FaceRecognitionService.FaceVerifyResult result = 
                faceRecognitionService.verifyFace(user.getFaceFeature(), photoUrl);

            if (!result.isPassed()) {
                throw new BusinessException("FACE_VERIFY_FAILED", result.getMessage());
            }

            faceVerified = true;
            faceScore = BigDecimal.valueOf(result.getScore());
        }

        // Save check-in
        CheckIn checkIn = new CheckIn();
        checkIn.setPlanId(plan.getId());
        checkIn.setUserId(userId);
        checkIn.setPhotoUrl(photoUrl);
        checkIn.setCheckDate(today);
        checkIn.setCheckTime(LocalDateTime.now());
        checkIn.setFaceVerified(faceVerified);
        checkIn.setFaceScore(faceScore);
        checkIn.setNote(note);

        checkIn = checkInRepository.save(checkIn);
        log.info("Check-in created: userId={}, planId={}, date={}", userId, plan.getId(), today);

        return CheckInResponse.fromEntity(checkIn);
    }

    public List<CheckInResponse> getCheckInList(Long userId, Long planId, String month) {
        TrackingPlan plan;
        if (planId != null) {
            plan = planRepository.findById(planId)
                    .orElseThrow(() -> new BusinessException("PLAN_NOT_FOUND", "计划不存在"));
            if (!plan.getUserId().equals(userId)) {
                throw new BusinessException("FORBIDDEN", "无权访问");
            }
        } else {
            plan = planRepository.findActiveByUserId(userId)
                    .orElseThrow(() -> new BusinessException("NO_ACTIVE_PLAN", "无活跃计划"));
        }

        List<CheckIn> checkIns;
        if (month != null) {
            YearMonth ym = YearMonth.parse(month);
            LocalDate startDate = ym.atDay(1);
            LocalDate endDate = ym.atEndOfMonth();
            checkIns = checkInRepository.findByPlanIdAndDateRange(plan.getId(), startDate, endDate);
        } else {
            checkIns = checkInRepository.findByPlanIdOrderByCheckDateDesc(plan.getId());
        }

        return checkIns.stream()
                .map(CheckInResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public Map<String, Object> getCalendarData(Long userId, String month) {
        TrackingPlan plan = planRepository.findActiveByUserId(userId)
                .orElseThrow(() -> new BusinessException("NO_ACTIVE_PLAN", "无活跃计划"));

        YearMonth ym = YearMonth.parse(month);
        LocalDate startDate = ym.atDay(1);
        LocalDate endDate = ym.atEndOfMonth();

        List<CheckIn> checkIns = checkInRepository.findByPlanIdAndDateRange(
            plan.getId(), startDate, endDate);
        
        Map<LocalDate, Boolean> checkedDates = checkIns.stream()
                .collect(Collectors.toMap(CheckIn::getCheckDate, c -> true));

        List<Map<String, Object>> dates = new ArrayList<>();
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            Map<String, Object> dateInfo = new HashMap<>();
            dateInfo.put("date", date.toString());
            dateInfo.put("checked", checkedDates.containsKey(date));
            dates.add(dateInfo);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("total_days", ym.lengthOfMonth());
        result.put("checked_days", checkIns.size());
        result.put("dates", dates);

        return result;
    }
}
