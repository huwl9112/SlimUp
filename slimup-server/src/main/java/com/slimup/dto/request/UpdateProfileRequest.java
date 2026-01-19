package com.slimup.dto.request;

import lombok.Data;

import javax.validation.constraints.*;
import java.math.BigDecimal;

@Data
public class UpdateProfileRequest {

    @Size(min = 2, max = 20, message = "昵称长度需在2-20个字符之间")
    private String nickname;

    @DecimalMin(value = "30.0", message = "体重最小30kg")
    @DecimalMax(value = "300.0", message = "体重最大300kg")
    private BigDecimal initialWeight;

    @DecimalMin(value = "1.0", message = "目标减重最小1kg")
    @DecimalMax(value = "30.0", message = "目标减重最大30kg")
    private BigDecimal targetLoss;
}
