package com.slimup.dto.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class WxLoginRequest {
    
    @NotBlank(message = "微信code不能为空")
    private String code;
    
    @NotBlank(message = "手机号code不能为空")
    private String phoneCode;
    
    private String nickName;
    
    private String avatarUrl;
}
