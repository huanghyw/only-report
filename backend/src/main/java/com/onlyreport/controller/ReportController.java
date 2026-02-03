package com.onlyreport.controller;

import com.onlyreport.common.Result;
import com.onlyreport.entity.dto.report.ReportDTO;
import com.onlyreport.entity.dto.report.ReportDetailVO;
import com.onlyreport.entity.dto.report.ReportVO;
import com.onlyreport.security.CustomUserDetailsService;
import com.onlyreport.service.ReportService;
import com.onlyreport.util.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 报表控制器
 */
@RestController
@RequestMapping("/api/report")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;
    private final CustomUserDetailsService userDetailsService;

    /**
     * 创建报表
     */
    @PostMapping
    public Result<Long> create(@Valid @RequestBody ReportDTO dto) {
        Long userId = getCurrentUserId();
        return Result.success(reportService.create(dto, userId));
    }

    /**
     * 更新报表
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody ReportDTO dto) {
        reportService.update(id, dto);
        return Result.success("更新成功");
    }

    /**
     * 删除报表
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        reportService.delete(id);
        return Result.success("删除成功");
    }

    /**
     * 获取报表详情
     */
    @GetMapping("/{id}")
    public Result<ReportDetailVO> getDetail(@PathVariable Long id) {
        reportService.incrementViewCount(id);
        return Result.success(reportService.getDetail(id));
    }

    /**
     * 获取报表简要信息
     */
    @GetMapping("/{id}/simple")
    public Result<ReportVO> getSimple(@PathVariable Long id) {
        return Result.success(reportService.getSimple(id));
    }

    /**
     * 获取报表列表
     */
    @GetMapping("/list")
    public Result<List<ReportVO>> list() {
        return Result.success(reportService.listReports());
    }

    /**
     * 获取当前用户ID
     */
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        return 1L; // 临时返回
    }
}
