package com.onlyreport.entity.dto.report;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 报表列表VO
 */
@Data
@Builder
public class ReportVO {

    private Long id;
    private String name;
    private String description;
    private String thumbnail;
    private Integer status;
    private Integer viewCount;
    private Integer chartCount;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}
