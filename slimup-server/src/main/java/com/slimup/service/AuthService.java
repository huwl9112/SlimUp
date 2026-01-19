package com.slimup.service;

import com.slimup.common.exception.BusinessException;
import com.slimup.config.CacheConfig;
import com.slimup.config.security.JwtTokenProvider;
import com.slimup.dto.request.LoginRequest;
import com.slimup.dto.request.WxLoginRequest;
import com.slimup.dto.response.LoginResponse;
import com.slimup.entity.User;
import com.slimup.integration.sms.AliyunSmsService;
import com.slimup.integration.wechat.WechatService;
import com.slimup.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final AliyunSmsService smsService;
    private final JwtTokenProvider jwtTokenProvider;
    private final WechatService wechatService;

    @Autowired(required = false)
    private StringRedisTemplate redisTemplate;

    @Autowired(required = false)
    private CacheConfig.MemoryCacheService memoryCacheService;

    private static final String LOGIN_ERROR_PREFIX = "slimup:login:error:";
    private static final int MAX_ERROR_COUNT = 5;
    private static final int LOCK_MINUTES = 10;

    public void sendSmsCode(String phone) {
        // Check if locked
        String lockKey = LOGIN_ERROR_PREFIX + phone;
        String errorCount = get(lockKey);
        if (errorCount != null && Integer.parseInt(errorCount) >= MAX_ERROR_COUNT) {
            throw new BusinessException("ACCOUNT_LOCKED", "验证码错误次数过多，请10分钟后重试");
        }

        smsService.sendVerificationCode(phone);
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        String phone = request.getPhone();
        String code = request.getCode();

        // Check if locked
        String lockKey = LOGIN_ERROR_PREFIX + phone;
        String errorCount = get(lockKey);
        if (errorCount != null && Integer.parseInt(errorCount) >= MAX_ERROR_COUNT) {
            throw new BusinessException("ACCOUNT_LOCKED", "验证码错误次数过多，请10分钟后重试");
        }

        // Verify code
        boolean valid = smsService.verifyCode(phone, code);
        if (!valid) {
            // Increment error count
            Long count = increment(lockKey);
            if (count != null && count == 1) {
                expire(lockKey, LOCK_MINUTES, TimeUnit.MINUTES);
            }
            throw new BusinessException("INVALID_CODE", "验证码错误");
        }

        // Clear error count
        delete(lockKey);

        // Find or create user
        User user = userRepository.findByPhone(phone).orElse(null);
        boolean isNewUser = user == null;

        if (isNewUser) {
            user = new User();
            user.setPhone(phone);
            user.setNickname("");
            user.setInitialWeight(BigDecimal.ZERO);
            user.setCurrentWeight(BigDecimal.ZERO);
            user.setTargetLoss(BigDecimal.ZERO);
            user = userRepository.save(user);
            log.info("New user registered: {}", phone);
        }

        // Generate token
        String token = jwtTokenProvider.createToken(user.getId(), phone);

        return LoginResponse.builder()
                .token(token)
                .user(LoginResponse.UserInfo.builder()
                        .id(user.getId())
                        .phone(user.getMaskedPhone())
                        .isNewUser(isNewUser)
                        .profileCompleted(user.isProfileCompleted())
                        .build())
                .build();
    }

    /**
     * 微信小程序登录
     */
    @Transactional
    public LoginResponse wxLogin(WxLoginRequest request) {
        // 1. 通过code获取openid
        WechatService.WxSessionResult session = wechatService.code2Session(request.getCode());
        String openid = session.getOpenid();
        log.info("WeChat login, openid: {}", openid);

        // 2. 获取手机号
        String phone = wechatService.getPhoneNumber(request.getPhoneCode());
        log.info("WeChat phone: {}", phone);

        // 3. 查找或创建用户
        User user = userRepository.findByPhone(phone).orElse(null);
        boolean isNewUser = user == null;

        if (isNewUser) {
            user = new User();
            user.setPhone(phone);
            user.setOpenid(openid);
            user.setNickname(request.getNickName() != null ? request.getNickName() : "");
            user.setAvatarUrl(request.getAvatarUrl() != null ? request.getAvatarUrl() : "");
            user.setInitialWeight(java.math.BigDecimal.ZERO);
            user.setCurrentWeight(java.math.BigDecimal.ZERO);
            user.setTargetLoss(java.math.BigDecimal.ZERO);
            user = userRepository.save(user);
            log.info("New user registered via WeChat: {}", phone);
        } else {
            // 更新微信信息
            if (user.getOpenid() == null || user.getOpenid().isEmpty()) {
                user.setOpenid(openid);
            }
            if (request.getNickName() != null && !request.getNickName().isEmpty() 
                    && (user.getNickname() == null || user.getNickname().isEmpty())) {
                user.setNickname(request.getNickName());
            }
            if (request.getAvatarUrl() != null && !request.getAvatarUrl().isEmpty()
                    && (user.getAvatarUrl() == null || user.getAvatarUrl().isEmpty())) {
                user.setAvatarUrl(request.getAvatarUrl());
            }
            user = userRepository.save(user);
        }

        // 4. 生成Token
        String token = jwtTokenProvider.createToken(user.getId(), phone);

        return LoginResponse.builder()
                .token(token)
                .user(LoginResponse.UserInfo.builder()
                        .id(user.getId())
                        .phone(user.getMaskedPhone())
                        .nickname(user.getNickname())
                        .avatarUrl(user.getAvatarUrl())
                        .isNewUser(isNewUser)
                        .profileCompleted(user.isProfileCompleted())
                        .build())
                .build();
    }

    // Cache abstraction methods - support both Redis and Memory cache
    private String get(String key) {
        if (redisTemplate != null) {
            try {
                return redisTemplate.opsForValue().get(key);
            } catch (Exception e) {
                log.warn("Redis get failed: {}", e.getMessage());
            }
        }
        if (memoryCacheService != null) {
            return memoryCacheService.get(key);
        }
        return null;
    }

    private Long increment(String key) {
        if (redisTemplate != null) {
            try {
                return redisTemplate.opsForValue().increment(key);
            } catch (Exception e) {
                log.warn("Redis increment failed: {}", e.getMessage());
            }
        }
        if (memoryCacheService != null) {
            return memoryCacheService.increment(key);
        }
        return 1L;
    }

    private void expire(String key, long timeout, TimeUnit unit) {
        if (redisTemplate != null) {
            try {
                redisTemplate.expire(key, timeout, unit);
                return;
            } catch (Exception e) {
                log.warn("Redis expire failed: {}", e.getMessage());
            }
        }
        if (memoryCacheService != null) {
            memoryCacheService.expire(key, timeout, unit);
        }
    }

    private void delete(String key) {
        if (redisTemplate != null) {
            try {
                redisTemplate.delete(key);
                return;
            } catch (Exception e) {
                log.warn("Redis delete failed: {}", e.getMessage());
            }
        }
        if (memoryCacheService != null) {
            memoryCacheService.delete(key);
        }
    }
}
