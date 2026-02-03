package com.onlyreport.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.onlyreport.entity.dto.report.ReportDTO;
import com.onlyreport.entity.dto.report.ReportDetailVO;
import com.onlyreport.entity.dto.report.ReportVO;

import java.util.List;

/**
 * 报表服务接口
 */
public interface ReportService extends IService<com.onlyreport.entity.ReportTemplate> {

    /**
     * 创建报表
     */
    Long create(ReportDTO dto, Long userId);

    /**
     * 更新报表
     */
    void update(Long id, ReportDTO dto);

    /**
     * 删除报表
     */
    void delete(Long id);

    /**
     * 获取报表详情
     */
    ReportDetailVO getDetail(Long id);

    /**
     * 获取报表列表
     */
    List<ReportVO> listReports();

    /**
     * 获取报表简要信息
     */
    ReportVO getSimple(Long id);

    /**
     * 增加浏览次数
     */
    void incrementViewCount(Long id);
}
