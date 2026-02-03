package com.onlyreport.entity.dto.report;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 报表详情VO
 */
@Data
@Builder
public class ReportDetailVO {

    private Long id;
    private String name;
    private String description;
    private String thumbnail;
    private Integer status;
    private Integer viewCount;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;

    /**
     * 图表列表
     */
    private List<ChartVO> charts;
}
