package com.chainera.sentinelbackend.service;

import com.chainera.sentinelbackend.common.BusinessException;
import com.chainera.sentinelbackend.model.AnalysisTask;
import com.chainera.sentinelbackend.model.GeneratedReport;
import com.chainera.sentinelbackend.model.Guardian;
import com.chainera.sentinelbackend.model.StoredResource;
import com.chainera.sentinelbackend.model.User;
import com.chainera.sentinelbackend.repository.AnalysisTaskRepository;
import com.chainera.sentinelbackend.repository.GeneratedReportRepository;
import com.chainera.sentinelbackend.repository.GuardianRepository;
import com.chainera.sentinelbackend.repository.StoredResourceRepository;
import com.chainera.sentinelbackend.repository.UserRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.DoubleSummaryStatistics;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class AppDataService {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String PASSWORD_PREFIX = "{pbkdf2}";
    private final Pbkdf2PasswordEncoder passwordEncoder = Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();
    private final String dummyPasswordHash = passwordEncoder.encode(UUID.randomUUID().toString());

    private final UserRepository userRepository;
    private final GuardianRepository guardianRepository;
    private final StoredResourceRepository storedResourceRepository;
    private final AnalysisTaskRepository analysisTaskRepository;
    private final GeneratedReportRepository generatedReportRepository;
    private final ObjectMapper objectMapper;

    public AppDataService(UserRepository userRepository,
                          GuardianRepository guardianRepository,
                          StoredResourceRepository storedResourceRepository,
                          AnalysisTaskRepository analysisTaskRepository,
                          GeneratedReportRepository generatedReportRepository,
                          ObjectMapper objectMapper) {
        this.userRepository = userRepository;
        this.guardianRepository = guardianRepository;
        this.storedResourceRepository = storedResourceRepository;
        this.analysisTaskRepository = analysisTaskRepository;
        this.generatedReportRepository = generatedReportRepository;
        this.objectMapper = objectMapper;
    }

    public User authenticate(String username, String password) {
        User user = userRepository.findByUsername(username.strip()).orElse(null);
        if (user == null) {
            passwordEncoder.matches(password, dummyPasswordHash);
            throw new BusinessException(400, "用户名或密码错误");
        }
        String storedPassword = user.getPassword();
        if (!storedPassword.startsWith(PASSWORD_PREFIX)
            || !passwordEncoder.matches(password, storedPassword.substring(PASSWORD_PREFIX.length()))) {
            throw new BusinessException(400, "用户名或密码错误");
        }
        return user;
    }

    public void migrateLegacyPasswords() {
        for (User user : userRepository.findAll()) {
            if (!user.getPassword().matches("\\{pbkdf2}[0-9a-f]{96}")) {
                user.setPassword(PASSWORD_PREFIX + passwordEncoder.encode(user.getPassword()));
            }
        }
    }

    public Long register(String username, String password, String nickname, String phone) {
        username = username.strip();
        if (userRepository.existsByUsername(username)) {
            throw new BusinessException(400, "用户名已存在");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(PASSWORD_PREFIX + passwordEncoder.encode(password));
        user.setNickname(nickname);
        user.setPhone(phone);
        return userRepository.save(user).getId();
    }

    @Transactional(readOnly = true)
    public User getUser(long userId) {
        return userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException(404, "用户不存在"));
    }

    public void updateUser(long userId, String nickname, String phone, String avatar) {
        User user = getUser(userId);
        user.setNickname(nickname);
        user.setPhone(phone);
        if (avatar != null && !avatar.equals(user.getAvatar())) {
            if (!avatar.isBlank() && !avatar.matches("data:image/jpeg;base64,[A-Za-z0-9+/]+={0,2}")) {
                throw new BusinessException(400, "头像图片格式不合法");
            }
            user.setAvatar(avatar);
        }
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public List<Guardian> getGuardians(long userId) {
        return guardianRepository.findByUserIdOrderByGuardianIdDesc(userId);
    }

    public Guardian bindGuardian(long userId, String guardianPhone) {
        User user = getUser(userId);
        Guardian guardian = new Guardian();
        guardian.setUser(user);
        guardian.setGuardianName("监护人" + System.currentTimeMillis() % 10000);
        guardian.setGuardianPhone(maskPhone(guardianPhone));
        guardian.setRelationship("家属");
        return guardianRepository.save(guardian);
    }

    public void unbindGuardian(long userId, long guardianId) {
        Guardian guardian = guardianRepository.findByGuardianIdAndUserId(guardianId, userId)
            .orElseThrow(() -> new BusinessException(404, "监护人不存在"));
        guardianRepository.delete(guardian);
    }

    public StoredResource saveTextResource(long userId, String title, String content, String source) {
        StoredResource resource = new StoredResource();
        resource.setFileId("t_" + UUID.randomUUID().toString().replace("-", ""));
        resource.setUser(getUser(userId));
        resource.setFileName(StringUtils.hasText(title) ? title : "文本分析");
        resource.setModality("text");
        resource.setSource(source);
        resource.setContent(content);
        return storedResourceRepository.save(resource);
    }

    public StoredResource saveFileResource(long userId, String fileName, String modality, String source,
                                           long fileSize, InputStream content) throws IOException {
        StoredResource resource = new StoredResource();
        resource.setFileId("f_" + UUID.randomUUID().toString().replace("-", ""));
        resource.setUser(getUser(userId));
        resource.setFileName(fileName);
        String resolvedModality = resolveModality(fileName, modality);
        resource.setModality(resolvedModality);
        resource.setSource(source);
        resource.setContent(buildStoredFileSummary(fileName, resolvedModality, fileSize, content));
        return storedResourceRepository.save(resource);
    }

    public AnalysisTask createTask(long userId, List<Map<String, String>> inputs, String sceneType, String analysisMode) {
        var resources = inputs.stream()
            .map(input -> findOwnedResource(userId, input == null ? null : input.get("fileId")))
            .toList();
        var normalizedInputs = resources.stream()
            .map(resource -> Map.of("fileId", resource.getFileId(), "modality", resource.getModality()))
            .toList();

        AnalysisTask task = new AnalysisTask();
        task.setTaskId("task_" + UUID.randomUUID().toString().replace("-", ""));
        task.setUser(getUser(userId));
        task.setStatus("SUCCESS");
        task.setProgress(100);
        task.setCurrentStep("规则筛查完成");
        task.setSceneType(sceneType);
        task.setAnalysisMode(analysisMode);
        task.setInputsJson(writeJson(normalizedInputs));
        task.setResultJson(writeJson(TextRiskRules.analyze(resources, task.getTaskId())));
        return analysisTaskRepository.save(task);
    }

    public Map<String, Object> getTaskProgress(long userId, String taskId) {
        AnalysisTask task = getTask(taskId, userId);
        // 已有数据库可能包含原版尚未完成的任务。
        if (!"FAILED".equals(task.getStatus()) && !StringUtils.hasText(task.getResultJson())) {
            var resources = readInputs(task).stream()
                .map(input -> findOwnedResource(userId, input.get("fileId")))
                .toList();
            task.setStatus("SUCCESS");
            task.setProgress(100);
            task.setCurrentStep("规则筛查完成");
            task.setResultJson(writeJson(TextRiskRules.analyze(resources, task.getTaskId())));
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("taskId", task.getTaskId());
        payload.put("status", task.getStatus());
        payload.put("progress", task.getProgress());
        payload.put("currentStep", task.getCurrentStep());
        return payload;
    }

    public Map<String, Object> getTaskResult(long userId, String taskId) {
        AnalysisTask task = getTask(taskId, userId);
        if (!StringUtils.hasText(task.getResultJson())) {
            getTaskProgress(userId, taskId);
            task = getTask(taskId, userId);
        }
        if (!"SUCCESS".equals(task.getStatus())) {
            throw new BusinessException(400, "分析尚未完成");
        }
        return readMap(task.getResultJson());
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getTaskResult(AnalysisTask task) {
        if (task == null || !StringUtils.hasText(task.getResultJson())) {
            return null;
        }
        return readMap(task.getResultJson());
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAllTaskResults(long userId) {
        return analysisTaskRepository.findByUserIdAndStatusOrderByCreatedAtDesc(userId, "SUCCESS")
            .stream()
            .filter(task -> StringUtils.hasText(task.getResultJson()))
            .<Map<String, Object>>map(task -> {
                var result = new LinkedHashMap<>(Objects.requireNonNull(getTaskResult(task)));
                result.put("createdAt", format(task.getCreatedAt()));
                result.putIfAbsent("analysisMethod", "legacy_demo");
                return result;
            })
            .toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getUserReport(long userId) {
        User user = getUser(userId);
        List<Map<String, Object>> allResults = getReportTaskResults(userId);

        int analysisCount = allResults.size();
        int highRiskCount = (int) allResults.stream().filter(item -> "HIGH".equals(item.get("riskLevel"))).count();
        int mediumRiskCount = (int) allResults.stream().filter(item -> "MEDIUM".equals(item.get("riskLevel"))).count();
        int lowRiskCount = (int) allResults.stream().filter(item -> "LOW".equals(item.get("riskLevel"))).count();

        DoubleSummaryStatistics statistics = allResults.stream()
            .map(item -> item.get("riskScore"))
            .filter(Number.class::isInstance)
            .mapToDouble(value -> {
                double score = ((Number) value).doubleValue();
                return score <= 1 ? score * 100 : score;
            })
            .summaryStatistics();
        Integer riskScore = statistics.getCount() == 0 ? null : (int) Math.round(statistics.getAverage());

        String topFraudType = allResults.stream()
            .filter(item -> !"UNKNOWN".equals(item.get("riskLevel")) && !"LOW".equals(item.get("riskLevel")))
            .collect(Collectors.groupingBy(item -> String.valueOf(item.getOrDefault("fraudType", "未知风险")), Collectors.counting()))
            .entrySet()
            .stream()
            .max(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey)
            .orElse("暂无");

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("userId", user.getId());
        report.put("riskScore", riskScore);
        report.put("analysisCount", analysisCount);
        report.put("highRiskCount", highRiskCount);
        report.put("mediumRiskCount", mediumRiskCount);
        report.put("lowRiskCount", lowRiskCount);
        report.put("topFraudType", topFraudType);
        report.put("riskOverview", buildRiskOverview(analysisCount, highRiskCount, mediumRiskCount, lowRiskCount, topFraudType));
        report.put("personalAdvice", buildPersonalAdvice(analysisCount, highRiskCount, mediumRiskCount, lowRiskCount, topFraudType));
        return report;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getReportTaskResults(long userId) {
        return getAllTaskResults(userId).stream()
            .filter(result -> "keyword_rules".equals(result.get("analysisMethod")))
            .toList();
    }

    public GeneratedReport generateReport(long userId, byte[] pdfBytes) {
        GeneratedReport report = new GeneratedReport();
        report.setUser(getUser(userId));
        report.setPdfBytes(pdfBytes);
        return generatedReportRepository.save(report);
    }

    @Transactional(readOnly = true)
    public GeneratedReport getReport(long userId, long reportId) {
        return generatedReportRepository.findByReportIdAndUserId(reportId, userId)
            .orElseThrow(() -> new BusinessException(404, "报告不存在"));
    }

    @Transactional(readOnly = true)
    public AnalysisTask getLatestTask(long userId) {
        return analysisTaskRepository.findFirstByUserIdOrderByCreatedAtDesc(userId).orElse(null);
    }

    public Map<String, Object> toUserProfile(User user) {
        Map<String, Object> profile = new LinkedHashMap<>();
        profile.put("id", user.getId());
        profile.put("username", user.getUsername());
        profile.put("nickname", user.getNickname());
        profile.put("phone", user.getPhone());
        profile.put("avatar", user.getAvatar());
        profile.put("createdAt", format(user.getCreatedAt()));
        return profile;
    }

    public Map<String, Object> toLoginUser(User user) {
        Map<String, Object> profile = new LinkedHashMap<>();
        profile.put("id", user.getId());
        profile.put("username", user.getUsername());
        profile.put("nickname", user.getNickname());
        profile.put("avatar", user.getAvatar());
        return profile;
    }

    public Map<String, Object> toGuardianMap(Guardian guardian) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("guardianId", guardian.getGuardianId());
        item.put("guardianName", guardian.getGuardianName());
        item.put("guardianPhone", guardian.getGuardianPhone());
        item.put("relationship", guardian.getRelationship());
        item.put("bindTime", format(guardian.getBindTime()));
        return item;
    }

    private AnalysisTask getTask(String taskId, long userId) {
        return analysisTaskRepository.findByTaskIdAndUserId(taskId, userId)
            .orElseThrow(() -> new BusinessException(404, "任务不存在"));
    }

    private StoredResource findOwnedResource(long userId, String fileId) {
        if (!StringUtils.hasText(fileId)) {
            throw new BusinessException(400, "缺少文件资源编号");
        }
        return storedResourceRepository.findByFileIdAndUserId(fileId, userId)
            .orElseThrow(() -> new BusinessException(404, "文件资源不存在"));
    }

    private String format(LocalDateTime time) {
        return time == null ? null : time.format(FORMATTER);
    }

    private String resolveModality(String fileName, String requestedModality) {
        String lower = fileName == null ? "" : fileName.toLowerCase(Locale.ROOT);
        int separator = lower.lastIndexOf('.');
        String extension = separator > 0 ? lower.substring(separator + 1) : "";
        String actual = switch (extension) {
            case "mp3", "wav", "m4a" -> "audio";
            case "jpg", "jpeg", "png", "webp" -> "image";
            case "mp4", "mov" -> "video";
            case "pdf", "doc", "docx", "txt" -> "document";
            default -> throw new BusinessException(400, "不支持的文件格式");
        };
        if (!"multimodal".equalsIgnoreCase(requestedModality) && !actual.equals(requestedModality)) {
            throw new BusinessException(400, "文件扩展名与所选类型不匹配");
        }
        return actual;
    }

    private String buildStoredFileSummary(String fileName, String modality,
                                          long fileSize, InputStream content) throws IOException {
        StringBuilder summary = new StringBuilder("size=").append(fileSize).append(" bytes");

        if ("document".equals(modality) && fileName.toLowerCase(Locale.ROOT).endsWith(".txt")) {
            String preview = new String(content.readNBytes(60_000), StandardCharsets.UTF_8);
            preview = preview.replace('\u0000', ' ').replaceAll("\\s+", " ").trim();
            if (preview.length() > 20_000) {
                preview = preview.substring(0, 20_000);
            }
            if (StringUtils.hasText(preview)) {
                summary.append("; preview=").append(preview);
            }
        }
        return summary.toString();
    }

    private String maskPhone(String phone) {
        if (!StringUtils.hasText(phone) || phone.length() < 7) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }

    private List<Map<String, String>> readInputs(AnalysisTask task) {
        try {
            return objectMapper.readValue(task.getInputsJson(), new TypeReference<>() {});
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("任务输入反序列化失败", ex);
        }
    }

    private Map<String, Object> readMap(String value) {
        try {
            return objectMapper.readValue(value, new TypeReference<>() {});
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("JSON 反序列化失败", ex);
        }
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("JSON 序列化失败", ex);
        }
    }

    private String buildRiskOverview(int analysisCount,
                                     int highRiskCount,
                                     int mediumRiskCount,
                                     int lowRiskCount,
                                     String topFraudType) {
        if (analysisCount == 0) {
            return "当前暂无历史识别记录，建议先完成一次风险识别，以便生成更有针对性的防护建议。";
        }
        return "系统已综合分析您最近的 " + analysisCount + " 条识别记录，其中高风险 "
            + highRiskCount + " 条、中风险 " + mediumRiskCount + " 条、低风险 " + lowRiskCount
            + " 条。当前最需要重点关注的风险类型是“" + topFraudType + "”。";
    }

    private String buildPersonalAdvice(int analysisCount,
                                       int highRiskCount,
                                       int mediumRiskCount,
                                       int lowRiskCount,
                                       String topFraudType) {
        String focusAdvice = switch (topFraudType) {
            case "冒充客服类诈骗" -> "优先核验客服身份，所有退款、关闭会员、账户异常类通知都通过官方 App 或官方热线回拨确认。";
            case "贷款征信类诈骗" -> "遇到征信修复、低息贷款、刷流水要求时立即提高警惕，拒绝提前转账和提供验证码。";
            case "交易消费类诈骗" -> "对交易截图、付款二维码、订单异常通知保持二次确认，不轻信陌生人提供的支付路径。";
            case "技术入侵类诈骗" -> "拒绝远程控制、屏幕共享和陌生软件安装请求，发现异常设备权限时及时断网并修改密码。";
            default -> "对陌生私信、情感诱导、投资返利和紧急求助信息保持冷静，涉及转账时一定先与可信联系人核实。";
        };

        String habitAdvice;
        if (highRiskCount >= 2) {
            habitAdvice = "近期高风险记录较多，建议开启支付提醒、来电识别和家属协同提醒，重要操作先暂停 10 分钟再处理。";
        } else if (mediumRiskCount >= 2) {
            habitAdvice = "中风险记录较多，建议建立固定核验习惯：核验身份、核验渠道、核验资金去向后再继续操作。";
        } else if (analysisCount > 0) {
            habitAdvice = "请定期复盘识别记录，并通过官方渠道核实可疑信息。";
        } else {
            habitAdvice = "建议先完成风险识别，系统才能进一步生成针对性的建议。";
        }

        return "1. " + focusAdvice + "\n"
            + "2. " + habitAdvice + "\n"
            + "3. 遇到索要验证码、要求转账到“安全账户”、要求下载陌生软件的情况，请立即停止操作并通过官方渠道核实。\n"
            + "4. 建议结合历史记录重点学习与“" + topFraudType + "”相关的反诈课程，提高对高频风险场景的识别能力。";
    }
}
