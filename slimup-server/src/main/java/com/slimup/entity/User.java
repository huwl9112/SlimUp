package com.slimup.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "users")
public class User extends BaseEntity {

    @Column(name = "phone", nullable = false, unique = true, length = 11)
    private String phone;

    @Column(name = "openid", unique = true, length = 64)
    private String openid;

    @Column(name = "unionid", length = 64)
    private String unionid;

    @Column(name = "nickname", nullable = false, length = 50)
    private String nickname;

    @Column(name = "avatar_url")
    private String avatarUrl;

    @Column(name = "initial_weight", nullable = false, precision = 5, scale = 2)
    private BigDecimal initialWeight;

    @Column(name = "current_weight", nullable = false, precision = 5, scale = 2)
    private BigDecimal currentWeight;

    @Column(name = "target_loss", nullable = false, precision = 4, scale = 2)
    private BigDecimal targetLoss;

    @Column(name = "face_feature", columnDefinition = "TEXT")
    private String faceFeature;

    @Column(name = "reminder_time")
    private LocalTime reminderTime = LocalTime.of(21, 0);

    @Column(name = "status")
    private Integer status = 1;

    public boolean isProfileCompleted() {
        return nickname != null && !nickname.isEmpty()
                && initialWeight != null
                && currentWeight != null
                && targetLoss != null;
    }

    public boolean isFaceRegistered() {
        return faceFeature != null && !faceFeature.isEmpty();
    }

    public String getMaskedPhone() {
        if (phone == null || phone.length() != 11) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }
}
