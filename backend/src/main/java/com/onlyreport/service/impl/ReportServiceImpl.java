package com.onlyreport.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.onlyreport.common.BusinessException;
import com.onlyreport.common.ResultCode;
import com.onlyreport.entity.ReportChart;
import com.onlyreport.entity.ReportTemplate;
import com.onlyreport.entity.dto.report.*;
import com.onlyreport.mapper.ReportChartMapper;
import com.onlyreport.mapper.ReportTemplateMapper;
import com.onlyreport.service.ReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 报表服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReportServiceImpl extends ServiceImpl<ReportTemplateMapper, ReportTemplate> implements ReportService {

    private final ReportTemplateMapper reportTemplateMapper;
    private final ReportChartMapper reportChartMapper;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(ReportDTO dto, Long userId) {
        // 检查名称是否重复
        Long count = baseMapper.selectCount(
                new LambdaQueryWrapper<ReportTemplate>()
                        .eq(ReportTemplate::getName, dto.getName())
                        .eq(ReportTemplate::getDeleted, 0)
        );
        if (count > 0) {
            throw new BusinessException(50003, "报表名称已存在");
        }

        // 保存报表
        ReportTemplate report = new ReportTemplate();
        report.setName(dto.getName());
        report.setDescription(dto.getDescription());
        report.setThumbnail(dto.getThumbnail());
        report.setStatus(dto.getStatus() != null ? dto.getStatus() : 0);
        report.setCreatedBy(userId);
        report.setViewCount(0);

        baseMapper.insert(report);

        // 保存图表
        if (dto.getCharts() != null && !dto.getCharts().isEmpty()) {
            saveCharts(report.getId(), dto.getCharts());
        }

        log.info("创建报表成功: {}", dto.getName());
        return report.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, ReportDTO dto) {
        ReportTemplate existing = baseMapper.selectById(id);
        if (existing == null || existing.getDeleted() == 1) {
            throw new BusinessException(ResultCode.REPORT_NOT_FOUND);
        }

        // 更新报表
        existing.setName(dto.getName());
        existing.setDescription(dto.getDescription());
        existing.setThumbnail(dto.getThumbnail());
        if (dto.getStatus() != null) {
            existing.setStatus(dto.getStatus());
        }
        baseMapper.updateById(existing);

        // 更新图表：先删除再保存
        if (dto.getCharts() != null) {
            reportChartMapper.delete(
                    new LambdaQueryWrapper<ReportChart>()
                            .eq(ReportChart::getReportId, id)
            );
            saveCharts(id, dto.getCharts());
        }

        log.info("更新报表成功: {}", dto.getName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        ReportTemplate report = baseMapper.selectById(id);
        if (report == null || report.getDeleted() == 1) {
            throw new BusinessException(ResultCode.REPORT_NOT_FOUND);
        }

        // 删除图表
        reportChartMapper.delete(
                new LambdaQueryWrapper<ReportChart>()
                        .eq(ReportChart::getReportId, id)
        );

        // 软删除报表
        report.setDeleted(1);
        baseMapper.updateById(report);

        log.info("删除报表成功: {}", report.getName());
    }

    @Override
    public ReportDetailVO getDetail(Long id) {
        ReportTemplate report = baseMapper.selectById(id);
        if (report == null || report.getDeleted() == 1) {
            throw new BusinessException(ResultCode.REPORT_NOT_FOUND);
        }

        // 获取图表列表
        List<ReportChart> charts = reportChartMapper.selectList(
                new LambdaQueryWrapper<ReportChart>()
                        .eq(ReportChart::getReportId, id)
                        .eq(ReportChart::getDeleted, 0)
                        .orderByAsc(ReportChart::getOrderNum)
        );

        List<ChartVO> chartVOList = new ArrayList<>();
        for (ReportChart chart : charts) {
            chartVOList.add(ChartVO.builder()
                    .id(chart.getId())
                    .reportId(chart.getReportId())
                    .title(chart.getTitle())
                    .chartType(chart.getChartType())
                    .config(chart.getConfig())
                    .dataConfig(chart.getDataConfig())
                    .positionX(chart.getPositionX())
                    .positionY(chart.getPositionY())
                    .width(chart.getWidth())
                    .height(chart.getHeight())
                    .build());
        }

        return ReportDetailVO.builder()
                .id(report.getId())
                .name(report.getName())
                .description(report.getDescription())
                .thumbnail(report.getThumbnail())
                .status(report.getStatus())
                .viewCount(report.getViewCount())
                .createdTime(report.getCreatedTime())
                .updatedTime(report.getUpdatedTime())
                .charts(chartVOList)
                .build();
    }

    @Override
    public List<ReportVO> listReports() {
        List<ReportTemplate> reports = baseMapper.selectList(
                new LambdaQueryWrapper<ReportTemplate>()
                        .eq(ReportTemplate::getDeleted, 0)
                        .orderByDesc(ReportTemplate::getCreatedTime)
        );

        List<ReportVO> result = new ArrayList<>();
        for (ReportTemplate report : reports) {
            // 统计图表数量
            Long chartCount = reportChartMapper.selectCount(
                    new LambdaQueryWrapper<ReportChart>()
                            .eq(ReportChart::getReportId, report.getId())
                            .eq(ReportChart::getDeleted, 0)
            );

            result.add(ReportVO.builder()
                    .id(report.getId())
                    .name(report.getName())
                    .description(report.getDescription())
                    .thumbnail(report.getThumbnail())
                    .status(report.getStatus())
                    .viewCount(report.getViewCount())
                    .chartCount(chartCount.intValue())
                    .createdTime(report.getCreatedTime())
                    .updatedTime(report.getUpdatedTime())
                    .build());
        }

        return result;
    }

    @Override
    public ReportVO getSimple(Long id) {
        ReportTemplate report = baseMapper.selectById(id);
        if (report == null || report.getDeleted() == 1) {
            throw new BusinessException(ResultCode.REPORT_NOT_FOUND);
        }

        return ReportVO.builder()
                .id(report.getId())
                .name(report.getName())
                .description(report.getDescription())
                .thumbnail(report.getThumbnail())
                .status(report.getStatus())
                .viewCount(report.getViewCount())
                .createdTime(report.getCreatedTime())
                .updatedTime(report.getUpdatedTime())
                .build();
    }

    @Override
    public void incrementViewCount(Long id) {
        ReportTemplate report = baseMapper.selectById(id);
        if (report != null && report.getDeleted() == 0) {
            report.setViewCount(report.getViewCount() + 1);
            baseMapper.updateById(report);
        }
    }

    /**
     * 保存图表
     */
    private void saveCharts(Long reportId, List<ChartDTO> charts) {
        int orderNum = 0;
        for (ChartDTO chartDTO : charts) {
            ReportChart chart = new ReportChart();
            chart.setReportId(reportId);
            chart.setTitle(chartDTO.getTitle());
            chart.setChartType(chartDTO.getChartType());
            chart.setConfig(chartDTO.getConfig());

            // 序列化数据配置
            if (chartDTO.getDataConfig() != null) {
                try {
                    chart.setDataConfig(objectMapper.writeValueAsString(chartDTO.getDataConfig()));
                } catch (JsonProcessingException e) {
                    log.error("序列化数据配置失败", e);
                }
            }

            chart.setPositionX(chartDTO.getPositionX());
            chart.setPositionY(chartDTO.getPositionY());
            chart.setWidth(chartDTO.getWidth());
            chart.setHeight(chartDTO.getHeight());
            chart.setOrderNum(orderNum++);

            reportChartMapper.insert(chart);
        }
    }
}
