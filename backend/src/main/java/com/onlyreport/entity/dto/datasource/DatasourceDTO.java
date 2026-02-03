package com.onlyreport.entity.dto.datasource;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 数据源新增/更新DTO
 */
@Data
public class DatasourceDTO {

    private Long id;

    @NotBlank(message = "数据源名称不能为空")
    private String name;

    @NotBlank(message = "数据源类型不能为空")
    private String type;

    /**
     * 数据库配置
     */
    private String host;

    private Integer port;

    private String databaseName;

    private String username;

    private String password;

    /**
     * API配置
     */
    private String apiUrl;

    private String apiMethod;

    private String apiHeaders;

    private String apiBody;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;
}
