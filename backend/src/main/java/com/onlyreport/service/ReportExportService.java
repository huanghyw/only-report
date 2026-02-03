package com.onlyreport.service;

import java.util.Map;

/**
 * 报表导出服务接口
 */
public interface ReportExportService {

    /**
     * 导出PDF
     * @param reportId 报表ID
     * @return 文件路径
     */
    String exportPdf(Long reportId);

    /**
     * 导出Excel
     * @param reportId 报表ID
     * @return 文件路径
     */
    String exportExcel(Long reportId);

    /**
     * 导出图片
     * @param reportId 报表ID
     * @return 文件路径
     */
    String exportImage(Long reportId);
}
