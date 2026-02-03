package com.onlyreport.entity.dto.report;

import lombok.Builder;
import lombok.Data;

/**
 * 图表VO
 */
@Data
@Builder
public class ChartVO {

    private Long id;
    private Long reportId;
    private String title;
    private String chartType;
    private String config;
    private String dataConfig;
    private Integer positionX;
    private Integer positionY;
    private Integer width;
    private Integer height;
}
