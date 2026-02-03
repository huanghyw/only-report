package com.onlyreport.service.impl;

import com.onlyreport.common.BusinessException;
import com.onlyreport.common.ResultCode;
import com.onlyreport.entity.Datasource;
import com.onlyreport.mapper.DatasourceMapper;
import com.onlyreport.service.DataQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据查询服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DataQueryServiceImpl implements DataQueryService {

    private final DatasourceMapper datasourceMapper;

    @Override
    public List<Map<String, Object>> executeQuery(Long datasourceId, String sql) {
        Datasource datasource = datasourceMapper.selectById(datasourceId);
        if (datasource == null || datasource.getDeleted() == 1) {
            throw new BusinessException(ResultCode.DATASOURCE_NOT_FOUND);
        }

        return executeQuery(
                datasource.getHost(),
                datasource.getPort(),
                datasource.getDatabaseName(),
                datasource.getUsername(),
                datasource.getPassword(),
                sql
        );
    }

    @Override
    public List<Map<String, Object>> executeQuery(String host, int port, String databaseName,
                                                   String username, String password, String sql) {
        String url = String.format("jdbc:mysql://%s:%d/%s?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai",
                host, port, databaseName);

        try (Connection conn = DriverManager.getConnection(url, username, password);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            List<Map<String, Object>> result = new ArrayList<>();
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                for (int i = 1; i <= columnCount; i++) {
                    String columnName = metaData.getColumnLabel(i);
                    Object value = rs.getObject(i);
                    row.put(columnName, value);
                }
                result.add(row);
            }

            return result;
        } catch (SQLException e) {
            log.error("SQL执行失败: {}", e.getMessage());
            throw new BusinessException(50010, "SQL执行失败: " + e.getMessage());
        }
    }

    @Override
    public List<String> getTables(Long datasourceId) {
        Datasource datasource = datasourceMapper.selectById(datasourceId);
        if (datasource == null) {
            throw new BusinessException(ResultCode.DATASOURCE_NOT_FOUND);
        }

        String url = String.format("jdbc:mysql://%s:%d/%s?useUnicode=true&characterEncoding=utf-8&useSSL=false",
                datasource.getHost(), datasource.getPort(), datasource.getDatabaseName());

        List<String> tables = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(url, datasource.getUsername(), datasource.getPassword());
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SHOW TABLES")) {

            while (rs.next()) {
                tables.add(rs.getString(1));
            }
        } catch (SQLException e) {
            log.error("获取表列表失败: {}", e.getMessage());
            throw new BusinessException(50010, "获取表列表失败: " + e.getMessage());
        }

        return tables;
    }

    @Override
    public List<Map<String, Object>> getTableColumns(Long datasourceId, String tableName) {
        Datasource datasource = datasourceMapper.selectById(datasourceId);
        if (datasource == null) {
            throw new BusinessException(ResultCode.DATASOURCE_NOT_FOUND);
        }

        String url = String.format("jdbc:mysql://%s:%d/%s?useUnicode=true&characterEncoding=utf-8&useSSL=false",
                datasource.getHost(), datasource.getPort(), datasource.getDatabaseName());

        List<Map<String, Object>> columns = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(url, datasource.getUsername(), datasource.getPassword());
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("DESCRIBE `" + tableName + "`")) {

            while (rs.next()) {
                Map<String, Object> column = new HashMap<>();
                column.put("field", rs.getString("Field"));
                column.put("type", rs.getString("Type"));
                column.put("null", rs.getString("Null"));
                column.put("key", rs.getString("Key"));
                column.put("default", rs.getString("Default"));
                column.put("extra", rs.getString("Extra"));
                columns.add(column);
            }
        } catch (SQLException e) {
            log.error("获取表字段失败: {}", e.getMessage());
            throw new BusinessException(50010, "获取表字段失败: " + e.getMessage());
        }

        return columns;
    }
}
