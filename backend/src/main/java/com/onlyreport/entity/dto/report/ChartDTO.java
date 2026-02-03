package com.onlyreport.entity.dto.report;

import lombok.Data;

/**
 * 图表DTO
 */
@Data
public class ChartDTO {

    private Long id;

    private String title;

    /**
     * 图表类型: line, bar, pie, radar, scatter
     */
    private String chartType;

    /**
     * 图表样式配置
     */
    private String config;

    /**
     * 数据源配置
     */
    private DataConfigDTO dataConfig;

    /**
     * 位置和大小
     */
    private Integer positionX;
    private Integer positionY;
    private Integer width;
    private Integer height;
}
