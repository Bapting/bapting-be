package com.bapting.domain.user.service;

import com.bapting.common.error.ApiException;
import com.bapting.common.error.ErrorCode;
import com.bapting.domain.user.dto.MeResponse;
import com.bapting.domain.user.dto.UpdateMyProfileRequest;
import com.bapting.domain.user.entity.User;
import com.bapting.domain.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public MeResponse getMe(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "User not found."));
        return new MeResponse(user.getId(), user.getStudentId(), user.getNickname());
    }

    @Transactional
    public MeResponse updateMe(Long userId, UpdateMyProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "User not found."));
        user.updateNickname(request.nickname());
        return new MeResponse(user.getId(), user.getStudentId(), user.getNickname());
    }
}
