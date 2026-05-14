package com.platform.module.integration.service;

import com.alibaba.fastjson2.JSONObject;

import java.util.List;

/**
 * 生产数据库转发服务接口
 * 通过 192.168.50.16:9090 转发服务访问 192.168.50.13 SQL Server 生产数据库
 */
public interface ProductionRelayService {

    /**
     * 连通性测试
     */
    JSONObject ping();

    /**
     * 获取所有表名
     */
    JSONObject getTables();

    /**
     * 获取所有表名（指定数据库）
     */
    JSONObject getTables(String db);

    /**
     * 获取表字段结构
     */
    JSONObject getColumns(String tableName);

    /**
     * 自定义SQL查询（仅SELECT）
     *
     * @param sql      查询SQL（仅SELECT/EXEC）
     * @param params   参数列表
     * @param page     页码（从1开始）
     * @param pageSize 每页条数（最大1000）
     */
    JSONObject query(String sql, List<Object> params, int page, int pageSize);

    /**
     * 自定义SQL查询（指定数据库）
     */
    JSONObject query(String sql, List<Object> params, int page, int pageSize, String db);

    /**
     * 增量数据拉取
     *
     * @param table        表名
     * @param timeField    时间戳字段名
     * @param lastSyncTime 上次同步时间（格式：yyyy-MM-dd HH:mm:ss）
     * @param fields       需要的字段列表（空则查所有字段）
     * @param pageSize     每次拉取条数
     */
    JSONObject incremental(String table, String timeField, String lastSyncTime,
                           List<String> fields, int pageSize);
}
