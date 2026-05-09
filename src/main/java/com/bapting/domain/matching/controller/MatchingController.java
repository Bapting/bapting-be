package com.bapting.domain.matching.controller;

import com.bapting.common.security.SecurityUtils;
import com.bapting.common.web.ApiResponse;
import com.bapting.domain.matching.dto.CreateMatchRequest;
import com.bapting.domain.matching.dto.MatchRequestResponse;
import com.bapting.domain.matching.service.MatchingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/matching")
public class MatchingController {

    private final MatchingService matchingService;

    public MatchingController(MatchingService matchingService) {
        this.matchingService = matchingService;
    }

    @PostMapping("/requests")
    public ApiResponse<MatchRequestResponse> createRequest(@RequestBody @Valid CreateMatchRequest request) {
        return ApiResponse.ok(matchingService.createRequest(SecurityUtils.currentUserId(), request));
    }

    @GetMapping("/requests/{requestId}")
    public ApiResponse<MatchRequestResponse> getRequest(@PathVariable Long requestId) {
        return ApiResponse.ok(matchingService.getRequest(SecurityUtils.currentUserId(), requestId));
    }

    @PostMapping("/requests/{requestId}/relax")
    public ApiResponse<MatchRequestResponse> relaxRequest(@PathVariable Long requestId) {
        return ApiResponse.ok(matchingService.relaxRequest(SecurityUtils.currentUserId(), requestId));
    }

    @DeleteMapping("/requests/{requestId}")
    public ApiResponse<Void> cancelRequest(@PathVariable Long requestId) {
        matchingService.cancelRequest(SecurityUtils.currentUserId(), requestId);
        return ApiResponse.ok(null);
    }
}
