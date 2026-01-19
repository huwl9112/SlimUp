package com.slimup.integration.sms;

import com.slimup.common.exception.BusinessException;
import com.slimup.config.CacheConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class AliyunSmsService {

    @Value("${sms.script.path:/media/vdb/spec-kit/SlimUp/slimup-server/src/main/resources/send_msg.sh}")
    private String smsScriptPath;

    @Value("${sms.enabled:true}")
    private boolean smsEnabled;

    @Value("${sms.template:【瘦了么】您的验证码是：%s，5分钟内有效，请勿泄露给他人。}")
    private String smsTemplate;

    @Autowired(required = false)
    private StringRedisTemplate redisTemplate;

    @Autowired(required = false)
    private CacheConfig.MemoryCacheService memoryCacheService;

    private static final String SMS_CODE_PREFIX = "slimup:sms:code:";
    private static final String SMS_LOCK_PREFIX = "slimup:sms:lock:";
    private static final int CODE_EXPIRE_MINUTES = 5;
    private static final int LOCK_EXPIRE_SECONDS = 60;

    public void sendVerificationCode(String phone) {
        // Check rate limit
        String lockKey = SMS_LOCK_PREFIX + phone;
        Boolean locked = setIfAbsent(lockKey, "1", LOCK_EXPIRE_SECONDS, TimeUnit.SECONDS);
        if (Boolean.FALSE.equals(locked)) {
            throw new BusinessException("SMS_RATE_LIMIT", "请60秒后再试");
        }

        // Generate 6-digit code
        String code = generateCode();

        // Save code to cache first
        String codeKey = SMS_CODE_PREFIX + phone;
        set(codeKey, code, CODE_EXPIRE_MINUTES, TimeUnit.MINUTES);

        // Send SMS via script
        if (smsEnabled) {
            boolean sent = sendSmsViaScript(phone, code);
            if (sent) {
                log.info("SMS sent successfully to {}", maskPhone(phone));
            } else {
                log.warn("SMS sending failed for {}, but code is still valid", maskPhone(phone));
            }
        } else {
            log.info("SMS disabled, code for {}: {} (dev mode)", maskPhone(phone), code);
        }
    }

    /**
     * 通过Shell脚本发送短信
     */
    private boolean sendSmsViaScript(String phone, String code) {
        try {
            String smsBody = String.format(smsTemplate, code);
            
            log.debug("Sending SMS to {} with script: {}", maskPhone(phone), smsScriptPath);
            
            ProcessBuilder pb = new ProcessBuilder("bash", smsScriptPath, phone, smsBody);
            pb.redirectErrorStream(true);
            
            Process process = pb.start();
            
            // Read output
            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line);
                }
            }
            
            int exitCode = process.waitFor();
            
            if (exitCode == 0) {
                log.info("SMS script executed successfully for {}", maskPhone(phone));
                return true;
            } else {
                log.warn("SMS script exited with code {} for {}: {}", exitCode, maskPhone(phone), output);
                return false;
            }
        } catch (Exception e) {
            log.error("Failed to execute SMS script for {}: {}", maskPhone(phone), e.getMessage());
            return false;
        }
    }

    public boolean verifyCode(String phone, String code) {
        String codeKey = SMS_CODE_PREFIX + phone;
        String savedCode = get(codeKey);

        if (savedCode == null) {
            // For dev mode: accept any 6-digit code when SMS is disabled
            if (!smsEnabled && code != null && code.matches("\\d{6}")) {
                log.info("Dev mode: accepting any valid code format for {}", maskPhone(phone));
                return true;
            }
            return false;
        }

        boolean valid = savedCode.equals(code);
        if (valid) {
            delete(codeKey);
            log.info("Code verified successfully for {}", maskPhone(phone));
        } else {
            log.warn("Invalid code attempt for {}", maskPhone(phone));
        }
        return valid;
    }

    private String generateCode() {
        Random random = new Random();
        int code = 100000 + random.nextInt(900000);
        return String.valueOf(code);
    }

    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) {
            return "***";
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }

    // Cache abstraction methods - support both Redis and Memory cache
    private void set(String key, String value, long timeout, TimeUnit unit) {
        if (redisTemplate != null) {
            try {
                redisTemplate.opsForValue().set(key, value, timeout, unit);
                return;
            } catch (Exception e) {
                log.warn("Redis set failed, fallback to memory cache: {}", e.getMessage());
            }
        }
        if (memoryCacheService != null) {
            memoryCacheService.set(key, value, timeout, unit);
        }
    }

    private String get(String key) {
        if (redisTemplate != null) {
            try {
                return redisTemplate.opsForValue().get(key);
            } catch (Exception e) {
                log.warn("Redis get failed, fallback to memory cache: {}", e.getMessage());
            }
        }
        if (memoryCacheService != null) {
            return memoryCacheService.get(key);
        }
        return null;
    }

    private Boolean setIfAbsent(String key, String value, long timeout, TimeUnit unit) {
        if (redisTemplate != null) {
            try {
                return redisTemplate.opsForValue().setIfAbsent(key, value, timeout, unit);
            } catch (Exception e) {
                log.warn("Redis setIfAbsent failed, fallback to memory cache: {}", e.getMessage());
            }
        }
        if (memoryCacheService != null) {
            return memoryCacheService.setIfAbsent(key, value, timeout, unit);
        }
        return true;
    }

    private void delete(String key) {
        if (redisTemplate != null) {
            try {
                redisTemplate.delete(key);
                return;
            } catch (Exception e) {
                log.warn("Redis delete failed, fallback to memory cache: {}", e.getMessage());
            }
        }
        if (memoryCacheService != null) {
            memoryCacheService.delete(key);
        }
    }
}
