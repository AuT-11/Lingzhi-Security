package com.chainera.sentinelbackend.controller;

import com.chainera.sentinelbackend.common.ApiResponse;
import com.chainera.sentinelbackend.security.TokenService;
import com.chainera.sentinelbackend.service.AppDataService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AppDataService appDataService;
    private final TokenService tokenService;

    public AuthController(AppDataService appDataService, TokenService tokenService) {
        this.appDataService = appDataService;
        this.tokenService = tokenService;
    }

    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@Valid @RequestBody LoginRequest request) {
        var user = appDataService.authenticate(request.username(), request.password());
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("token", tokenService.generateToken(user.getId()));
        payload.put("userInfo", appDataService.toLoginUser(user));
        return ApiResponse.success(payload);
    }

    @PostMapping("/register")
    public ApiResponse<Map<String, Object>> register(@Valid @RequestBody RegisterRequest request) {
        Long userId = appDataService.register(request.username(), request.password(), request.nickname(), request.phone());
        return ApiResponse.success(Map.of("userId", userId));
    }

    public record LoginRequest(@NotBlank @Size(max = 64) String username,
                               @NotBlank @Size(max = 128) String password) {}

    public record RegisterRequest(
        @NotBlank @Size(max = 64) String username,
        @NotBlank @Size(min = 8, max = 128) @Pattern(regexp = "(?s)(?=.*[a-zA-Z])(?=.*[0-9]).*") String password,
        @NotBlank @Size(max = 64) String nickname,
        @NotBlank @Pattern(regexp = "[0-9]{11}") String phone
    ) {}
}
