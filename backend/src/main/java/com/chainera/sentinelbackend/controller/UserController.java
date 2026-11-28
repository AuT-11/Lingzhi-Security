package com.chainera.sentinelbackend.controller;

import com.chainera.sentinelbackend.common.ApiResponse;
import com.chainera.sentinelbackend.security.AuthContext;
import com.chainera.sentinelbackend.service.AppDataService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final AppDataService appDataService;

    public UserController(AppDataService appDataService) {
        this.appDataService = appDataService;
    }

    @GetMapping("/profile")
    public ApiResponse<Map<String, Object>> profile() {
        return ApiResponse.success(appDataService.toUserProfile(appDataService.getUser(AuthContext.getCurrentUserId())));
    }

    @PutMapping("/profile")
    public ApiResponse<Void> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        appDataService.updateUser(AuthContext.getCurrentUserId(), request.nickname(), request.phone(), request.avatar());
        return ApiResponse.successMessage("修改成功");
    }

    public record UpdateProfileRequest(@NotBlank @Size(max = 64) String nickname,
                                       @NotBlank @Pattern(regexp = "[0-9]{11}") String phone,
                                       @Size(max = 8192) String avatar) {}
}
