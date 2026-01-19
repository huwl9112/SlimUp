package com.slimup.integration.oss;

import com.aliyun.oss.OSS;
import com.slimup.common.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Slf4j
@Service
public class OssUploadService {

    @Autowired(required = false)
    private OSS ossClient;

    @Value("${aliyun.oss.bucket:slimup-dev}")
    private String bucket;

    @Value("${aliyun.oss.endpoint:oss-cn-hangzhou.aliyuncs.com}")
    private String endpoint;

    private static final String AVATAR_PREFIX = "avatars";
    private static final String CHECKIN_PREFIX = "checkins";
    private static final String WEIGHT_PREFIX = "weights";

    public String uploadAvatar(Long userId, MultipartFile file) {
        String key = buildKey(AVATAR_PREFIX, userId, file);
        return upload(key, file);
    }

    public String uploadCheckInPhoto(Long userId, MultipartFile file) {
        String key = buildKey(CHECKIN_PREFIX, userId, file);
        return upload(key, file);
    }

    public String uploadWeightPhoto(Long userId, MultipartFile file) {
        String key = buildKey(WEIGHT_PREFIX, userId, file);
        return upload(key, file);
    }

    private String buildKey(String prefix, Long userId, MultipartFile file) {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String filename = UUID.randomUUID().toString().replace("-", "") + extension;
        return String.format("%s/%d/%s/%s", prefix, userId, date, filename);
    }

    private String upload(String key, MultipartFile file) {
        // In dev mode without OSS, return mock URL
        if (ossClient == null) {
            log.info("Dev mode: OSS not configured, returning mock URL for key: {}", key);
            return String.format("https://%s.mock-oss.local/%s", bucket, key);
        }

        try {
            ossClient.putObject(bucket, key, file.getInputStream());
            String url = String.format("https://%s.%s/%s", bucket, endpoint, key);
            log.info("File uploaded to OSS: {}", url);
            return url;
        } catch (IOException e) {
            log.error("Failed to upload file to OSS", e);
            throw new BusinessException("UPLOAD_FAILED", "文件上传失败");
        }
    }

    public void delete(String url) {
        if (ossClient == null) {
            log.info("Dev mode: OSS not configured, skip delete for: {}", url);
            return;
        }
        
        try {
            // Extract key from URL
            String key = url.substring(url.indexOf(bucket) + bucket.length() + 1 + endpoint.length() + 1);
            ossClient.deleteObject(bucket, key);
            log.info("File deleted from OSS: {}", url);
        } catch (Exception e) {
            log.warn("Failed to delete file from OSS: {}", url, e);
        }
    }
}
