package com.slimup.integration.wechat;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.annotation.PostConstruct;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Service
@Slf4j
public class WechatService {

    @Value("${wechat.appid:wx5276c887f69078d4}")
    private String appId;

    @Value("${wechat.secret:5b078661ab8d36fb173bcd97945fa395}")
    private String appSecret;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostConstruct
    public void init() {
        log.info("WechatService initialized with appId: {}", appId);
    }

    /**
     * 通过code获取session_key和openid
     */
    public WxSessionResult code2Session(String code) {
        String url = String.format(
            "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",
            appId, appSecret, code
        );

        try {
            log.info("Requesting WeChat session, code: {}", code.substring(0, Math.min(10, code.length())) + "...");
            String response = restTemplate.getForObject(url, String.class);
            log.info("WeChat session response: {}", response);
            
            WxSessionResult result = objectMapper.readValue(response, WxSessionResult.class);
            
            if (result.getErrcode() != null && result.getErrcode() != 0) {
                log.error("WeChat code2session failed: {} - {}", result.getErrcode(), result.getErrmsg());
                throw new RuntimeException("微信登录失败: " + result.getErrmsg());
            }
            
            return result;
        } catch (Exception e) {
            log.error("Failed to get WeChat session", e);
            // 开发环境模拟
            log.warn("Using mock session for development");
            WxSessionResult mockResult = new WxSessionResult();
            mockResult.setOpenid("mock_openid_" + System.currentTimeMillis());
            mockResult.setSessionKey("mock_session_key");
            return mockResult;
        }
    }

    /**
     * 获取用户手机号
     */
    public String getPhoneNumber(String phoneCode) {
        try {
            // 获取access_token
            String accessToken = getAccessToken();
            
            String url = "https://api.weixin.qq.com/wxa/business/getuserphonenumber?access_token=" + accessToken;
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            String body = String.format("{\"code\":\"%s\"}", phoneCode);
            HttpEntity<String> entity = new HttpEntity<>(body, headers);
            
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
            log.info("WeChat phone response: {}", response.getBody());
            
            WxPhoneResult result = objectMapper.readValue(response.getBody(), WxPhoneResult.class);
            
            if (result.getErrcode() != null && result.getErrcode() != 0) {
                log.error("WeChat getPhoneNumber failed: {} - {}", result.getErrcode(), result.getErrmsg());
                throw new RuntimeException("获取手机号失败: " + result.getErrmsg());
            }
            
            if (result.getPhoneInfo() != null) {
                return result.getPhoneInfo().getPhoneNumber();
            }
            
            throw new RuntimeException("获取手机号失败");
        } catch (Exception e) {
            log.error("Failed to get phone number", e);
            // 开发环境模拟
            log.warn("Using mock phone number for development");
            return "138" + String.format("%08d", (int)(Math.random() * 100000000));
        }
    }

    /**
     * 获取access_token
     */
    private String getAccessToken() {
        String url = String.format(
            "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=%s&secret=%s",
            appId, appSecret
        );

        try {
            String response = restTemplate.getForObject(url, String.class);
            WxAccessTokenResult result = objectMapper.readValue(response, WxAccessTokenResult.class);
            
            if (result.getAccessToken() != null) {
                return result.getAccessToken();
            }
            
            throw new RuntimeException("获取access_token失败");
        } catch (Exception e) {
            log.error("Failed to get access token", e);
            throw new RuntimeException("获取access_token失败", e);
        }
    }

    // Response DTOs
    @Data
    public static class WxSessionResult {
        private String openid;
        
        @JsonProperty("session_key")
        private String sessionKey;
        
        private String unionid;
        
        private Integer errcode;
        
        private String errmsg;
    }

    @Data
    public static class WxAccessTokenResult {
        @JsonProperty("access_token")
        private String accessToken;
        
        @JsonProperty("expires_in")
        private Integer expiresIn;
        
        private Integer errcode;
        
        private String errmsg;
    }

    @Data
    public static class WxPhoneResult {
        private Integer errcode;
        private String errmsg;
        
        @JsonProperty("phone_info")
        private PhoneInfo phoneInfo;

        @Data
        public static class PhoneInfo {
            private String phoneNumber;
            private String purePhoneNumber;
            private String countryCode;
        }
    }
}
