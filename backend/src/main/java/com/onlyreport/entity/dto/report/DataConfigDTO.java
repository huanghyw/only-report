package com.onlyreport.entity.dto.report;

import lombok.Data;

/**
 * 数据源配置DTO
 */
@Data
public class DataConfigDTO {

    /**
     * 数据源ID
     */
    private Long datasourceId;

    /**
     * SQL查询语句
     */
    private String sql;

    /**
     * 字段映射
     */
    private FieldMapping fieldMapping;
}

@Data
class FieldMapping {
    /**
     * X轴字段
     */
    private String xField;

    /**
     * Y轴字段
     */
    private String yField;

    /**
     * 分组字段
     */
    private String groupField;
}
