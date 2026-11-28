package com.chainera.sentinelbackend.service;

import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
public class PdfService {
    private final BaseFont baseFont;

    public PdfService() throws IOException, DocumentException {
        String fontName = "LingzhiReportSans-Regular.ttf";
        try (var font = PdfService.class.getResourceAsStream("/fonts/" + fontName)) {
            if (font == null) {
                throw new IOException("缺少 PDF 中文字体");
            }
            baseFont = BaseFont.createFont(fontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED,
                false, font.readAllBytes(), null);
        }
    }

    public byte[] createPersonalizedReport(Map<String, Object> reportData,
                                           List<Map<String, Object>> taskResults) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 42, 42, 42, 42);
            PdfWriter.getInstance(document, outputStream);
            document.open();

            Font heroFont = new Font(baseFont, 24, Font.BOLD, new Color(17, 88, 176));
            Font subtitleFont = new Font(baseFont, 11, Font.NORMAL, new Color(107, 114, 128));
            Font sectionFont = new Font(baseFont, 15, Font.BOLD, new Color(31, 41, 55));
            Font labelFont = new Font(baseFont, 10, Font.BOLD, new Color(100, 116, 139));
            Font bodyFont = new Font(baseFont, 11, Font.NORMAL, new Color(17, 24, 39));
            Font bodyBoldFont = new Font(baseFont, 12, Font.BOLD, new Color(17, 24, 39));
            Font scoreFont = new Font(baseFont, 24, Font.BOLD, new Color(17, 88, 176));
            Font badgeFont = new Font(baseFont, 12, Font.BOLD, Color.WHITE);

            Map<String, Object> latestResult = taskResults.isEmpty() ? null : taskResults.get(0);

            document.add(title("个性化安全建议报告", heroFont));
            document.add(spaced(
                "生成日期："
                    + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy年MM月dd日"))
                    + "    基于全部历史识别记录汇总生成",
                subtitleFont,
                18
            ));

            PdfPTable overviewTable = new PdfPTable(new float[]{1.05f, 0.95f});
            overviewTable.setWidthPercentage(100);
            overviewTable.setSpacingBefore(4);
            overviewTable.setSpacingAfter(18);
            overviewTable.addCell(scoreCard(reportData, scoreFont, labelFont, bodyFont));
            overviewTable.addCell(statusCard(reportData, latestResult, badgeFont, labelFont, bodyFont, bodyBoldFont));
            document.add(overviewTable);

            document.add(section("整体风险概览", sectionFont));
            document.add(contentBlock(valueOf(reportData.get("riskOverview")), bodyFont, new Color(247, 249, 252), new Color(226, 232, 240), 14));

            document.add(section("历史记录分布", sectionFont));
            PdfPTable statsTable = new PdfPTable(new float[]{1, 1, 1, 1});
            statsTable.setWidthPercentage(100);
            statsTable.setSpacingAfter(16);
            statsTable.addCell(metricCell("总识别次数", valueOf(reportData.get("analysisCount")), baseFont, new Color(248, 250, 252)));
            statsTable.addCell(metricCell("高风险", valueOf(reportData.get("highRiskCount")), baseFont, new Color(254, 242, 242)));
            statsTable.addCell(metricCell("中风险", valueOf(reportData.get("mediumRiskCount")), baseFont, new Color(255, 251, 235)));
            statsTable.addCell(metricCell("低风险", valueOf(reportData.get("lowRiskCount")), baseFont, new Color(240, 253, 244)));
            document.add(statsTable);

            if (latestResult != null) {
                document.add(section("最近一次识别重点", sectionFont));
                document.add(contentBlock(valueOf(latestResult.get("summary")), bodyFont, Color.WHITE, new Color(226, 232, 240), 12));

                @SuppressWarnings("unchecked")
                List<String> evidences = latestResult.get("fusionEvidence") instanceof List<?> list
                    ? list.stream().map(String::valueOf).toList()
                    : List.of();
                if (!evidences.isEmpty()) {
                    document.add(bulletPanel(evidences, bodyFont));
                }
            }

            document.add(section("个性化建议", sectionFont));
            document.add(numberedPanel(splitAdvice(valueOf(reportData.get("personalAdvice"))), bodyFont));

            document.add(section("后续学习方向", sectionFont));
            document.add(contentBlock(buildLearningSuggestion(reportData, latestResult), bodyFont, new Color(240, 249, 255), new Color(186, 230, 253), 18));

            document.add(spaced(
                "温馨提示：如遇到要求转账、索要验证码、下载陌生软件或制造强烈紧迫感的情境，请立即停止操作并通过官方渠道核实。",
                subtitleFont,
                0
            ));

            document.close();
            return outputStream.toByteArray();
        } catch (DocumentException | java.io.IOException ex) {
            throw new IllegalStateException("PDF 生成失败", ex);
        }
    }

    private Paragraph title(String text, Font font) {
        Paragraph paragraph = new Paragraph(text, font);
        paragraph.setSpacingAfter(4);
        return paragraph;
    }

    private Paragraph section(String text, Font font) {
        Paragraph paragraph = new Paragraph(text, font);
        paragraph.setSpacingBefore(4);
        paragraph.setSpacingAfter(10);
        return paragraph;
    }

    private Paragraph spaced(String text, Font font, float after) {
        Paragraph paragraph = new Paragraph(text, font);
        paragraph.setLeading(18);
        paragraph.setSpacingAfter(after);
        return paragraph;
    }

    private PdfPCell scoreCard(Map<String, Object> reportData, Font scoreFont, Font labelFont, Font bodyFont) {
        PdfPCell cell = createCardCell(new Color(248, 250, 252));

        Paragraph label = new Paragraph("文本规则平均风险分", labelFont);
        label.setSpacingAfter(10);
        cell.addElement(label);

        Paragraph score = new Paragraph(valueOf(reportData.get("riskScore")) + " / 100", scoreFont);
        score.setLeading(30);
        score.setSpacingAfter(12);
        cell.addElement(score);

        Paragraph explanation = new Paragraph("按已评估文本的规则分计算。", bodyFont);
        explanation.setLeading(20);
        explanation.setSpacingAfter(12);
        cell.addElement(explanation);

        Paragraph type = new Paragraph("最常见风险类型： " + valueOf(reportData.get("topFraudType")), bodyFont);
        type.setLeading(20);
        cell.addElement(type);
        return cell;
    }

    private PdfPCell statusCard(Map<String, Object> reportData,
                                Map<String, Object> latestResult,
                                Font badgeFont,
                                Font labelFont,
                                Font bodyFont,
                                Font bodyBoldFont) {
        PdfPCell cell = createCardCell(Color.WHITE);

        Paragraph label = new Paragraph("风险画像摘要", labelFont);
        label.setSpacingAfter(10);
        cell.addElement(label);

        String riskLevel = valueOf(latestResult == null ? null : latestResult.get("riskLevel"));
        PdfPTable inner = new PdfPTable(new float[]{1});
        inner.setWidthPercentage(100);
        inner.setSpacingBefore(2);
        inner.setSpacingAfter(12);
        inner.addCell(levelBadgeCell(riskLevel, badgeFont));
        cell.addElement(inner);

        Paragraph typeParagraph = new Paragraph();
        typeParagraph.setLeading(20);
        typeParagraph.setSpacingAfter(8);
        typeParagraph.add(new Chunk("最近一次风险类型：", bodyFont));
        typeParagraph.add(new Chunk(valueOf(latestResult == null ? reportData.get("topFraudType") : latestResult.get("fraudType")), bodyBoldFont));
        cell.addElement(typeParagraph);

        Paragraph countParagraph = new Paragraph();
        countParagraph.setLeading(20);
        countParagraph.add(new Chunk("历史识别总数：", bodyFont));
        countParagraph.add(new Chunk(valueOf(reportData.get("analysisCount")), bodyBoldFont));
        cell.addElement(countParagraph);
        return cell;
    }

    private PdfPCell createCardCell(Color backgroundColor) {
        PdfPCell cell = new PdfPCell();
        cell.setPadding(22);
        cell.setMinimumHeight(148);
        cell.setBorderColor(new Color(209, 213, 219));
        cell.setBackgroundColor(backgroundColor);
        return cell;
    }

    private PdfPCell metricCell(String label, String value, BaseFont baseFont, Color bgColor) {
        Font metricLabelFont = new Font(baseFont, 10, Font.NORMAL, new Color(100, 116, 139));
        Font valueFont = new Font(baseFont, 18, Font.BOLD, new Color(17, 24, 39));
        PdfPCell cell = new PdfPCell();
        cell.setPadding(14);
        cell.setMinimumHeight(76);
        cell.setBorderColor(new Color(226, 232, 240));
        cell.setBackgroundColor(bgColor);

        Paragraph labelParagraph = new Paragraph(label, metricLabelFont);
        labelParagraph.setSpacingAfter(10);
        cell.addElement(labelParagraph);
        cell.addElement(new Paragraph(value, valueFont));
        return cell;
    }

    private PdfPCell levelBadgeCell(String riskLevel, Font badgeFont) {
        String text = switch (riskLevel) {
            case "HIGH" -> "高风险";
            case "MEDIUM" -> "中风险";
            case "LOW" -> "低风险";
            default -> "待评估";
        };
        Color color = switch (riskLevel) {
            case "HIGH" -> new Color(220, 38, 38);
            case "MEDIUM" -> new Color(245, 158, 11);
            case "LOW" -> new Color(22, 163, 74);
            default -> new Color(107, 114, 128);
        };
        PdfPCell cell = new PdfPCell(new Phrase(text, badgeFont));
        cell.setHorizontalAlignment(PdfPCell.ALIGN_CENTER);
        cell.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        cell.setPadding(11);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setBackgroundColor(color);
        return cell;
    }

    private PdfPTable contentBlock(String text, Font bodyFont, Color bg, Color border, float spacingAfter) {
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(100);
        table.setSpacingAfter(spacingAfter);
        PdfPCell cell = new PdfPCell();
        cell.setPadding(16);
        cell.setBackgroundColor(bg);
        cell.setBorderColor(border);
        Paragraph paragraph = new Paragraph(text, bodyFont);
        paragraph.setLeading(20);
        cell.addElement(paragraph);
        table.addCell(cell);
        return table;
    }

    private PdfPTable bulletPanel(List<String> items, Font bodyFont) {
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(100);
        table.setSpacingAfter(16);
        PdfPCell cell = new PdfPCell();
        cell.setPadding(16);
        cell.setBackgroundColor(Color.WHITE);
        cell.setBorderColor(new Color(226, 232, 240));
        for (String item : items) {
            Paragraph bullet = new Paragraph();
            bullet.setLeading(20);
            bullet.setSpacingAfter(4);
            bullet.add(new Chunk("• ", bodyFont));
            bullet.add(new Chunk(item, bodyFont));
            cell.addElement(bullet);
        }
        table.addCell(cell);
        return table;
    }

    private PdfPTable numberedPanel(List<String> items, Font bodyFont) {
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(100);
        table.setSpacingAfter(16);
        PdfPCell cell = new PdfPCell();
        cell.setPadding(16);
        cell.setBackgroundColor(new Color(249, 250, 251));
        cell.setBorderColor(new Color(226, 232, 240));
        int index = 1;
        for (String item : items) {
            Paragraph paragraph = new Paragraph();
            paragraph.setLeading(20);
            paragraph.setSpacingAfter(6);
            paragraph.add(new Chunk(index + ". ", bodyFont));
            paragraph.add(new Chunk(item, bodyFont));
            cell.addElement(paragraph);
            index++;
        }
        table.addCell(cell);
        return table;
    }

    private List<String> splitAdvice(String adviceText) {
        if (adviceText == null || adviceText.isBlank()) {
            return List.of("暂无建议数据");
        }
        return List.of(adviceText.split("\\n"))
            .stream()
            .map(String::trim)
            .filter(item -> !item.isBlank())
            .map(this::cleanAdviceLine)
            .toList();
    }

    private String buildLearningSuggestion(Map<String, Object> reportData, Map<String, Object> latestResult) {
        String topFraudType = valueOf(reportData.get("topFraudType"));
        String latestFraudType = valueOf(latestResult == null ? topFraudType : latestResult.get("fraudType"));
        return "结合全部历史识别记录，建议优先学习与“" + topFraudType
            + "”相关的反诈课程；同时结合最近一次出现的“" + latestFraudType
            + "”场景，重点练习身份核验、官方回拨确认、转账前复核和高压诱导识别。";
    }

    private String cleanAdviceLine(String line) {
        return line.replaceFirst("^\\d+\\.", "").trim();
    }

    private String valueOf(Object value) {
        return value == null ? "--" : String.valueOf(value);
    }
}
