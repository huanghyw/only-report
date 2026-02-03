package com.onlyreport.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.onlyreport.common.BusinessException;
import com.onlyreport.common.ResultCode;
import com.onlyreport.entity.Datasource;
import com.onlyreport.entity.dto.datasource.DatasourceDTO;
import com.onlyreport.entity.dto.datasource.DatasourceVO;
import com.onlyreport.mapper.DatasourceMapper;
import com.onlyreport.service.DatasourceService;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 数据源服务实现
 */
@Slf4j
@Service
public class DatasourceServiceImpl extends ServiceImpl<DatasourceMapper, Datasource> implements DatasourceService {

    /**
     * 连接池缓存
     */
    private static final Map<Long, HikariDataSource> DATA_SOURCE_POOL = new ConcurrentHashMap<>();

    @Override
    public Long create(DatasourceDTO dto, Long userId) {
        // 检查名称是否重复
        Long count = baseMapper.selectCount(
                new LambdaQueryWrapper<Datasource>()
                        .eq(Datasource::getName, dto.getName())
                        .eq(Datasource::getDeleted, 0)
        );
        if (count > 0) {
            throw new BusinessException(50003, "数据源名称已存在");
        }

        Datasource datasource = new Datasource();
        dtoToEntity(dto, datasource);
        datasource.setCreatedBy(userId);
        datasource.setStatus(1);

        baseMapper.insert(datasource);
        log.info("创建数据源成功: {}", dto.getName());
        return datasource.getId();
    }

    @Override
    public void update(Long id, DatasourceDTO dto) {
        Datasource existing = baseMapper.selectById(id);
        if (existing == null || existing.getDeleted() == 1) {
            throw new BusinessException(ResultCode.DATASOURCE_NOT_FOUND);
        }

        // 关闭旧连接池
        closeDataSource(id);

        dtoToEntity(dto, existing);
        baseMapper.updateById(existing);
        log.info("更新数据源成功: {}", dto.getName());
    }

    @Override
    public void delete(Long id) {
        Datasource datasource = baseMapper.selectById(id);
        if (datasource == null || datasource.getDeleted() == 1) {
            throw new BusinessException(ResultCode.DATASOURCE_NOT_FOUND);
        }

        // 关闭连接池
        closeDataSource(id);

        datasource.setDeleted(1);
        baseMapper.updateById(datasource);
        log.info("删除数据源成功: {}", datasource.getName());
    }

    @Override
    public DatasourceVO getDetail(Long id) {
        Datasource datasource = baseMapper.selectById(id);
        if (datasource == null || datasource.getDeleted() == 1) {
            throw new BusinessException(ResultCode.DATASOURCE_NOT_FOUND);
        }

        return DatasourceVO.builder()
                .id(datasource.getId())
                .name(datasource.getName())
                .type(datasource.getType())
                .host(datasource.getHost())
                .port(datasource.getPort())
                .databaseName(datasource.getDatabaseName())
                .status(datasource.getStatus())
                .remark(datasource.getRemark())
                .createdTime(datasource.getCreatedTime())
                .build();
    }

    @Override
    public Map<String, Object> testConnection(DatasourceDTO dto) {
        Map<String, Object> result = new HashMap<>();
        long startTime = System.currentTimeMillis();

        try {
            boolean success = false;
            String message = "连接成功";

            switch (dto.getType()) {
                case "mysql":
                    success = testMySQLConnection(dto);
                    break;
                case "postgresql":
                    success = testPostgreSQLConnection(dto);
                    break;
                case "api":
                    success = true; // API暂不测试
                    message = "API配置已保存";
                    break;
                default:
                    throw new BusinessException(50010, "不支持的数据源类型");
            }

            result.put("success", success);
            result.put("message", message);
            result.put("time", System.currentTimeMillis() - startTime);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "连接失败: " + e.getMessage());
            result.put("time", System.currentTimeMillis() - startTime);
        }

        return result;
    }

    /**
     * 测试MySQL连接
     */
    private boolean testMySQLConnection(DatasourceDTO dto) {
        String url = String.format("jdbc:mysql://%s:%d/%s?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai",
                dto.getHost(), dto.getPort(), dto.getDatabaseName());

        try (Connection conn = DriverManager.getConnection(url, dto.getUsername(), dto.getPassword())) {
            return conn.isValid(5);
        } catch (Exception e) {
            log.warn("MySQL连接测试失败: {}", e.getMessage());
            throw new BusinessException(ResultCode.DATASOURCE_CONNECT_FAILED.getCode(), e.getMessage());
        }
    }

    /**
     * 测试PostgreSQL连接
     */
    private boolean testPostgreSQLConnection(DatasourceDTO dto) {
        String url = String.format("jdbc:postgresql://%s:%d/%s",
                dto.getHost(), dto.getPort(), dto.getDatabaseName());

        try (Connection conn = DriverManager.getConnection(url, dto.getUsername(), dto.getPassword())) {
            return conn.isValid(5);
        } catch (Exception e) {
            log.warn("PostgreSQL连接测试失败: {}", e.getMessage());
            throw new BusinessException(ResultCode.DATASOURCE_CONNECT_FAILED.getCode(), e.getMessage());
        }
    }

    /**
     * DTO转实体
     */
    private void dtoToEntity(DatasourceDTO dto, Datasource entity) {
        entity.setName(dto.getName());
        entity.setType(dto.getType());
        entity.setHost(dto.getHost());
        entity.setPort(dto.getPort());
        entity.setDatabaseName(dto.getDatabaseName());
        entity.setUsername(dto.getUsername());
        entity.setPassword(dto.getPassword());
        entity.setApiUrl(dto.getApiUrl());
        entity.setApiMethod(dto.getApiMethod());
        entity.setApiHeaders(dto.getApiHeaders());
        entity.setApiBody(dto.getApiBody());
        entity.setStatus(dto.getStatus());
        entity.setRemark(dto.getRemark());
    }

    /**
     * 关闭连接池
     */
    private void closeDataSource(Long id) {
        HikariDataSource ds = DATA_SOURCE_POOL.remove(id);
        if (ds != null && !ds.isClosed()) {
            ds.close();
        }
    }
}
