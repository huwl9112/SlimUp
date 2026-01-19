package com.slimup.dto.response;

import com.slimup.entity.CheckIn;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class CheckInResponse {
    private Long id;
    private String photoUrl;
    private LocalDate checkDate;
    private LocalDateTime checkTime;
    private Boolean faceVerified;
    private BigDecimal faceScore;
    private String note;

    public static CheckInResponse fromEntity(CheckIn checkIn) {
        return CheckInResponse.builder()
                .id(checkIn.getId())
                .photoUrl(checkIn.getPhotoUrl())
                .checkDate(checkIn.getCheckDate())
                .checkTime(checkIn.getCheckTime())
                .faceVerified(checkIn.getFaceVerified())
                .faceScore(checkIn.getFaceScore())
                .note(checkIn.getNote())
                .build();
    }
}
