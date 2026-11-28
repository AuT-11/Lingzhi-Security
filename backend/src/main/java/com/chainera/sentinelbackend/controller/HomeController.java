package com.chainera.sentinelbackend.controller;

import com.chainera.sentinelbackend.common.ApiResponse;
import com.chainera.sentinelbackend.common.BusinessException;
import com.chainera.sentinelbackend.security.AuthContext;
import com.chainera.sentinelbackend.service.AppDataService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/home")
public class HomeController {

    private final AppDataService appDataService;

    public HomeController(AppDataService appDataService) {
        this.appDataService = appDataService;
    }

    @GetMapping("/report/{userId}")
    public ApiResponse<Map<String, Object>> report(@PathVariable Long userId) {
        if (!userId.equals(AuthContext.getCurrentUserId())) {
            throw new BusinessException(403, "无权查看其他用户报告");
        }
        return ApiResponse.success(appDataService.getUserReport(userId));
    }
}
