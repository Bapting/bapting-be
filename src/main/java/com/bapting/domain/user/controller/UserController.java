package com.bapting.domain.user.controller;

import com.bapting.common.security.SecurityUtils;
import com.bapting.common.web.ApiResponse;
import com.bapting.domain.user.dto.MeResponse;
import com.bapting.domain.user.dto.UpdateMyProfileRequest;
import com.bapting.domain.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ApiResponse<MeResponse> getMe() {
        return ApiResponse.ok(userService.getMe(SecurityUtils.currentUserId()));
    }

    @PatchMapping("/me")
    public ApiResponse<MeResponse> updateMe(@RequestBody @Valid UpdateMyProfileRequest request) {
        return ApiResponse.ok(userService.updateMe(SecurityUtils.currentUserId(), request));
    }
}
