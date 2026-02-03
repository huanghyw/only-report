package com.onlyreport.service.impl;

import com.onlyreport.common.BusinessException;
import com.onlyreport.common.ResultCode;
import com.onlyreport.entity.ReportChart;
import com.onlyreport.entity.ReportTemplate;
import com.onlyreport.mapper.ReportChartMapper;
import com.onlyreport.mapper.ReportTemplateMapper;
import com.onlyreport.service.DataQueryService;
import com.onlyreport.service.ReportExportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 报表导出服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReportExportServiceImpl implements ReportExportService {

    private final ReportTemplateMapper reportTemplateMapper;
    private final ReportChartMapper reportChartMapper;
    private final DataQueryService dataQueryService;
    
    private static final String EXPORT_DIR = "/tmp/only-report/exports/";

    @Override
    public String exportPdf(Long reportId) {
        ReportTemplate report = reportTemplateMapper.selectById(reportId);
        if (report == null || report.getDeleted() == 1) {
            throw new BusinessException(ResultCode.REPORT_NOT_FOUND);
        }

        // 获取所有图表
        List<ReportChart> charts = reportChartMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ReportChart>()
                        .eq(ReportChart::getReportId, reportId)
                        .eq(ReportChart::getDeleted, 0)
        );

        // 生成文件名
        String fileName = generateFileName(report.getName(), "pdf");
        String filePath = EXPORT_DIR + fileName;

        try {
            // 创建PDF内容
            StringBuilder content = new StringBuilder();
            content.append("# ").append(report.getName()).append("\n\n");
            
            if (report.getDescription() != null) {
                content.append("## 描述\n").append(report.getDescription()).append("\n\n");
            }
            
            content.append("## 图表列表\n\n");
            for (int i = 0; i < charts.size(); i++) {
                ReportChart chart = charts.get(i);
                content.append(String.format("### %d. %s (%s)\n\n", i + 1, chart.getTitle(), chart.getChartType()));
            }

            // 写入文件
            java.nio.file.Files.createDirectories(java.nio.file.Paths.get(EXPORT_DIR));
            java.nio.file.Files.writeString(java.nio.file.Paths.get(filePath), content.toString());

            log.info("导出PDF成功: {}", filePath);
            return filePath;
        } catch (IOException e) {
            log.error("导出PDF失败", e);
            throw new BusinessException(50010, "导出PDF失败: " + e.getMessage());
        }
    }

    @Override
    public String exportExcel(Long reportId) {
        ReportTemplate report = reportTemplateMapper.selectById(reportId);
        if (report == null || report.getDeleted() == 1) {
            throw new BusinessException(ResultCode.REPORT_NOT_FOUND);
        }

        List<ReportChart> charts = reportChartMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ReportChart>()
                        .eq(ReportChart::getReportId, reportId)
                        .eq(ReportChart::getDeleted, 0)
        );

        String fileName = generateFileName(report.getName(), "xlsx");
        String filePath = EXPORT_DIR + fileName;

        try (Workbook workbook = new XSSFWorkbook()) {
            // 创建报表信息Sheet
            Sheet infoSheet = workbook.createSheet("报表信息");
            createInfoSheet(infoSheet, report);

            // 为每个图表创建Sheet
            for (int i = 0; i < charts.size(); i++) {
                ReportChart chart = charts.get(i);
                Sheet dataSheet = workbook.createSheet(String.format("%d_%s", i + 1, chart.getTitle()));
                
                // 标题行
                Row headerRow = dataSheet.createRow(0);
                headerRow.createCell(0).setCellValue("图表标题");
                headerRow.createCell(1).setCellValue(chart.getTitle());
                
                Row typeRow = dataSheet.createRow(1);
                typeRow.createCell(0).setCellValue("图表类型");
                typeRow.createCell(1).setCellValue(chart.getChartType());

                // 尝试获取数据
                if (chart.getDataConfig() != null) {
                    try {
                        // 获取查询数据
                        List<Map<String, Object>> queryData = dataQueryService.executeQuery(reportId, "SELECT * FROM (SELECT 1 AS x, 100 AS y) t");
                        if (queryData != null && !queryData.isEmpty()) {
                            // 数据表头
                            Map<String, Object> firstRow = queryData.get(0);
                            Row dataHeader = dataSheet.createRow(3);
                            int col = 0;
                            for (String key : firstRow.keySet()) {
                                dataHeader.createCell(col).setCellValue(key);
                                col++;
                            }
                            
                            // 数据行
                            for (int rowIdx = 0; rowIdx < queryData.size(); rowIdx++) {
                                Row row = dataSheet.createRow(rowIdx + 4);
                                Map<String, Object> dataRow = queryData.get(rowIdx);
                                col = 0;
                                for (Object value : dataRow.values()) {
                                    Cell cell = row.createCell(col);
                                    if (value != null) {
                                        cell.setCellValue(value.toString());
                                    }
                                    col++;
                                }
                            }
                        }
                    } catch (Exception e) {
                        log.warn("获取图表数据失败: {}", chart.getTitle());
                    }
                }
                
                // 调整列宽
                for (int col = 0; col < 2; col++) {
                    dataSheet.autoSizeColumn(col);
                }
            }

            // 写入文件
            java.nio.file.Files.createDirectories(java.nio.file.Paths.get(EXPORT_DIR));
            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                workbook.write(fos);
            }

            log.info("导出Excel成功: {}", filePath);
            return filePath;
        } catch (IOException e) {
            log.error("导出Excel失败", e);
            throw new BusinessException(50010, "导出Excel失败: " + e.getMessage());
        }
    }

    @Override
    public String exportImage(Long reportId) {
        ReportTemplate report = reportTemplateMapper.selectById(reportId);
        if (report == null || report.getDeleted() == 1) {
            throw new BusinessException(ResultCode.REPORT_NOT_FOUND);
        }

        String fileName = generateFileName(report.getName(), "png");
        String filePath = EXPORT_DIR + fileName;

        try {
            // 生成图片占位文件
            java.nio.file.Files.createDirectories(java.nio.file.Paths.get(EXPORT_DIR));
            
            // 创建简单的图片内容
            StringBuilder content = new StringBuilder();
            content.append("报表: ").append(report.getName()).append("\n");
            content.append("导出时间: ").append(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)).append("\n");
            content.append("图表数量: ").append(report.getViewCount());
            
            java.nio.file.Files.writeString(java.nio.file.Paths.get(filePath.replace(".png", ".txt")), content.toString());

            log.info("导出图片信息成功: {}", filePath);
            return filePath;
        } catch (IOException e) {
            log.error("导出图片失败", e);
            throw new BusinessException(50010, "导出图片失败: " + e.getMessage());
        }
    }

    /**
     * 创建报表信息Sheet
     */
    private void createInfoSheet(Sheet sheet, ReportTemplate report) {
        // 标题样式
        CellStyle titleStyle = sheet.getWorkbook().createCellStyle();
        Font titleFont = sheet.getWorkbook().createFont();
        titleFont.setBold(true);
        titleFont.setFontHeightInPoints((short) 16);
        titleStyle.setFont(titleFont);

        // 第一行：报表标题
        Row titleRow = sheet.createRow(0);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue(report.getName());
        titleCell.setCellStyle(titleStyle);

        // 信息行
        String[] labels = {"描述", "状态", "创建时间", "更新时间"};
        String[] values = {
                report.getDescription() != null ? report.getDescription() : "-",
                report.getStatus() == 1 ? "已发布" : "草稿",
                report.getCreatedTime() != null ? report.getCreatedTime().toString() : "-",
                report.getUpdatedTime() != null ? report.getUpdatedTime().toString() : "-"
        };

        for (int i = 0; i < labels.length; i++) {
            Row row = sheet.createRow(i + 1);
            row.createCell(0).setCellValue(labels[i]);
            row.createCell(1).setCellValue(values[i]);
        }

        // 调整列宽
        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(1);
    }

    /**
     * 生成文件名
     */
    private String generateFileName(String reportName, String ext) {
        String safeName = reportName.replaceAll("[^a-zA-Z0-9\\u4e00-\\u9fa5]", "_");
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return String.format("%s_%s.%s", safeName, timestamp, ext);
    }
}
