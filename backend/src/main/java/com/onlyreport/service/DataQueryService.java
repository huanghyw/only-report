package com.onlyreport.service;

import java.util.List;
import java.util.Map;

/**
 * 数据查询服务接口
 */
public interface DataQueryService {

    /**
     * 执行SQL查询
     * @param datasourceId 数据源ID
     * @param sql SQL语句
     * @return 查询结果
     */
    List<Map<String, Object>> executeQuery(Long datasourceId, String sql);

    /**
     * 执行SQL查询（指定数据源配置）
     * @param host 主机
     * @param port 端口
     * @param databaseName 数据库名
     * @param username 用户名
     * @param password 密码
     * @param sql SQL语句
     * @return 查询结果
     */
    List<Map<String, Object>> executeQuery(String host, int port, String databaseName, 
                                           String username, String password, String sql);

    /**
     * 获取表列表
     */
    List<String> getTables(Long datasourceId);

    /**
     * 获取表字段列表
     */
    List<Map<String, Object>> getTableColumns(Long datasourceId, String tableName);
}
