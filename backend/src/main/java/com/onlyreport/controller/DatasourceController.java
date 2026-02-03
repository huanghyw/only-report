package com.onlyreport.controller;

import com.onlyreport.common.PageQuery;
import com.onlyreport.common.PageResult;
import com.onlyreport.common.Result;
import com.onlyreport.entity.dto.datasource.DatasourceDTO;
import com.onlyreport.entity.dto.datasource.DatasourceVO;
import com.onlyreport.security.CustomUserDetailsService;
import com.onlyreport.service.DatasourceService;
import com.onlyreport.util.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 数据源控制器
 */
@RestController
@RequestMapping("/api/datasource")
@RequiredArgsConstructor
public class DatasourceController {

    private final DatasourceService datasourceService;
    private final CustomUserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;

    /**
     * 新增数据源
     */
    @PostMapping
    public Result<Long> create(@Valid @RequestBody DatasourceDTO dto) {
        Long userId = getCurrentUserId();
        return Result.success(datasourceService.create(dto, userId));
    }

    /**
     * 更新数据源
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody DatasourceDTO dto) {
        datasourceService.update(id, dto);
        return Result.success("更新成功");
    }

    /**
     * 删除数据源
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        datasourceService.delete(id);
        return Result.success("删除成功");
    }

    /**
     * 获取数据源详情
     */
    @GetMapping("/{id}")
    public Result<DatasourceVO> getDetail(@PathVariable Long id) {
        return Result.success(datasourceService.getDetail(id));
    }

    /**
     * 获取数据源列表
     */
    @GetMapping("/list")
    public Result<List<DatasourceVO>> list() {
        // 暂不实现分页，返回全部
        return Result.success(List.of());
    }

    /**
     * 测试数据源连接
     */
    @PostMapping("/test")
    public Result<Map<String, Object>> testConnection(@Valid @RequestBody DatasourceDTO dto) {
        return Result.success(datasourceService.testConnection(dto));
    }

    /**
     * 获取当前用户ID
     */
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        // 这里需要从 JWT claims 中获取 userId，暂时返回 1
        return 1L;
    }
}
