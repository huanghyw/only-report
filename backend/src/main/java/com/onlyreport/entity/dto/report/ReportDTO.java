package com.onlyreport.entity.dto.report;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.List;

/**
 * 报表新增/更新DTO
 */
@Data
public class ReportDTO {

    private Long id;

    @NotBlank(message = "报表名称不能为空")
    private String name;

    private String description;

    private String thumbnail;

    /**
     * 图表配置
     */
    private List<ChartDTO> charts;

    private Integer status;

    private String remark;
}
