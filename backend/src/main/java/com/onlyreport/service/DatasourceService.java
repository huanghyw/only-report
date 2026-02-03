package com.onlyreport.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.onlyreport.entity.Datasource;
import com.onlyreport.entity.dto.datasource.DatasourceDTO;
import com.onlyreport.entity.dto.datasource.DatasourceVO;

import java.util.List;
import java.util.Map;

/**
 * 数据源服务接口
 */
public interface DatasourceService extends IService<Datasource> {

    /**
     * 创建数据源
     */
    Long create(DatasourceDTO dto, Long userId);

    /**
     * 更新数据源
     */
    void update(Long id, DatasourceDTO dto);

    /**
     * 删除数据源
     */
    void delete(Long id);

    /**
     * 获取数据源详情
     */
    DatasourceVO getDetail(Long id);

    /**
     * 测试数据源连接
     */
    Map<String, Object> testConnection(DatasourceDTO dto);
}
