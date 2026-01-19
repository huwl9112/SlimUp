package com.slimup.integration.voice;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * 语音呼叫服务
 * 开发模式使用Mock实现，生产环境需要配置阿里云语音服务API
 */
@Slf4j
@Service
public class AliyunVoiceService {

    @Value("${aliyun.access-key-id:}")
    private String accessKeyId;

    @Value("${aliyun.voice.called-show-number:}")
    private String calledShowNumber;

    /**
     * 发起语音提醒电话
     * @param phone 目标手机号
     * @param nickname 用户昵称，用于TTS
     * @return 呼叫ID，如果失败返回null
     */
    public String makeReminderCall(String phone, String nickname) {
        log.info("Voice call reminder to {} ({})", phone, nickname);
        
        // Mock实现：返回模拟的callId
        String mockCallId = "DEV_CALL_" + System.currentTimeMillis();
        log.info("Mock voice call initiated: callId={}", mockCallId);
        
        return mockCallId;
    }
}
