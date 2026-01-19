package com.slimup.service;

import com.slimup.common.exception.BusinessException;
import com.slimup.dto.request.UpdateProfileRequest;
import com.slimup.dto.response.UserProfileResponse;
import com.slimup.entity.User;
import com.slimup.integration.face.FaceRecognitionService;
import com.slimup.integration.oss.OssUploadService;
import com.slimup.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final OssUploadService ossUploadService;
    private final FaceRecognitionService faceRecognitionService;

    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
    }

    public UserProfileResponse getProfile(Long userId) {
        User user = getUserById(userId);
        return UserProfileResponse.fromEntity(user);
    }

    @Transactional
    public UserProfileResponse updateProfile(Long userId, UpdateProfileRequest request) {
        User user = getUserById(userId);

        if (request.getNickname() != null) {
            user.setNickname(request.getNickname());
        }
        if (request.getInitialWeight() != null) {
            user.setInitialWeight(request.getInitialWeight());
            // If first time setting, also set current weight
            if (user.getCurrentWeight() == null || user.getCurrentWeight().doubleValue() == 0) {
                user.setCurrentWeight(request.getInitialWeight());
            }
        }
        if (request.getTargetLoss() != null) {
            user.setTargetLoss(request.getTargetLoss());
        }

        user = userRepository.save(user);
        log.info("User profile updated: {}", userId);

        return UserProfileResponse.fromEntity(user);
    }

    @Transactional
    public String uploadAvatar(Long userId, MultipartFile file) {
        User user = getUserById(userId);

        String avatarUrl = ossUploadService.uploadAvatar(userId, file);
        user.setAvatarUrl(avatarUrl);
        userRepository.save(user);

        log.info("User avatar uploaded: {}", userId);
        return avatarUrl;
    }

    @Transactional
    public void registerFace(Long userId, MultipartFile file) {
        User user = getUserById(userId);

        // Upload image first
        String imageUrl = ossUploadService.uploadAvatar(userId, file);

        // Detect face in image
        boolean hasFace = faceRecognitionService.detectFace(imageUrl);
        if (!hasFace) {
            throw new BusinessException("NO_FACE_DETECTED", "未检测到人脸，请重新拍摄");
        }

        // Save face reference URL (or could save feature vector)
        user.setFaceFeature(imageUrl);
        if (user.getAvatarUrl() == null || user.getAvatarUrl().isEmpty()) {
            user.setAvatarUrl(imageUrl);
        }
        userRepository.save(user);

        log.info("User face registered: {}", userId);
    }

    @Transactional
    public void updateReminderTime(Long userId, String reminderTime) {
        User user = getUserById(userId);
        user.setReminderTime(java.time.LocalTime.parse(reminderTime));
        userRepository.save(user);
        log.info("User reminder time updated: {} -> {}", userId, reminderTime);
    }
}
