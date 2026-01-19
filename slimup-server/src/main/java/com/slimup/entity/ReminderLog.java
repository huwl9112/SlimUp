package com.slimup.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "reminder_logs")
public class ReminderLog extends BaseEntity {

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "plan_id", nullable = false)
    private Long planId;

    @Column(name = "reminder_date", nullable = false)
    private LocalDate reminderDate;

    @Column(name = "call_time", nullable = false)
    private LocalDateTime callTime;

    @Column(name = "call_status", nullable = false, length = 20)
    private String callStatus;

    @Column(name = "call_duration")
    private Integer callDuration = 0;

    @Column(name = "attempt_count", nullable = false)
    private Integer attemptCount;

    @Column(name = "call_id", length = 64)
    private String callId;

    // Status constants
    public static final String STATUS_SUCCESS = "success";
    public static final String STATUS_NO_ANSWER = "no_answer";
    public static final String STATUS_BUSY = "busy";
    public static final String STATUS_FAILED = "failed";
    public static final String STATUS_CANCELLED = "cancelled";
}
