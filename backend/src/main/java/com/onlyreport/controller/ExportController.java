package com.onlyreport.controller;

import com.onlyreport.common.Result;
import com.onlyreport.service.ReportExportService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.util.Map;

/**
 * 报表导出控制器
 */
@RestController
@RequestMapping("/api/export")
@RequiredArgsConstructor
public class ExportController {

    private final ReportExportService reportExportService;

    /**
     * 导出PDF
     */
    @PostMapping("/pdf/{reportId}")
    public ResponseEntity<Resource> exportPdf(@PathVariable Long reportId) {
        String filePath = reportExportService.exportPdf(reportId);
        return downloadFile(filePath, "application/pdf");
    }

    /**
     * 导出Excel
     */
    @PostMapping("/excel/{reportId}")
    public ResponseEntity<Resource> exportExcel(@PathVariable Long reportId) {
        String filePath = reportExportService.exportExcel(reportId);
        return downloadFile(filePath, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    }

    /**
     * 导出图片
     */
    @PostMapping("/image/{reportId}")
    public ResponseEntity<Resource> exportImage(@PathVariable Long reportId) {
        String filePath = reportExportService.exportImage(reportId);
        return downloadFile(filePath, "image/png");
    }

    /**
     * 下载文件
     */
    private ResponseEntity<Resource> downloadFile(String filePath, String contentType) {
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                throw new RuntimeException("文件不存在: " + filePath);
            }

            Resource resource = new FileSystemResource(file);
            String fileName = file.getName();

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                    .body(resource);
        } catch (Exception e) {
            throw new RuntimeException("文件下载失败: " + e.getMessage());
        }
    }
}
