package com.chainera.sentinelbackend.service;

import com.chainera.sentinelbackend.model.StoredResource;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class TextRiskRules {
    private static final List<Rule> RULES = List.of(
        new Rule("冒充身份", 1, List.of("安全账户", "涉嫌洗钱", "配合调查", "公检法")),
        new Rule("投资理财", 2, List.of("稳赚不赔", "高额收益", "内幕消息", "保证收益")),
        new Rule("刷单返利", 3, List.of("刷单", "做任务返利", "垫付", "补单")),
        new Rule("贷款征信", 4, List.of("征信修复", "刷流水", "贷款保证金", "先交解冻费")),
        new Rule("社交诱导", 5, List.of("急需用钱", "不要告诉家人", "帮忙转账")),
        new Rule("交易消费", 6, List.of("加客服退款", "脱离平台", "私下付款", "取消自动扣费")),
        new Rule("账户与设备", 7, List.of("验证码", "屏幕共享", "远程控制", "下载陌生软件"))
    );

    private TextRiskRules() {}

    static Map<String, Object> analyze(List<StoredResource> resources, String taskId) {
        List<String> texts = resources.stream().map(TextRiskRules::readableText)
            .filter(text -> !text.isBlank()).toList();
        List<String> keywords = RULES.stream().flatMap(rule -> rule.matches(texts).stream()).distinct().toList();
        Rule focus = RULES.stream().filter(rule -> !rule.matches(texts).isEmpty())
            .max(java.util.Comparator.comparingInt(rule -> rule.matches(texts).size())).orElse(null);
        long unassessed = resources.size() - texts.size();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("taskId", taskId);
        result.put("analysisMethod", "keyword_rules");
        result.put("riskLevel", texts.isEmpty() ? "UNKNOWN" : keywords.isEmpty() ? "LOW" : keywords.size() == 1 ? "MEDIUM" : "HIGH");
        result.put("riskScore", texts.isEmpty() ? null : Math.min(0.95, 0.10 + 0.40 * keywords.size()));
        result.put("fraudType", focus == null ? "未识别类型" : focus.category());
        result.put("personalGuideId", focus == null ? 1 : focus.guideId());
        String summary = texts.isEmpty() ? "没有可筛查的文本，请粘贴文字或提交 UTF-8 TXT 文件。"
            : keywords.isEmpty() ? "文本未命中当前规则。请继续通过官方渠道核实可疑信息。"
            : "文本命中了反诈提示词，请通过官方渠道核实身份及资金要求。";
        if (!texts.isEmpty() && unassessed > 0) {
            summary += " 本次有 " + unassessed + " 项材料仅记录上传信息。";
        }
        result.put("summary", summary);
        result.put("fusionEvidence", keywords.stream().map(word -> "命中词语：" + word).toList());
        result.put("modalResults", Map.of("text", Map.of("keywords", keywords)));
        return result;
    }

    private static String readableText(StoredResource resource) {
        String content = resource.getContent();
        if (content == null) {
            return "";
        }
        if ("text".equals(resource.getModality())) {
            return content;
        }
        // 旧版 TXT 通过文件摘要的最后一个字段存储文本预览。
        if ("document".equals(resource.getModality())
            && resource.getFileName().toLowerCase(java.util.Locale.ROOT).endsWith(".txt")) {
            int preview = content.indexOf("; preview=");
            return preview < 0 ? "" : content.substring(preview + "; preview=".length());
        }
        return "";
    }

    private record Rule(String category, int guideId, List<String> keywords) {
        List<String> matches(List<String> texts) {
            return keywords.stream().filter(word -> texts.stream().anyMatch(text -> text.contains(word))).toList();
        }
    }
}
