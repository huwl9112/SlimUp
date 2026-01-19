package com.slimup.service;

import com.slimup.entity.ReminderLog;
import com.slimup.entity.TrackingPlan;
import com.slimup.entity.User;
import com.slimup.integration.voice.AliyunVoiceService;
import com.slimup.repository.CheckInRepository;
import com.slimup.repository.ReminderLogRepository;
import com.slimup.repository.TrackingPlanRepository;
import com.slimup.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReminderService {

    private final ReminderLogRepository reminderLogRepository;
    private final TrackingPlanRepository planRepository;
    private final CheckInRepository checkInRepository;
    private final UserRepository userRepository;
    private final AliyunVoiceService voiceService;

    @Value("${app.max-reminder-calls:3}")
    private int maxReminderCalls;

    @Value("${app.reminder-start-hour:8}")
    private int reminderStartHour;

    @Value("${app.reminder-end-hour:22}")
    private int reminderEndHour;

    /**
     * Process reminders for all paid users who haven't checked in today
     */
    @Transactional
    public void processReminders() {
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        // Check if within allowed time window
        if (now.getHour() < reminderStartHour || now.getHour() >= reminderEndHour) {
            log.debug("Outside reminder hours: {}", now);
            return;
        }

        // Get all active paid plans
        List<TrackingPlan> paidPlans = planRepository.findAllActivePaidPlans();

        for (TrackingPlan plan : paidPlans) {

            // Check if user has checked in today
            if (checkInRepository.existsByPlanIdAndCheckDate(plan.getId(), today)) {
                continue;
            }

            // Check if current time >= user's reminder time
            if (now.isBefore(plan.getReminderTime())) {
                continue;
            }

            // Check reminder count today
            int callCount = reminderLogRepository.countByUserIdAndDate(plan.getUserId(), today);
            if (callCount >= maxReminderCalls) {
                continue;
            }

            // Make reminder call
            makeReminderCall(plan.getUserId(), plan.getId(), today, callCount + 1);
        }
    }

    @Transactional
    public void makeReminderCall(Long userId, Long planId, LocalDate date, int attemptCount) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) return;

        String callId = voiceService.makeReminderCall(user.getPhone(), user.getNickname());

        // Record the call
        ReminderLog log = new ReminderLog();
        log.setUserId(userId);
        log.setPlanId(planId);
        log.setReminderDate(date);
        log.setCallTime(LocalDateTime.now());
        log.setCallStatus(callId != null ? ReminderLog.STATUS_SUCCESS : ReminderLog.STATUS_FAILED);
        log.setAttemptCount(attemptCount);
        log.setCallId(callId);

        reminderLogRepository.save(log);
    }
}
