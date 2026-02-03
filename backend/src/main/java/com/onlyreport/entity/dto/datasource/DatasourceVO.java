package com.onlyreport.entity.dto.datasource;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 数据源响应DTO
 */
@Data
@Builder
public class DatasourceVO {

    private Long id;
    private String name;
    private String type;
    private String host;
    private Integer port;
    private String databaseName;
    private Integer status;
    private String remark;
    private LocalDateTime createdTime;
}
