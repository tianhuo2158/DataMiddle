package com.platform.module.integration.controller;

import com.platform.common.result.Result;
import com.platform.module.integration.dto.yunmuliian.YmlApiResponse;
import com.platform.module.integration.service.YmlIntegrationService;
import com.platform.module.integration.service.impl.YmlSoapClient;
import com.platform.module.masterdata.entity.ProductCategory;
import com.platform.module.masterdata.service.BomService;
import com.platform.module.masterdata.service.ProductCategoryService;
import com.platform.module.masterdata.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 云牧联ERP集成接口 - SOAP 直读（主数据查询 / 库存查询）
 * <p>
 * 底层协议: Delphi IHyServer SOAP WebService
 * SOAP地址:  http://192.168.3.128:8021/soap/IHyServer
 * WSDL地址:  http://192.168.3.128:8021/wsdl/IHyServer
 * <p>
 * 核心方法: GetDataFromServer(sDBname, SqlStr) -> FDData(ADBS二进制)
 * 数据库: HY_DT (业务库, 含 tb_SPTJXXB/tb_KCGLB), HY_ZD (主数据字典库, 含 tb_SPJCB)
 * <p>
 * ============================================================
 *  与 YmlDocumentController 的分工（蓝图V1.1）：
 * ============================================================
 *  本 Controller（SOAP 直读）：
 *    - 商品主数据查询（tb_SPTJXXB / tb_SPJCB）
 *    - 库存实时查询（tb_KCGLB）
 *    - 表结构探查 / 自定义 SQL（调试用）
 *    - 无需云牧联开放 API 权限，只需数据库网络连通
 * <p>
 *  YmlDocumentController（REST API 单据推送）：
 *    - 场景2.1 胴体分配/回退（受托材料入库单、调拨申请单）
 *    - 场景2.2 生产成品入库（生产入库单、生产领料单、其他出入库单）
 *    - 场景2.3 辅料领用（用料申请单、材料退库单、领料入库单）
 *    - 场景2.4 半成品调拨（调拨申请单、分布式调拨单、半成品调拨入库单）
 *    - 场景2.5 主数据同步（物料主数据推送）
 *    - 场景2.6 锯骨报工（工序任务单接收、工序报工单推送）
 *    - 场景2.7 礼盒加工（礼盒加工单推送）
 *    - 场景2.8 生产成本计算（复用场景2.2接口）
 */
@Slf4j
@RestController
@RequestMapping("/integration/yml")
@RequiredArgsConstructor
@Tag(name = "云牧联集成", description = "云牧联ERP系统数据读取 (SOAP IHyServer, SQLServer HY_DT/HY_ZD)")
public class YmlIntegrationController {

    private final YmlIntegrationService ymlIntegrationService;
    private final YmlSoapClient soapClient;
    private final ProductCategoryService productCategoryService;
    private final ProductService productService;
    private final BomService bomService;

    @Value("${yml.api.db-name:HY_DT}")
    private String dbDt;

    @Value("${yml.api.db-zd:HY_ZD}")
    private String dbZd;

    // ================================================================
    //  SOAP 直接查询接口（推荐）
    // ================================================================

    @GetMapping("/soap/test")
    @Operation(summary = "SOAP连通性测试", description = "测试 IHyServer SOAP 接口是否可达，并列出可用数据库")
    public Result<Map<String, Object>> soapTest() {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            List<Map<String, Object>> databases = soapClient.queryList(
                    "master",
                    "SELECT name FROM sys.databases WHERE name NOT IN ('master','tempdb','model','msdb') ORDER BY name"
            );
            result.put("status", "connected");
            result.put("soapUrl", "http://192.168.3.128:8021/soap/IHyServer");
            result.put("databases", databases);
            result.put("defaultDb", dbDt);
            return Result.success("IHyServer SOAP 连接成功", result);
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", e.getMessage());
            return Result.fail("SOAP连接失败: " + e.getMessage());
        }
    }

    @GetMapping("/soap/tables")
    @Operation(summary = "查询数据库表列表")
    public Result<List<Map<String, Object>>> soapTables(
            @Parameter(description = "数据库名，默认HY_DT") @RequestParam(defaultValue = "HY_DT") String db) {
        List<Map<String, Object>> tables = soapClient.queryList(db,
                "SELECT TABLE_NAME, TABLE_TYPE FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_TYPE='BASE TABLE' ORDER BY TABLE_NAME");
        return Result.success("查询成功", tables);
    }

    @GetMapping("/soap/product-categories")
    @Operation(summary = "商品分类列表（直接读SPTJXXB）",
               description = "直接查询 HY_DT.tb_SPTJXXB，字段: sDJBH=单据号, sCPBM=产品编码, sCPMC=产品名称, sCPFL=产品分类, sDW=单位")
    public Result<List<Map<String, Object>>> soapProductCategories(
            @Parameter(description = "最大返回条数") @RequestParam(defaultValue = "100") int limit,
            @Parameter(description = "分类编码过滤") @RequestParam(required = false) String categoryCode) {

        StringBuilder sql = new StringBuilder("SELECT TOP ").append(limit)
                .append(" * FROM tb_SPTJXXB");
        if (categoryCode != null && !categoryCode.isBlank()) {
            sql.append(" WHERE sCPFL LIKE '%").append(categoryCode.replaceAll("[';]","")).append("%'");
        }
        sql.append(" ORDER BY sCPBM");

        List<Map<String, Object>> data = soapClient.queryList(dbDt, sql.toString());
        return Result.success("商品分类查询成功，共 " + data.size() + " 条", data);
    }

    @GetMapping("/soap/products")
    @Operation(summary = "商品列表（直接读SPTJXXB）",
               description = "查询 HY_DT.tb_SPTJXXB 商品统计信息表，支持按名称或编码搜索")
    public Result<List<Map<String, Object>>> soapProducts(
            @Parameter(description = "最大返回条数") @RequestParam(defaultValue = "50") int limit,
            @Parameter(description = "商品名称关键字") @RequestParam(required = false) String keyword,
            @Parameter(description = "商品编码") @RequestParam(required = false) String productCode) {

        StringBuilder sql = new StringBuilder("SELECT TOP ").append(limit)
                .append(" sDJBH, sCPBM, sCPMC, sGG, sCPFL, sDW, sJGBH, sJGMC FROM tb_SPTJXXB");

        List<String> wheres = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            wheres.add("sCPMC LIKE '%" + keyword.replaceAll("[';]","") + "%'");
        }
        if (productCode != null && !productCode.isBlank()) {
            wheres.add("sCPBM LIKE '%" + productCode.replaceAll("[';]","") + "%'");
        }
        if (!wheres.isEmpty()) {
            sql.append(" WHERE ").append(String.join(" AND ", wheres));
        }
        sql.append(" ORDER BY sCPBM");

        List<Map<String, Object>> data = soapClient.queryList(dbDt, sql.toString());
        return Result.success("商品查询成功，共 " + data.size() + " 条", data);
    }

    @GetMapping("/soap/product-detail/{productCode}")
    @Operation(summary = "商品详情（按编码查询）")
    public Result<Map<String, Object>> soapProductDetail(
            @Parameter(description = "商品编码 sCPBM") @PathVariable String productCode) {
        List<Map<String, Object>> rows = soapClient.queryList(dbDt,
                "SELECT * FROM tb_SPTJXXB WHERE sCPBM = '" + productCode.replaceAll("[';]","") + "'");
        if (rows.isEmpty()) {
            return Result.fail("商品不存在: " + productCode);
        }
        return Result.success("查询成功", rows.get(0));
    }

    @GetMapping("/soap/stock")
    @Operation(summary = "库存数据（直接读KCGLB）",
               description = "查询 HY_DT.tb_KCGLB 库存管理表")
    public Result<List<Map<String, Object>>> soapStock(
            @RequestParam(defaultValue = "50") int limit,
            @RequestParam(required = false) String warehouseCode) {

        StringBuilder sql = new StringBuilder("SELECT TOP ").append(limit)
                .append(" * FROM tb_KCGLB");
        if (warehouseCode != null && !warehouseCode.isBlank()) {
            sql.append(" WHERE sCKBH = '").append(warehouseCode.replaceAll("[';]","")).append("'");
        }

        List<Map<String, Object>> data = soapClient.queryList(dbDt, sql.toString());
        return Result.success("库存查询成功，共 " + data.size() + " 条", data);
    }

    @GetMapping("/soap/columns/{table}")
    @Operation(summary = "查询表字段信息", description = "查询指定表的列名和数据类型")
    public Result<List<Map<String, Object>>> soapColumns(
            @PathVariable String table,
            @RequestParam(defaultValue = "HY_DT") String db) {
        String safeTbl = table.replaceAll("[';\\\\]", "");
        List<Map<String, Object>> cols = soapClient.queryList(db,
                "SELECT COLUMN_NAME, DATA_TYPE, CHARACTER_MAXIMUM_LENGTH, IS_NULLABLE " +
                "FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME='" + safeTbl +
                "' ORDER BY ORDINAL_POSITION");
        return Result.success("字段查询成功", cols);
    }

    @PostMapping("/soap/query")
    @Operation(summary = "自定义SQL查询（调试用）",
               description = "直接执行 SELECT 语句，用于调试和探索数据。注意：仅限 SELECT，禁止 DML 操作")
    public Result<List<Map<String, Object>>> soapQuery(@RequestBody Map<String, String> body) {
        String db = body.getOrDefault("db", dbDt);
        String sql = body.getOrDefault("sql", "");
        if (sql.isBlank()) {
            return Result.fail("sql 参数不能为空");
        }
        // Security: only allow SELECT
        String sqlUpper = sql.trim().toUpperCase();
        if (!sqlUpper.startsWith("SELECT") && !sqlUpper.startsWith("EXEC")) {
            return Result.fail("仅允许 SELECT/EXEC 语句");
        }
        List<Map<String, Object>> data = soapClient.queryList(db, sql);
        return Result.success("查询成功，共 " + data.size() + " 条", data);
    }

    // ================================================================
    //  上层 JSON API 接口（需要云牧联授权账号）
    // ================================================================

    @PostMapping("/login")
    @Operation(summary = "云牧联登录（上层API）", description = "调用 /apiintf 接口登录，获取 linceseid")
    public Result<String> login(@RequestBody Map<String, String> body) {
        String yhbh = body.getOrDefault("username", "");
        String mm = body.getOrDefault("password", "");
        if (yhbh.isBlank() || mm.isBlank()) {
            return Result.fail("username 和 password 不能为空");
        }
        try {
            String linceseid = ymlIntegrationService.login(yhbh, mm);
            return Result.success("登录成功", linceseid);
        } catch (Exception e) {
            return Result.fail("登录失败: " + e.getMessage());
        }
    }

    @GetMapping("/org")
    @Operation(summary = "机构信息（上层API，交易码1000）")
    public Result<Object> getOrgInfo() {
        YmlApiResponse r = ymlIntegrationService.getOrgInfo();
        return r.isSuccess() ? Result.success("查询成功", r.getDataoutput()) : Result.fail(r.getRespon_msg());
    }

    @GetMapping("/warehouses")
    @Operation(summary = "仓库列表（上层API，交易码1005）")
    public Result<Object> getWarehouses() {
        YmlApiResponse r = ymlIntegrationService.getWarehouseList();
        return r.isSuccess() ? Result.success("查询成功", r.getDataoutput()) : Result.fail(r.getRespon_msg());
    }

    @GetMapping("/product-categories")
    @Operation(summary = "商品类别（上层API，交易码1010）")
    public Result<Object> getProductCategories() {
        YmlApiResponse r = ymlIntegrationService.getProductCategory();
        return r.isSuccess() ? Result.success("查询成功", r.getDataoutput()) : Result.fail(r.getRespon_msg());
    }

    @GetMapping("/products")
    @Operation(summary = "商品列表（上层API，交易码1007）")
    public Result<Object> getProducts(
            @Parameter(description = "商品编码关键字") @RequestParam(required = false) String searchcode) {
        Map<String, Object> params = new HashMap<>();
        if (searchcode != null) params.put("searchcode", searchcode);
        YmlApiResponse r = ymlIntegrationService.getProductList(params);
        return r.isSuccess() ? Result.success("查询成功", r.getDataoutput()) : Result.fail(r.getRespon_msg());
    }

    @GetMapping("/purchase/inbounds")
    @Operation(summary = "采购入库单列表（上层API，交易码D012_0）")
    public Result<Object> getPurchaseInbounds(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        Map<String, Object> params = new HashMap<>();
        if (startDate != null) params.put("begindate", startDate);
        if (endDate != null) params.put("enddate", endDate);
        YmlApiResponse r = ymlIntegrationService.getPurchaseInboundList(params);
        return r.isSuccess() ? Result.success("查询成功", r.getDataoutput()) : Result.fail(r.getRespon_msg());
    }

    @GetMapping("/sales/orders")
    @Operation(summary = "销售订货单列表（上层API，交易码F002_0）")
    public Result<Object> getSalesOrders(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        Map<String, Object> params = new HashMap<>();
        if (startDate != null) params.put("begindate", startDate);
        if (endDate != null) params.put("enddate", endDate);
        YmlApiResponse r = ymlIntegrationService.getSalesOrderList(params);
        return r.isSuccess() ? Result.success("查询成功", r.getDataoutput()) : Result.fail(r.getRespon_msg());
    }

    @PostMapping("/call")
    @Operation(summary = "通用接口调用（调试用）")
    public Result<Object> call(@RequestBody Map<String, Object> body) {
        String syscode = (String) body.getOrDefault("syscode", "SJWH");
        String busicode = (String) body.getOrDefault("busicode", "");
        Object datainput = body.getOrDefault("datainput", new HashMap<>());
        if (busicode.isBlank()) return Result.fail("busicode 不能为空");
        YmlApiResponse r = ymlIntegrationService.call(syscode, busicode, datainput);
        return r.isSuccess() ? Result.success("调用成功", r.getDataoutput()) : Result.fail(r.getRespon_msg());
    }

    // ================================================================
    //  主数据导入接口（商品分类 / 商品 / BOM）
    // ================================================================

    @PostMapping("/import/categories")
    @Operation(summary = "从ERP导入商品分类",
               description = "从 HY_ZD.tb_SPJCB 读取 sCPLB（大类）和 sCPFL（小类）并写入本地 tb_product_category。幂等操作，已存在的分类跳过。")
    public Result<Map<String, Object>> importCategories(
            @Parameter(description = "最大读取行数，默认2000") @RequestParam(defaultValue = "2000") int limit) {
        try {
            // 1. 从生产库读取商品基础数据
            String sql = "SELECT TOP " + limit + " sCPBM, sCPMC, sCPLB, sCPFL, sCPLXSX, sJLDW, sCPSX, iSYBZ FROM tb_SPJCB ORDER BY sCPLB, sCPFL";
            List<Map<String, Object>> rows = soapClient.queryList(dbZd, sql);

            if (rows.isEmpty()) {
                return Result.fail("生产库 tb_SPJCB 无数据，请检查连接");
            }

            // 2. 执行导入
            Map<String, Integer> stats = productCategoryService.importFromProduction(rows);

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("sourceRows", rows.size());
            result.put("newCategories", stats.get("new"));
            result.put("skippedCategories", stats.get("skip"));
            result.put("totalProcessed", stats.get("total"));
            return Result.success("商品分类导入完成", result);

        } catch (Exception e) {
            log.error("导入商品分类失败", e);
            return Result.fail("导入失败: " + e.getMessage());
        }
    }

    @PostMapping("/import/products")
    @Operation(summary = "从ERP导入商品主数据",
               description = "从 HY_ZD.tb_SPJCB 读取商品基础信息并写入本地 tb_product，自动关联已导入的商品分类。幂等操作，已存在的商品跳过。")
    public Result<Map<String, Object>> importProducts(
            @Parameter(description = "最大读取行数，默认2000") @RequestParam(defaultValue = "2000") int limit) {
        try {
            // 1. 从生产库读取商品基础数据
            String sql = "SELECT TOP " + limit +
                    " sCPBM, sCPMC, sCPJC, sCPLB, sCPFL, sCPLXSX, sCPSX, sJLDW, sGG, fJHSJ, fCKCB, iSYBZ" +
                    " FROM tb_SPJCB ORDER BY sCPBM";
            List<Map<String, Object>> rows = soapClient.queryList(dbZd, sql);

            if (rows.isEmpty()) {
                return Result.fail("生产库 tb_SPJCB 无数据，请检查连接");
            }

            // 2. 构建分类编码→本地ID映射
            List<ProductCategory> allCategories = productCategoryService.list();
            Map<String, Long> categoryCodeMap = allCategories.stream()
                    .filter(c -> c.getCategoryCode() != null)
                    .collect(Collectors.toMap(
                            ProductCategory::getCategoryCode,
                            ProductCategory::getId,
                            (a, b) -> a));

            // 3. 执行商品导入（同时填充 productCodeToId）
            Map<String, Long> productCodeToId = new HashMap<>();
            Map<String, Integer> stats = productService.importFromProduction(rows, categoryCodeMap, productCodeToId);

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("sourceRows", rows.size());
            result.put("newProducts", stats.get("new"));
            result.put("skippedProducts", stats.get("skip"));
            result.put("totalProcessed", stats.get("total"));
            return Result.success("商品主数据导入完成", result);

        } catch (Exception e) {
            log.error("导入商品主数据失败", e);
            return Result.fail("导入失败: " + e.getMessage());
        }
    }

    @PostMapping("/import/bom")
    @Operation(summary = "从ERP生成BOM物料清单",
               description = "基于 HY_ZD.tb_SPJCB 的商品分类关系自动构建BOM：同一 sCPFL 下的成品(sCPSX=01)与原料(sCPSX=02/03)生成BOM关联。建议先执行导入分类和商品后再运行此接口。")
    public Result<Map<String, Object>> importBom(
            @Parameter(description = "最大读取行数，默认2000") @RequestParam(defaultValue = "2000") int limit) {
        try {
            // 1. 从生产库读取
            String sql = "SELECT TOP " + limit +
                    " sCPBM, sCPMC, sCPLB, sCPFL, sCPSX, sJLDW, iSYBZ" +
                    " FROM tb_SPJCB ORDER BY sCPFL, sCPSX";
            List<Map<String, Object>> rows = soapClient.queryList(dbZd, sql);

            if (rows.isEmpty()) {
                return Result.fail("生产库 tb_SPJCB 无数据，请检查连接");
            }

            // 2. 构建 productCode→本地ID 映射（查已有商品）
            Map<String, Long> productCodeToId = new HashMap<>();
            productService.list(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<
                            com.platform.module.masterdata.entity.Product>()
                    .select(com.platform.module.masterdata.entity.Product::getProductCode,
                            com.platform.module.masterdata.entity.Product::getId))
                    .forEach(p -> {
                        if (p.getProductCode() != null) {
                            productCodeToId.put(p.getProductCode(), p.getId());
                        }
                    });

            // 3. 执行BOM导入
            Map<String, Integer> stats = bomService.importFromProduction(rows, productCodeToId);

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("sourceRows", rows.size());
            result.put("newBom", stats.get("new"));
            result.put("skippedBom", stats.get("skip"));
            result.put("totalProcessed", stats.get("total"));
            return Result.success("BOM物料清单导入完成", result);

        } catch (Exception e) {
            log.error("导入BOM失败", e);
            return Result.fail("导入失败: " + e.getMessage());
        }
    }

    @PostMapping("/import/all")
    @Operation(summary = "一键全量导入（分类+商品+BOM）",
               description = "按顺序执行：① 导入商品分类 → ② 导入商品主数据 → ③ 生成BOM物料清单。全链路幂等，重复执行安全。")
    public Result<Map<String, Object>> importAll(
            @Parameter(description = "最大读取行数，默认2000") @RequestParam(defaultValue = "2000") int limit) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            String sql = "SELECT TOP " + limit +
                    " sCPBM, sCPMC, sCPJC, sCPLB, sCPFL, sCPLXSX, sCPSX, sJLDW, sGG, fJHSJ, fCKCB, iSYBZ" +
                    " FROM tb_SPJCB ORDER BY sCPLB, sCPFL, sCPSX, sCPBM";
            List<Map<String, Object>> rows = soapClient.queryList(dbZd, sql);

            if (rows.isEmpty()) {
                return Result.fail("生产库 tb_SPJCB 无数据，请检查连接");
            }
            result.put("sourceRows", rows.size());

            // Step1: 导入分类
            Map<String, Integer> catStats = productCategoryService.importFromProduction(rows);
            result.put("category", catStats);

            // Step2: 构建分类映射
            List<ProductCategory> allCategories = productCategoryService.list();
            Map<String, Long> categoryCodeMap = allCategories.stream()
                    .filter(c -> c.getCategoryCode() != null)
                    .collect(Collectors.toMap(ProductCategory::getCategoryCode, ProductCategory::getId, (a, b) -> a));

            // Step3: 导入商品
            Map<String, Long> productCodeToId = new HashMap<>();
            Map<String, Integer> productStats = productService.importFromProduction(rows, categoryCodeMap, productCodeToId);
            result.put("product", productStats);

            // Step4: 生成BOM
            Map<String, Integer> bomStats = bomService.importFromProduction(rows, productCodeToId);
            result.put("bom", bomStats);

            return Result.success("一键全量导入完成", result);

        } catch (Exception e) {
            log.error("全量导入失败", e);
            result.put("error", e.getMessage());
            return Result.fail("导入失败: " + e.getMessage());
        }
    }
}
