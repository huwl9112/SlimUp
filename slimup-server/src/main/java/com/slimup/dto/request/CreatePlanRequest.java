package com.slimup.dto.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

@Data
public class CreatePlanRequest {

    @NotBlank(message = "模式不能为空")
    @Pattern(regexp = "^(free|paid)$", message = "模式只能是free或paid")
    private String mode;

    @Pattern(regexp = "^\\d{2}:\\d{2}$", message = "时间格式不正确")
    private String reminderTime = "21:00";
}
