package com.slimup.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "check_ins", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"plan_id", "check_date"})
})
public class CheckIn extends BaseEntity {

    @Column(name = "plan_id", nullable = false)
    private Long planId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "photo_url", nullable = false)
    private String photoUrl;

    @Column(name = "check_date", nullable = false)
    private LocalDate checkDate;

    @Column(name = "check_time", nullable = false)
    private LocalDateTime checkTime;

    @Column(name = "face_verified")
    private Boolean faceVerified = false;

    @Column(name = "face_score", precision = 5, scale = 2)
    private BigDecimal faceScore;

    @Column(name = "note", length = 200)
    private String note;
}
