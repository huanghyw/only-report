package com.onlyreport.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 图表配置实体
 */
@Data
@TableName("report_chart")
public class ReportChart implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 报表ID
     */
    private Long reportId;

    /**
     * 图表标题
     */
    private String title;

    /**
     * 图表类型: line, bar, pie, radar, scatter
     */
    private String chartType;

    /**
     * 图表配置(JSON)
     */
    private String config;

    /**
     * 数据配置(JSON)
     */
    private String dataConfig;

    /**
     * X坐标
     */
    private Integer positionX;

    /**
     * Y坐标
     */
    private Integer positionY;

    /**
     * 宽度
     */
    private Integer width;

    /**
     * 高度
     */
    private Integer height;

    /**
     * 排序号
     */
    private Integer orderNum;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    @TableLogic
    private Integer deleted;
}
