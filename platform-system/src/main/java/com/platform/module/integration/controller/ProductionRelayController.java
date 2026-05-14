package com.platform.module.integration.controller;

import com.alibaba.fastjson2.JSONObject;
import com.platform.common.result.Result;
import com.platform.module.integration.service.ProductionRelayService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 生产数据库转发接口
 * 通过 192.168.50.16 转发服务访问 192.168.50.13 SQL Server 生产数据库
 */
@Slf4j
@RestController
@RequestMapping("/integration/production")
@RequiredArgsConstructor
@Tag(name = "生产数据库集成", description = "通过转发服务访问生产SQL Server数据库")
public class ProductionRelayController {

    private final ProductionRelayService productionRelayService;

    @GetMapping("/ping")
    @Operation(summary = "连通性测试", description = "测试转发服务及SQL Server连接是否正常")
    public Result<JSONObject> ping() {
        JSONObject relay = productionRelayService.ping();
        return wrapRelayResult(relay);
    }

    @GetMapping("/tables")
    @Operation(summary = "获取所有表名", description = "列出生产数据库所有业务表")
    public Result<JSONObject> getTables(
            @Parameter(description = "数据库名，hy_dt或hy_zd") @RequestParam(required = false) String db) {
        JSONObject relay = productionRelayService.getTables(db);
        return wrapRelayResult(relay);
    }

    @GetMapping("/columns/{tableName}")
    @Operation(summary = "获取表字段结构")
    public Result<JSONObject> getColumns(
            @Parameter(description = "表名") @PathVariable String tableName) {
        JSONObject relay = productionRelayService.getColumns(tableName);
        return wrapRelayResult(relay);
    }

    @PostMapping("/query")
    @Operation(summary = "自定义SQL查询", description = "执行SELECT查询，支持分页；body支持db字段切换数据库(hy_dt/hy_zd)")
    public Result<JSONObject> query(@RequestBody Map<String, Object> body) {
        String sql = (String) body.getOrDefault("sql", "");
        @SuppressWarnings("unchecked")
        List<Object> params = (List<Object>) body.getOrDefault("params", List.of());
        int page = Integer.parseInt(body.getOrDefault("page", 1).toString());
        int pageSize = Integer.parseInt(body.getOrDefault("pageSize", 100).toString());
        String db = (String) body.getOrDefault("db", null);
        JSONObject relay = productionRelayService.query(sql, params, page, pageSize, db);
        return wrapRelayResult(relay);
    }

    @PostMapping("/incremental")
    @Operation(summary = "增量数据拉取",
            description = "按时间戳拉取增量数据，body参数: table/timeField/lastSyncTime/fields/pageSize")
    public Result<JSONObject> incremental(@RequestBody Map<String, Object> body) {
        String table = (String) body.getOrDefault("table", "");
        String timeField = (String) body.getOrDefault("timeField", "");
        String lastSyncTime = (String) body.getOrDefault("lastSyncTime", "1970-01-01 00:00:00");
        @SuppressWarnings("unchecked")
        List<String> fields = (List<String>) body.getOrDefault("fields", List.of());
        int pageSize = Integer.parseInt(body.getOrDefault("pageSize", 500).toString());
        JSONObject relay = productionRelayService.incremental(table, timeField, lastSyncTime, fields, pageSize);
        return wrapRelayResult(relay);
    }

    /**
     * 将 Python 转发服务返回的原始 JSON 包装成统一 Result 格式
     * 转发服务格式: {"code":200, "data":{...}, "msg":"..."}
     * 统一格式:     {"code":200, "message":"ok", "data":{...}}
     */
    private Result<JSONObject> wrapRelayResult(JSONObject relay) {
        if (relay == null) {
            return Result.fail("转发服务无响应");
        }
        int code = relay.getIntValue("code");
        if (code == 200) {
            // data 字段可能是 Object/Array，统一放回 JSONObject 里透传
            Object data = relay.get("data");
            JSONObject wrapped = new JSONObject();
            if (data != null) {
                wrapped.put("data", data);
            }
            // 把顶层其他字段也透传（total/latestTime 等）
            for (String key : relay.keySet()) {
                if (!"code".equals(key) && !"msg".equals(key) && !"data".equals(key)) {
                    wrapped.put(key, relay.get(key));
                }
            }
            String msg = relay.getString("msg");
            return Result.success(msg != null ? msg : "ok", wrapped);
        } else {
            String msg = relay.getString("msg");
            return Result.fail(msg != null ? msg : "转发服务返回错误");
        }
    }
}
