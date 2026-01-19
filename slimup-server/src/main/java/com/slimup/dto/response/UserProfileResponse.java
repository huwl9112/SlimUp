package com.slimup.dto.response;

import com.slimup.entity.User;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Builder
public class UserProfileResponse {
    private Long id;
    private String phone;
    private String nickname;
    private String avatarUrl;
    private BigDecimal initialWeight;
    private BigDecimal currentWeight;
    private BigDecimal targetLoss;
    private boolean faceRegistered;
    private LocalTime reminderTime;
    private LocalDateTime createdAt;

    public static UserProfileResponse fromEntity(User user) {
        return UserProfileResponse.builder()
                .id(user.getId())
                .phone(user.getMaskedPhone())
                .nickname(user.getNickname())
                .avatarUrl(user.getAvatarUrl())
                .initialWeight(user.getInitialWeight())
                .currentWeight(user.getCurrentWeight())
                .targetLoss(user.getTargetLoss())
                .faceRegistered(user.isFaceRegistered())
                .reminderTime(user.getReminderTime())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
