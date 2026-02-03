package com.onlyreport.controller;

import com.onlyreport.common.Result;
import com.onlyreport.service.DataQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 数据查询控制器
 */
@RestController
@RequestMapping("/api/query")
@RequiredArgsConstructor
public class DataQueryController {

    private final DataQueryService dataQueryService;

    /**
     * 执行SQL查询
     */
    @PostMapping("/execute")
    public Result<List<Map<String, Object>>> executeQuery(
            @RequestParam Long datasourceId,
            @RequestParam String sql) {
        return Result.success(dataQueryService.executeQuery(datasourceId, sql));
    }

    /**
     * 获取表列表
     */
    @GetMapping("/tables/{datasourceId}")
    public Result<List<String>> getTables(@PathVariable Long datasourceId) {
        return Result.success(dataQueryService.getTables(datasourceId));
    }

    /**
     * 获取表字段列表
     */
    @GetMapping("/columns/{datasourceId}/{tableName}")
    public Result<List<Map<String, Object>>> getTableColumns(
            @PathVariable Long datasourceId,
            @PathVariable String tableName) {
        return Result.success(dataQueryService.getTableColumns(datasourceId, tableName));
    }
}
