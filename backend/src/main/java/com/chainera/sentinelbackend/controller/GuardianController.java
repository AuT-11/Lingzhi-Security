package com.chainera.sentinelbackend.controller;

import com.chainera.sentinelbackend.common.ApiResponse;
import com.chainera.sentinelbackend.security.AuthContext;
import com.chainera.sentinelbackend.service.AppDataService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/guardian")
public class GuardianController {

    private final AppDataService appDataService;

    public GuardianController(AppDataService appDataService) {
        this.appDataService = appDataService;
    }

    @GetMapping("/info")
    public ApiResponse<List<Map<String, Object>>> info() {
        List<Map<String, Object>> list = appDataService.getGuardians(AuthContext.getCurrentUserId())
            .stream()
            .map(appDataService::toGuardianMap)
            .toList();
        return ApiResponse.success(list);
    }

    @PostMapping("/bind")
    public ApiResponse<Map<String, Object>> bind(@Valid @RequestBody BindGuardianRequest request) {
        var guardian = appDataService.bindGuardian(AuthContext.getCurrentUserId(), request.guardianPhone());
        return ApiResponse.success("监护人绑定成功", appDataService.toGuardianMap(guardian));
    }

    @DeleteMapping("/unbind/{guardianId}")
    public ApiResponse<Void> unbind(@PathVariable Long guardianId) {
        appDataService.unbindGuardian(AuthContext.getCurrentUserId(), guardianId);
        return ApiResponse.successMessage("监护人解绑成功");
    }

    public record BindGuardianRequest(@NotBlank @Pattern(regexp = "[0-9]{11}") String guardianPhone) {}
}
