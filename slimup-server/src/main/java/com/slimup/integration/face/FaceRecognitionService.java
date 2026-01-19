package com.slimup.integration.face;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * 人脸识别服务
 * 开发模式使用Mock实现，生产环境需要配置阿里云人脸识别API
 */
@Slf4j
@Service
public class FaceRecognitionService {

    @Value("${aliyun.access-key-id:}")
    private String accessKeyId;

    /**
     * 检测图片中是否包含人脸
     */
    public boolean detectFace(String imageUrl) {
        log.info("Face detection for: {}", imageUrl);
        // Mock实现：总是返回true
        return true;
    }

    /**
     * 比较两张人脸，返回相似度评分 (0-100)
     */
    public double compareFaces(String imageUrlA, String imageUrlB) {
        log.info("Face comparison: {} vs {}", imageUrlA, imageUrlB);
        // Mock实现：返回90分
        return 90.0;
    }

    /**
     * 验证打卡照片中的人脸是否与注册人脸匹配
     */
    public FaceVerifyResult verifyFace(String registeredImageUrl, String checkImageUrl) {
        return verifyFace(registeredImageUrl, checkImageUrl, 80.0);
    }

    public FaceVerifyResult verifyFace(String registeredImageUrl, String checkImageUrl, double threshold) {
        if (!detectFace(checkImageUrl)) {
            return new FaceVerifyResult(false, 0, "未检测到人脸");
        }

        double score = compareFaces(registeredImageUrl, checkImageUrl);
        boolean passed = score >= threshold;

        String message = passed ? "验证通过" : "人脸不匹配";
        return new FaceVerifyResult(passed, score, message);
    }

    @Data
    @AllArgsConstructor
    public static class FaceVerifyResult {
        private boolean passed;
        private double score;
        private String message;
    }
}
