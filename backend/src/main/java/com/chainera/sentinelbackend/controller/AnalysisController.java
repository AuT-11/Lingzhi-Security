package com.chainera.sentinelbackend.controller;

import com.chainera.sentinelbackend.common.ApiResponse;
import com.chainera.sentinelbackend.common.BusinessException;
import com.chainera.sentinelbackend.security.AuthContext;
import com.chainera.sentinelbackend.service.AppDataService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analysis")
public class AnalysisController {

    private final AppDataService appDataService;

    public AnalysisController(AppDataService appDataService) {
        this.appDataService = appDataService;
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<Map<String, Object>> upload(@RequestPart("file") MultipartFile file,
                                                   @RequestParam String modality,
                                                   @RequestParam(required = false) String fileName,
                                                   @RequestParam(required = false) String source) throws IOException {
        String finalFileName = StringUtils.hasText(fileName) ? fileName : file.getOriginalFilename();
        if (file.isEmpty() || !StringUtils.hasText(finalFileName) || finalFileName.length() > 255
            || (source != null && source.length() > 32)) {
            throw new BusinessException(400, "文件或上传参数不合法");
        }
        try (InputStream input = file.getInputStream()) {
            var resource = appDataService.saveFileResource(
                AuthContext.getCurrentUserId(), finalFileName, modality, source, file.getSize(), input
            );
            return ApiResponse.success(Map.of(
                "fileId", resource.getFileId(), "fileName", resource.getFileName(), "modality", resource.getModality()
            ));
        }
    }

    @PostMapping("/upload-text")
    public ApiResponse<Map<String, Object>> uploadText(@Valid @RequestBody UploadTextRequest request) {
        var resource = appDataService.saveTextResource(AuthContext.getCurrentUserId(), request.title(), request.content(), request.source());
        return ApiResponse.success(Map.of("fileId", resource.getFileId(), "modality", resource.getModality(), "length", request.content().length()));
    }

    @PostMapping("/tasks")
    public ApiResponse<Map<String, Object>> createTask(@Valid @RequestBody CreateTaskRequest request) {
        var task = appDataService.createTask(AuthContext.getCurrentUserId(), request.inputs(), request.sceneType(), request.analysisMode());
        return ApiResponse.success(Map.of("taskId", task.getTaskId(), "status", task.getStatus()));
    }

    @GetMapping("/tasks/{taskId}/progress")
    public ApiResponse<Map<String, Object>> progress(@PathVariable String taskId) {
        return ApiResponse.success(appDataService.getTaskProgress(AuthContext.getCurrentUserId(), taskId));
    }

    @GetMapping("/tasks/{taskId}/result")
    public ApiResponse<Map<String, Object>> result(@PathVariable String taskId) {
        return ApiResponse.success(appDataService.getTaskResult(AuthContext.getCurrentUserId(), taskId));
    }

    @GetMapping("/history")
    public ApiResponse<List<Map<String, Object>>> history() {
        return ApiResponse.success(appDataService.getAllTaskResults(AuthContext.getCurrentUserId()));
    }

    public record UploadTextRequest(@NotBlank @Size(max = 20000) String content,
                                    @Size(max = 255) String title, @Size(max = 32) String source) {}

    public record CreateTaskRequest(@NotEmpty @Size(max = 10) List<Map<String, String>> inputs,
                                    @NotBlank @Size(max = 64) String sceneType,
                                    @NotBlank @Size(max = 32) String analysisMode) {}
}
