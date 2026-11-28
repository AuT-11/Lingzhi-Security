package com.chainera.sentinelbackend.controller;

import com.chainera.sentinelbackend.common.ApiResponse;
import com.chainera.sentinelbackend.security.AuthContext;
import com.chainera.sentinelbackend.service.AppDataService;
import com.chainera.sentinelbackend.service.PdfService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/report")
public class ReportController {

    private final AppDataService appDataService;
    private final PdfService pdfService;

    public ReportController(AppDataService appDataService, PdfService pdfService) {
        this.appDataService = appDataService;
        this.pdfService = pdfService;
    }

    @PostMapping("/generate")
    public ApiResponse<Map<String, Object>> generate(@Valid @RequestBody GenerateReportRequest request) {
        Long userId = AuthContext.getCurrentUserId();
        if (!"latest".equals(request.taskId())) {
            appDataService.getTaskResult(userId, request.taskId());
        }
        var reportData = appDataService.getUserReport(userId);
        var allTaskResults = appDataService.getReportTaskResults(userId);
        var report = appDataService.generateReport(userId, pdfService.createPersonalizedReport(reportData, allTaskResults));

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("reportId", report.getReportId());
        payload.put("pdfUrl", "/api/report/" + report.getReportId() + "/download");
        return ApiResponse.success(payload);
    }

    @GetMapping("/{reportId}/download")
    public void download(@PathVariable Long reportId,
                         @RequestParam(defaultValue = "false") boolean inline,
                         HttpServletResponse response) throws IOException {
        Long userId = AuthContext.getCurrentUserId();
        var report = appDataService.getReport(userId, reportId);
        response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
        response.setContentType(MediaType.APPLICATION_PDF_VALUE);
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, (inline ? "inline" : "attachment") + "; filename=report-" + reportId + ".pdf");
        response.getOutputStream().write(report.getPdfBytes());
        response.flushBuffer();
    }

    public record GenerateReportRequest(@NotBlank String taskId) {
    }

}
