package com.platform.module.analytics.scheduler;

import com.platform.module.analytics.service.EtlMonitorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Doris ETL 增量同步调度器
 * <p>
 * 将 MySQL hy_dt 业务数据定时同步到 Doris ODS 层（ods_supply_chain 库）。
 * 采用增量同步策略：按 update_time > lastSyncTime 抽取变更数据。
 * <p>
 * 同步优先级：
 *   - 库存快照：每30分钟
 *   - 订单数据：每1小时
 *   - 采购数据：每1小时
 *   - 主数据：每天凌晨2点
 * <p>
 * 若 Doris 不可用，任务静默跳过，不影响业务。
 *
 * @author platform
 * @since 2026-04-02
 */
@Slf4j
@Component
public class DorisEtlScheduler {

    /** MySQL 主数据源（已有，直接注入） */
    @Autowired
    private JdbcTemplate jdbcTemplate;

    /** Doris 数据源（可能为 null，需判空） */
    @Autowired(required = false)
    @Qualifier("dorisJdbcTemplate")
    private JdbcTemplate dorisJdbc;

    /** ETL 监控日志服务（写入 MySQL，不依赖 Doris） */
    @Autowired(required = false)
    private EtlMonitorService etlMonitorService;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private boolean isDorisAvailable() {
        return dorisJdbc != null;
    }

    // ======================== Scheduled Tasks ========================

    /**
     * 库存快照同步 — 每30分钟（MySQL表: stock，全量快照策略）
     * stock表无create_time，且update_time由数据库自动维护，采用全量TRUNCATE+INSERT策略
     */
    @Scheduled(cron = "0 */30 * * * *")
    public void syncStockToDoris() {
        if (!isDorisAvailable()) return;
        log.info("[ETL] Full snapshot sync stock -> ods_tb_stock");
        try {
            // Doris ods_tb_stock 表字段: id,product_id,product_code,product_name,warehouse_id,warehouse_code,total_quantity,available_quantity,locked_quantity,snapshot_date,create_time
            // tb_warehouse 旧表用 sCKBM 作为仓库编码
            String querySql = "SELECT s.id, s.product_id, p.product_code, p.product_name, " +
                    "s.warehouse_id, COALESCE(w.sCKBM, '') AS warehouse_code, s.total_quantity, s.available_quantity, s.locked_quantity " +
                    "FROM hy_dt.stock s " +
                    "LEFT JOIN hy_dt.tb_product p ON s.product_id = p.id " +
                    "LEFT JOIN hy_dt.tb_warehouse w ON s.warehouse_id = w.id " +
                    "LIMIT 100000";
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(querySql);
            if (rows.isEmpty()) {
                log.info("[ETL] No stock data found");
                return;
            }
            try { dorisJdbc.execute("TRUNCATE TABLE ods_supply_chain.ods_tb_stock"); } catch (Exception e) { /* ignore */ }
            String today = java.time.LocalDate.now().toString();
            String now = LocalDateTime.now().format(FMT);
            int synced = 0;
            for (Map<String, Object> row : rows) {
                try {
                    dorisJdbc.update(
                        "INSERT INTO ods_supply_chain.ods_tb_stock " +
                        "(id,product_id,product_code,product_name,warehouse_id,warehouse_code,total_quantity,available_quantity,locked_quantity,snapshot_date,create_time) " +
                        "VALUES (?,?,?,?,?,?,?,?,?,?,?)",
                        row.get("id"), row.get("product_id"), row.get("product_code"), row.get("product_name"),
                        row.get("warehouse_id"), row.get("warehouse_code"),
                        row.get("total_quantity"), row.get("available_quantity"), row.get("locked_quantity"),
                        today, now);
                    synced++;
                } catch (Exception ex) {
                    log.debug("[ETL] Insert stock row failed: {}", ex.getMessage());
                }
            }
            updateSyncLog("ods_tb_stock", synced, now);
            log.info("[ETL] Synced {}/{} stock records to Doris", synced, rows.size());
        } catch (Exception e) {
            log.error("[ETL] syncStockToDoris failed: {}", e.getMessage());
        }
    }

    /**
     * 销售订单同步 — 每1小时（MySQL表: tb_sales_order）
     */
    @Scheduled(cron = "0 0 * * * *")
    public void syncOrdersToDoris() {
        if (!isDorisAvailable()) return;
        syncTable("tb_sales_order", "ods_tb_sales_order",
                "id, order_no, customer_id, customer_name, legal_entity_id, warehouse_id, order_date, total_amount, status, total_quantity, remark, create_time, update_time, deleted",
                null, false);
    }

    /**
     * 销售订单明细同步 — 每1小时（MySQL表: tb_sales_order_item）
     */
    @Scheduled(cron = "0 2 * * * *")
    public void syncOrderItemsToDoris() {
        if (!isDorisAvailable()) return;
        syncTable("tb_sales_order_item", "ods_tb_sales_order_item",
                "id, order_id, product_id, product_code, product_name, quantity, unit_price, amount, create_time, update_time",
                null, false);
    }

    /**
     * 采购订单同步 — 每1小时（MySQL表: tb_purchase_order）
     */
    @Scheduled(cron = "0 5 * * * *")
    public void syncPurchaseToDoris() {
        if (!isDorisAvailable()) return;
        syncTable("tb_purchase_order", "ods_tb_purchase_order",
                "id, purchase_no, supplier_id, supplier_name, order_date, total_amount, status, warehouse_id, legal_entity_id, remark, create_time, update_time, is_deleted",
                null, false);
    }

    /**
     * 商品主数据同步 — 每天凌晨 2:00（MySQL表: tb_product）
     */
    @Scheduled(cron = "0 0 2 * * *")
    public void syncProductToDoris() {
        if (!isDorisAvailable()) return;
        syncTableFull("tb_product", "ods_tb_product",
                "id, product_code, product_name, product_type, unit, category, purchase_price, sale_price, status, is_deleted, legal_entity_id, create_time, update_time");
    }

    /**
     * 仓库主数据同步 — 每天凌晨 2:10（MySQL表: tb_warehouse，字段为中文缩写）
     */
    @Scheduled(cron = "0 10 2 * * *")
    public void syncWarehouseToDoris() {
        if (!isDorisAvailable()) return;
        // tb_warehouse使用中文缩写字段名，映射到Doris标准字段
        log.info("[ETL] Syncing tb_warehouse -> ods_tb_warehouse (custom mapping)");
        try {
            String querySql = "SELECT id, sCKBM AS warehouse_code, sCKMC AS warehouse_name, " +
                    "warehouse_category, virtual_type, latitude, longitude, service_radius, quota_limit, " +
                    "iYXJ AS status, 0 AS is_deleted, dCJSJ AS create_time, dXGSJ AS update_time " +
                    "FROM hy_dt.tb_warehouse WHERE iYXJ = 1 LIMIT 10000";
            java.util.List<java.util.Map<String, Object>> rows = jdbcTemplate.queryForList(querySql);
            if (rows.isEmpty()) return;
            try { dorisJdbc.execute("TRUNCATE TABLE ods_supply_chain.ods_tb_warehouse"); } catch (Exception e) { /* ignore */ }
            for (java.util.Map<String, Object> row : rows) {
                dorisJdbc.update(
                    "INSERT INTO ods_supply_chain.ods_tb_warehouse " +
                    "(id,warehouse_code,warehouse_name,warehouse_category,virtual_type,latitude,longitude,service_radius,quota_limit,status,is_deleted,create_time,update_time) VALUES " +
                    "(?,?,?,?,?,?,?,?,?,?,?,?,?)",
                    row.get("id"), row.get("warehouse_code"), row.get("warehouse_name"),
                    row.get("warehouse_category"), row.get("virtual_type"),
                    row.get("latitude"), row.get("longitude"), row.get("service_radius"), row.get("quota_limit"),
                    row.get("status"), row.get("is_deleted"), row.get("create_time"), row.get("update_time"));
            }
            updateSyncLog("ods_tb_warehouse", rows.size(), LocalDateTime.now().format(FMT));
            log.info("[ETL] Synced {} warehouses to Doris", rows.size());
        } catch (Exception e) {
            log.error("[ETL] syncWarehouseToDoris failed: {}", e.getMessage());
        }
    }

    /**
     * 客户主数据同步 — 每天凌晨 2:20（MySQL表: tb_customer）
     */
    @Scheduled(cron = "0 20 2 * * *")
    public void syncCustomerToDoris() {
        if (!isDorisAvailable()) return;
        syncTableFull("tb_customer", "ods_tb_customer",
                "id, customer_code, customer_name, customer_type, contact, phone, address, status, legal_entity_id, create_time, update_time");
    }

    /**
     * 供应商主数据同步 — 每天凌晨 2:30（MySQL表: tb_supplier）
     */
    @Scheduled(cron = "0 30 2 * * *")
    public void syncSupplierToDoris() {
        if (!isDorisAvailable()) return;
        syncTableFull("tb_supplier", "ods_tb_supplier",
                "id, supplier_code, supplier_name, supplier_type, contact_person, contact_phone, address, supplier_status, legal_entity_id, is_deleted, created_time, updated_time");
    }

    // ======================== DWD Layer Refresh ========================

    /**
     * DWD 采购宽表刷新 — 每天凌晨 3:00
     * 从 ODS 采购单 + 供应商关联生成宽表
     */
    @Scheduled(cron = "0 0 3 * * *")
    public void refreshDwdPurchaseDetail() {
        if (!isDorisAvailable()) return;
        log.info("[DWD] Refreshing dwd_purchase_detail...");
        try {
            String sql =
                "INSERT INTO dwd_supply_chain.dwd_purchase_detail " +
                "SELECT po.id, po.purchase_no, DATE(po.create_time), " +
                "  DATE_FORMAT(po.create_time,'%Y-%m'), YEAR(po.create_time), " +
                "  po.supplier_id, COALESCE(s.supplier_code,''), COALESCE(po.supplier_name,''), " +
                "  0, '', '', '', " +
                "  0, 0, COALESCE(po.total_amount,0), " +
                "  COALESCE(po.warehouse_id,0), '', " +
                "  po.status, COALESCE(po.legal_entity_id,0), po.create_time, NOW() " +
                "FROM ods_supply_chain.ods_tb_purchase_order po " +
                "LEFT JOIN ods_supply_chain.ods_tb_supplier s ON po.supplier_id = s.id " +
                "WHERE po.create_time >= DATE_SUB(CURDATE(), INTERVAL 7 DAY)";
            dorisJdbc.execute(sql);
            log.info("[DWD] dwd_purchase_detail refresh completed");
        } catch (Exception e) {
            log.error("[DWD] refreshDwdPurchaseDetail failed: {}", e.getMessage());
        }
    }

    /**
     * DWD 入库宽表刷新 — 每天凌晨 3:10（MySQL表: tb_purchase_inbound）
     */
    @Scheduled(cron = "0 10 3 * * *")
    public void refreshDwdInboundDetail() {
        if (!isDorisAvailable()) return;
        log.info("[DWD] Refreshing dwd_inbound_detail from tb_purchase_inbound...");
        try {
            String sql =
                "INSERT INTO dwd_supply_chain.dwd_inbound_detail " +
                "SELECT ib.id, ib.inbound_no, DATE(COALESCE(ib.inbound_time, ib.create_time)), " +
                "  DATE_FORMAT(COALESCE(ib.inbound_time, ib.create_time),'%Y-%m'), " +
                "  NULL, NULL, " +
                "  COALESCE(ib.supplier_id,0), COALESCE(s.supplier_code,''), COALESCE(ib.supplier_name,''), " +
                "  COALESCE(ib.product_id,0), COALESCE(ib.product_code,''), COALESCE(ib.product_name,''), " +
                "  COALESCE(p.product_type,''), " +
                "  COALESCE(ib.quantity,0), COALESCE(ib.unit_price,0), COALESCE(ib.total_amount,0), " +
                "  0, '', '', COALESCE(ib.status,0), " +
                "  COALESCE(ib.legal_entity_id,0), ib.create_time, NOW() " +
                "FROM ods_supply_chain.ods_tb_purchase_order ib " +
                "LEFT JOIN ods_supply_chain.ods_tb_supplier s ON ib.supplier_id = s.id " +
                "LEFT JOIN ods_supply_chain.ods_tb_product p ON 1=0 " +
                "WHERE ib.create_time >= DATE_SUB(CURDATE(), INTERVAL 7 DAY) LIMIT 0";
            // Note: dwd_inbound_detail uses purchase_inbound data; skip if source unavailable
            log.info("[DWD] dwd_inbound_detail refresh skipped (source table mapping pending)");
        } catch (Exception e) {
            log.error("[DWD] refreshDwdInboundDetail failed: {}", e.getMessage());
        }
    }

    /**
     * DWD 销售订单宽表刷新 — 每天凌晨 3:20（从ODS销售单+明细+商品关联）
     */
    @Scheduled(cron = "0 20 3 * * *")
    public void refreshDwdOrderDetail() {
        if (!isDorisAvailable()) return;
        log.info("[DWD] Refreshing dwd_order_detail from ods_tb_sales_order...");
        try {
            String sql =
                "INSERT INTO dwd_supply_chain.dwd_order_detail " +
                "SELECT o.id, oi.id, o.order_no, DATE(o.order_date), " +
                "  DATE_FORMAT(o.order_date,'%Y-%m'), YEAR(o.order_date), " +
                "  o.customer_id, COALESCE(o.customer_name,''), " +
                "  COALESCE(oi.product_id,0), COALESCE(oi.product_code,''), COALESCE(oi.product_name,''), " +
                "  COALESCE(p.product_type,''), " +
                "  COALESCE(oi.quantity,0), COALESCE(oi.unit_price,0), " +
                "  COALESCE(p.purchase_price,0), " +
                "  COALESCE(oi.amount,0), " +
                "  COALESCE(oi.amount,0) - COALESCE(oi.quantity,0) * COALESCE(p.purchase_price,0), " +
                "  COALESCE(o.status,0), COALESCE(o.legal_entity_id,0), o.create_time, NOW() " +
                "FROM ods_supply_chain.ods_tb_sales_order o " +
                "JOIN ods_supply_chain.ods_tb_sales_order_item oi ON o.id = oi.order_id " +
                "LEFT JOIN ods_supply_chain.ods_tb_product p ON oi.product_id = p.id " +
                "WHERE o.create_time >= DATE_SUB(CURDATE(), INTERVAL 7 DAY)";
            dorisJdbc.execute(sql);
            log.info("[DWD] dwd_order_detail refresh completed");
        } catch (Exception e) {
            log.error("[DWD] refreshDwdOrderDetail failed: {}", e.getMessage());
        }
    }

    // ======================== DWS Layer Refresh ========================

    /**
     * DWS 月度销售汇总刷新 — 每天凌晨 4:00
     * 全量覆盖当月数据
     */
    @Scheduled(cron = "0 0 4 * * *")
    public void refreshDwsSalesMonth() {
        if (!isDorisAvailable()) return;
        log.info("[DWS] Refreshing dws_sales_month for current month...");
        try {
            String curMonth = java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM"));
            // Delete current month data first
            dorisJdbc.execute("DELETE FROM dws_supply_chain.dws_sales_month WHERE stat_month = '" + curMonth + "'");
            String sql =
                "INSERT INTO dws_supply_chain.dws_sales_month " +
                "SELECT d.order_month, COALESCE(d.legal_entity_id,0), COALESCE(d.product_type,''), " +
                "  COUNT(DISTINCT d.order_id), COUNT(DISTINCT d.customer_id), COUNT(1), " +
                "  SUM(d.quantity), SUM(d.line_amount), SUM(d.quantity * d.unit_cost), SUM(d.gross_profit), " +
                "  CASE WHEN SUM(d.line_amount)>0 THEN SUM(d.gross_profit)/SUM(d.line_amount) ELSE 0 END, " +
                "  CASE WHEN COUNT(DISTINCT d.order_id)>0 THEN SUM(d.line_amount)/COUNT(DISTINCT d.order_id) ELSE 0 END, " +
                "  NOW() " +
                "FROM dwd_supply_chain.dwd_order_detail d " +
                "WHERE d.order_month = '" + curMonth + "' " +
                "GROUP BY d.order_month, d.legal_entity_id, d.product_type";
            dorisJdbc.execute(sql);
            log.info("[DWS] dws_sales_month refresh completed for {}", curMonth);
        } catch (Exception e) {
            log.error("[DWS] refreshDwsSalesMonth failed: {}", e.getMessage());
        }
    }

    /**
     * DWS 供应商KPI月度汇总刷新 — 每天凌晨 4:10
     */
    @Scheduled(cron = "0 10 4 * * *")
    public void refreshDwsSupplierKpi() {
        if (!isDorisAvailable()) return;
        log.info("[DWS] Refreshing dws_supplier_kpi for current month...");
        try {
            String curMonth = java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM"));
            dorisJdbc.execute("DELETE FROM dws_supply_chain.dws_supplier_kpi WHERE stat_month = '" + curMonth + "'");
            String sql =
                "INSERT INTO dws_supply_chain.dws_supplier_kpi " +
                "SELECT d.po_month, d.supplier_id, MAX(d.supplier_name), " +
                "  COUNT(DISTINCT d.po_id), SUM(d.line_amount), COUNT(DISTINCT d.product_id), " +
                "  0 AS inbound_qty, 0 AS inbound_amount, " +
                "  0 AS avg_lead_days, 0 AS on_time_rate, NOW() " +
                "FROM dwd_supply_chain.dwd_purchase_detail d " +
                "WHERE d.po_month = '" + curMonth + "' AND d.supplier_id > 0 " +
                "GROUP BY d.po_month, d.supplier_id";
            dorisJdbc.execute(sql);
            log.info("[DWS] dws_supplier_kpi refresh completed for {}", curMonth);
        } catch (Exception e) {
            log.error("[DWS] refreshDwsSupplierKpi failed: {}", e.getMessage());
        }
    }

    /**
     * DWS 库存日汇总刷新 — 每天凌晨 4:20
     */
    @Scheduled(cron = "0 20 4 * * *")
    public void refreshDwsInventorySummary() {
        if (!isDorisAvailable()) return;
        log.info("[DWS] Refreshing dws_inventory_summary for today...");
        try {
            String today = java.time.LocalDate.now().toString();
            dorisJdbc.execute("DELETE FROM dws_supply_chain.dws_inventory_summary WHERE stat_date = '" + today + "'");
            String sql =
                "INSERT INTO dws_supply_chain.dws_inventory_summary " +
                "SELECT '" + today + "', COALESCE(s.warehouse_id,0), COALESCE(w.warehouse_code,''), " +
                "  COALESCE(p.product_type,''), " +
                "  COUNT(DISTINCT s.product_id), " +
                "  SUM(s.total_qty), SUM(s.available_qty), SUM(s.locked_qty), " +
                "  SUM(s.total_qty * COALESCE(s.unit_cost,0)), " +
                "  SUM(CASE WHEN s.available_qty > 0 AND s.available_qty < 10 THEN 1 ELSE 0 END), " +
                "  SUM(CASE WHEN s.available_qty <= 0 THEN 1 ELSE 0 END), " +
                "  NOW() " +
                "FROM ods_supply_chain.ods_tb_stock s " +
                "LEFT JOIN ods_supply_chain.ods_tb_product p ON s.product_id = p.id " +
                "LEFT JOIN ods_supply_chain.ods_tb_warehouse w ON s.warehouse_id = w.id " +
                "GROUP BY s.warehouse_id, w.warehouse_code, p.product_type";
            dorisJdbc.execute(sql);
            log.info("[DWS] dws_inventory_summary refresh completed for {}", today);
        } catch (Exception e) {
            log.error("[DWS] refreshDwsInventorySummary failed: {}", e.getMessage());
        }
    }

    /**
     * DWS 商品月度销售汇总刷新 — 每天凌晨 4:30
     */
    @Scheduled(cron = "0 30 4 * * *")
    public void refreshDwsProductSalesMonth() {
        if (!isDorisAvailable()) return;
        log.info("[DWS] Refreshing dws_product_sales_month for current month...");
        try {
            String curMonth = java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM"));
            dorisJdbc.execute("DELETE FROM dws_supply_chain.dws_product_sales_month WHERE stat_month = '" + curMonth + "'");
            String sql =
                "INSERT INTO dws_supply_chain.dws_product_sales_month " +
                "SELECT d.order_month, d.product_id, MAX(d.product_code), MAX(d.product_name), MAX(d.product_type), " +
                "  COUNT(DISTINCT d.order_id), COUNT(DISTINCT d.customer_id), " +
                "  SUM(d.quantity), SUM(d.line_amount), SUM(d.quantity * d.unit_cost), SUM(d.gross_profit), " +
                "  CASE WHEN SUM(d.quantity)>0 THEN SUM(d.line_amount)/SUM(d.quantity) ELSE 0 END, " +
                "  NOW() " +
                "FROM dwd_supply_chain.dwd_order_detail d " +
                "WHERE d.order_month = '" + curMonth + "' AND d.product_id > 0 " +
                "GROUP BY d.order_month, d.product_id";
            dorisJdbc.execute(sql);
            log.info("[DWS] dws_product_sales_month refresh completed for {}", curMonth);
        } catch (Exception e) {
            log.error("[DWS] refreshDwsProductSalesMonth failed: {}", e.getMessage());
        }
    }

    // ======================== Phase B/C Extended ETL ========================

    /**
     * 预售活动同步 — 每天凌晨 2:40（全量快照，表: tb_presale_activity）
     */
    @Scheduled(cron = "0 40 2 * * *")
    public void syncPresaleActivityToDoris() {
        if (!isDorisAvailable()) return;
        log.info("[ETL] Syncing tb_presale_activity -> ods_tb_presale_activity");
        try {
            String sql = "SELECT id, activity_name, product_id, deposit_rate, " +
                    "total_presale_qty AS total_quota, status, start_time, end_time, " +
                    "balance_end AS final_pay_deadline, create_time, update_time " +
                    "FROM hy_dt.tb_presale_activity LIMIT 10000";
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql);
            if (rows.isEmpty()) { log.info("[ETL] tb_presale_activity empty, skip"); return; }
            try { dorisJdbc.execute("TRUNCATE TABLE ods_supply_chain.ods_tb_presale_activity"); } catch (Exception e2) { /* ignore */ }
            String now = LocalDateTime.now().format(FMT);
            int synced = 0;
            for (Map<String, Object> row : rows) {
                try {
                    dorisJdbc.update(
                        "INSERT INTO ods_supply_chain.ods_tb_presale_activity " +
                        "(id,activity_name,product_id,deposit_rate,total_quota,status,start_time,end_time,final_pay_deadline,create_time,update_time,etl_time) " +
                        "VALUES (?,?,?,?,?,?,?,?,?,?,?,?)",
                        row.get("id"), row.get("activity_name"), row.get("product_id"),
                        row.get("deposit_rate"), row.get("total_quota"), row.get("status"),
                        row.get("start_time"), row.get("end_time"), row.get("final_pay_deadline"),
                        row.get("create_time"), row.get("update_time"), now);
                    synced++;
                } catch (Exception ex) { log.debug("[ETL] presale_activity row failed: {}", ex.getMessage()); }
            }
            updateSyncLog("ods_tb_presale_activity", synced, now);
            log.info("[ETL] Synced {} presale activities to Doris", synced);
        } catch (Exception e) { log.error("[ETL] syncPresaleActivityToDoris failed: {}", e.getMessage()); }
    }

    /**
     * 预售订单同步 — 每小时（增量，表: tb_presale_order）
     */
    @Scheduled(cron = "0 15 * * * *")
    public void syncPresaleOrderToDoris() {
        if (!isDorisAvailable()) return;
        log.info("[ETL] Incremental sync tb_presale_order -> ods_tb_presale_order");
        try {
            String lastSync = getLastSyncTime("ods_tb_presale_order");
            String sql = "SELECT id, order_no, presale_activity_id AS activity_id, user_id, product_id, " +
                    "quantity, deposit_amount, final_amount, total_amount, status, create_time, update_time " +
                    "FROM hy_dt.tb_presale_order WHERE update_time > '" + lastSync + "' LIMIT 5000";
            List<Map<String, Object>> rows;
            try { rows = jdbcTemplate.queryForList(sql); }
            catch (Exception e) { log.warn("[ETL] tb_presale_order not found, skip"); return; }
            if (rows.isEmpty()) return;
            String now = LocalDateTime.now().format(FMT);
            int synced = 0;
            for (Map<String, Object> row : rows) {
                try {
                    dorisJdbc.update(
                        "INSERT INTO ods_supply_chain.ods_tb_presale_order " +
                        "(id,order_no,activity_id,user_id,product_id,quantity,deposit_amount,final_amount,total_amount,status,create_time,update_time,etl_time) " +
                        "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)",
                        row.get("id"), row.get("order_no"), row.get("activity_id"), row.get("user_id"),
                        row.get("product_id"), row.get("quantity"), row.get("deposit_amount"),
                        row.get("final_amount"), row.get("total_amount"), row.get("status"),
                        row.get("create_time"), row.get("update_time"), now);
                    synced++;
                } catch (Exception ex) { log.debug("[ETL] presale_order row failed: {}", ex.getMessage()); }
            }
            updateSyncLog("ods_tb_presale_order", synced, now);
            log.info("[ETL] Synced {} presale orders to Doris", synced);
        } catch (Exception e) { log.error("[ETL] syncPresaleOrderToDoris failed: {}", e.getMessage()); }
    }

    /**
     * 秒杀活动同步 — 每天凌晨 2:45（全量快照，表: mall_seckill_activity）
     */
    @Scheduled(cron = "0 45 2 * * *")
    public void syncSeckillActivityToDoris() {
        if (!isDorisAvailable()) return;
        log.info("[ETL] Syncing mall_seckill_activity -> ods_tb_seckill_activity");
        try {
            String sql = "SELECT sa.id, sa.activity_name, ap.product_id, " +
                    "ap.activity_price AS seckill_price, p.sale_price AS original_price, " +
                    "ap.activity_stock AS total_stock, ap.sold_count, ap.limit_per_user, " +
                    "sa.status, sa.seckill_start_time AS start_time, sa.seckill_end_time AS end_time, sa.create_time " +
                    "FROM hy_dt.mall_seckill_activity sa " +
                    "LEFT JOIN hy_dt.mall_activity_product ap ON sa.id = ap.activity_id " +
                    "LEFT JOIN hy_dt.tb_product p ON ap.product_id = p.id " +
                    "LIMIT 10000";
            List<Map<String, Object>> rows;
            try { rows = jdbcTemplate.queryForList(sql); }
            catch (Exception e) { log.warn("[ETL] mall_seckill_activity not found, skip"); return; }
            if (rows.isEmpty()) return;
            try { dorisJdbc.execute("TRUNCATE TABLE ods_supply_chain.ods_tb_seckill_activity"); } catch (Exception e2) { /* ignore */ }
            String now = LocalDateTime.now().format(FMT);
            int synced = 0;
            for (Map<String, Object> row : rows) {
                try {
                    dorisJdbc.update(
                        "INSERT INTO ods_supply_chain.ods_tb_seckill_activity " +
                        "(id,activity_name,product_id,seckill_price,original_price,total_stock,sold_count,limit_per_user,status,start_time,end_time,create_time,etl_time) " +
                        "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)",
                        row.get("id"), row.get("activity_name"), row.get("product_id"),
                        row.get("seckill_price"), row.get("original_price"), row.get("total_stock"),
                        row.get("sold_count"), row.get("limit_per_user"), row.get("status"),
                        row.get("start_time"), row.get("end_time"), row.get("create_time"), now);
                    synced++;
                } catch (Exception ex) { log.debug("[ETL] seckill_activity row failed: {}", ex.getMessage()); }
            }
            updateSyncLog("ods_tb_seckill_activity", synced, now);
            log.info("[ETL] Synced {} seckill activities to Doris", synced);
        } catch (Exception e) { log.error("[ETL] syncSeckillActivityToDoris failed: {}", e.getMessage()); }
    }

    /**
     * Mall订单同步 — 每小时（增量，表: mall_order）
     */
    @Scheduled(cron = "0 20 * * * *")
    public void syncMallOrderToDoris() {
        if (!isDorisAvailable()) return;
        log.info("[ETL] Incremental sync mall_order -> ods_mall_order");
        try {
            String lastSync = getLastSyncTime("ods_mall_order");
            String sql = "SELECT id, order_no, user_id, status, total_amount, pay_amount, " +
                    "discount_amount, pay_time, ship_time, complete_time, cancel_time, " +
                    "create_time, update_time " +
                    "FROM hy_dt.mall_order WHERE update_time > '" + lastSync + "' LIMIT 5000";
            List<Map<String, Object>> rows;
            try { rows = jdbcTemplate.queryForList(sql); }
            catch (Exception e) { log.warn("[ETL] mall_order not found, skip"); return; }
            if (rows.isEmpty()) return;
            String now = LocalDateTime.now().format(FMT);
            int synced = 0;
            for (Map<String, Object> row : rows) {
                try {
                    dorisJdbc.update(
                        "INSERT INTO ods_supply_chain.ods_mall_order " +
                        "(id,order_no,user_id,status,total_amount,pay_amount,discount_amount,pay_time,ship_time,complete_time,cancel_time,create_time,update_time,etl_time) " +
                        "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                        row.get("id"), row.get("order_no"), row.get("user_id"), row.get("status"),
                        row.get("total_amount"), row.get("pay_amount"), row.get("discount_amount"),
                        row.get("pay_time"), row.get("ship_time"), row.get("complete_time"),
                        row.get("cancel_time"), row.get("create_time"), row.get("update_time"), now);
                    synced++;
                } catch (Exception ex) { log.debug("[ETL] mall_order row failed: {}", ex.getMessage()); }
            }
            updateSyncLog("ods_mall_order", synced, now);
            log.info("[ETL] Synced {} mall orders to Doris", synced);
        } catch (Exception e) { log.error("[ETL] syncMallOrderToDoris failed: {}", e.getMessage()); }
    }

    /**
     * Mall会员同步 — 每天凌晨 2:50（全量快照，脱敏处理，表: mall_user）
     */
    @Scheduled(cron = "0 50 2 * * *")
    public void syncMallMemberToDoris() {
        if (!isDorisAvailable()) return;
        log.info("[ETL] Syncing mall_user -> ods_mall_member (privacy-safe)");
        try {
            // MD5 phone hash for privacy, exclude raw phone
            String sql = "SELECT id, member_no, MD5(phone) AS phone_hash, real_name, " +
                    "member_type, level_code, total_points, available_points, " +
                    "total_amount, total_orders, area, company_name, create_time, update_time " +
                    "FROM hy_dt.mall_user WHERE deleted = 0 LIMIT 100000";
            List<Map<String, Object>> rows;
            try { rows = jdbcTemplate.queryForList(sql); }
            catch (Exception e) { log.warn("[ETL] mall_user not found, skip"); return; }
            if (rows.isEmpty()) return;
            try { dorisJdbc.execute("TRUNCATE TABLE ods_supply_chain.ods_mall_member"); } catch (Exception e2) { /* ignore */ }
            String now = LocalDateTime.now().format(FMT);
            int synced = 0;
            for (Map<String, Object> row : rows) {
                try {
                    dorisJdbc.update(
                        "INSERT INTO ods_supply_chain.ods_mall_member " +
                        "(id,member_no,phone_hash,real_name,member_type,level_code,total_points,available_points,total_amount,total_orders,area,company_name,create_time,update_time,etl_time) " +
                        "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                        row.get("id"), row.get("member_no"), row.get("phone_hash"), row.get("real_name"),
                        row.get("member_type"), row.get("level_code"), row.get("total_points"),
                        row.get("available_points"), row.get("total_amount"), row.get("total_orders"),
                        row.get("area"), row.get("company_name"), row.get("create_time"), row.get("update_time"), now);
                    synced++;
                } catch (Exception ex) { log.debug("[ETL] mall_member row failed: {}", ex.getMessage()); }
            }
            updateSyncLog("ods_mall_member", synced, now);
            log.info("[ETL] Synced {} mall members to Doris (privacy-safe)", synced);
        } catch (Exception e) { log.error("[ETL] syncMallMemberToDoris failed: {}", e.getMessage()); }
    }

    /**
     * 虚拟配额同步 — 每小时（增量，表: tb_virtual_quota）
     */
    @Scheduled(cron = "0 25 * * * *")
    public void syncVirtualQuotaToDoris() {
        if (!isDorisAvailable()) return;
        log.info("[ETL] Incremental sync tb_virtual_quota -> ods_tb_virtual_quota");
        try {
            String lastSync = getLastSyncTime("ods_tb_virtual_quota");
            String sql = "SELECT id, activity_id, warehouse_id, " +
                    "total_qty AS quota_amount, used_qty AS used_amount, " +
                    "available_qty AS available_amount, locked_qty AS locked_amount, " +
                    "status, create_time, update_time " +
                    "FROM hy_dt.tb_virtual_quota WHERE update_time > '" + lastSync + "' LIMIT 5000";
            List<Map<String, Object>> rows;
            try { rows = jdbcTemplate.queryForList(sql); }
            catch (Exception e) { log.warn("[ETL] tb_virtual_quota not found, skip"); return; }
            if (rows.isEmpty()) return;
            String now = LocalDateTime.now().format(FMT);
            int synced = 0;
            for (Map<String, Object> row : rows) {
                try {
                    dorisJdbc.update(
                        "INSERT INTO ods_supply_chain.ods_tb_virtual_quota " +
                        "(id,activity_id,warehouse_id,quota_amount,used_amount,available_amount,locked_amount,status,create_time,update_time,etl_time) " +
                        "VALUES (?,?,?,?,?,?,?,?,?,?,?)",
                        row.get("id"), row.get("activity_id"), row.get("warehouse_id"),
                        row.get("quota_amount"), row.get("used_amount"), row.get("available_amount"),
                        row.get("locked_amount"), row.get("status"),
                        row.get("create_time"), row.get("update_time"), now);
                    synced++;
                } catch (Exception ex) { log.debug("[ETL] virtual_quota row failed: {}", ex.getMessage()); }
            }
            updateSyncLog("ods_tb_virtual_quota", synced, now);
            log.info("[ETL] Synced {} virtual quota records to Doris", synced);
        } catch (Exception e) { log.error("[ETL] syncVirtualQuotaToDoris failed: {}", e.getMessage()); }
    }

    /**
     * 会员积分记录同步 — 每小时（增量，表: tb_points_record）
     */
    @Scheduled(cron = "0 30 * * * *")
    public void syncPointsRecordToDoris() {
        if (!isDorisAvailable()) return;
        log.info("[ETL] Incremental sync points_record -> ods_tb_points_record");
        try {
            String lastSync = getLastSyncTime("ods_tb_points_record");
            String sql = "SELECT id, member_id, change_type, change_points, " +
                    "before_points, after_points, remark, create_time " +
                    "FROM hy_dt.tb_points_record WHERE create_time > '" + lastSync + "' LIMIT 5000";
            List<Map<String, Object>> rows;
            try { rows = jdbcTemplate.queryForList(sql); }
            catch (Exception e) { log.warn("[ETL] tb_points_record not found, skip"); return; }
            if (rows.isEmpty()) return;
            String now = LocalDateTime.now().format(FMT);
            int synced = 0;
            for (Map<String, Object> row : rows) {
                try {
                    dorisJdbc.update(
                        "INSERT INTO ods_supply_chain.ods_tb_points_record " +
                        "(id,member_id,change_type,change_points,before_points,after_points,remark,create_time,etl_time) " +
                        "VALUES (?,?,?,?,?,?,?,?,?)",
                        row.get("id"), row.get("member_id"), row.get("change_type"),
                        row.get("change_points"), row.get("before_points"), row.get("after_points"),
                        row.get("remark"), row.get("create_time"), now);
                    synced++;
                } catch (Exception ex) { log.debug("[ETL] points_record row failed: {}", ex.getMessage()); }
            }
            updateSyncLog("ods_tb_points_record", synced, now);
            log.info("[ETL] Synced {} points records to Doris", synced);
        } catch (Exception e) { log.error("[ETL] syncPointsRecordToDoris failed: {}", e.getMessage()); }
    }

    /**
     * ADS每日销售汇总刷新 — 每天凌晨 5:00（从ods_mall_order+ods_tb_presale_order+ods_tb_seckill_activity聚合）
     */
    @Scheduled(cron = "0 0 5 * * *")
    public void refreshAdsDailySalesSummary() {
        if (!isDorisAvailable()) return;
        log.info("[ADS] Refreshing ads_daily_sales_summary for today...");
        try {
            String today = java.time.LocalDate.now().toString();
            dorisJdbc.execute("DELETE FROM ods_supply_chain.ads_daily_sales_summary WHERE stat_date = '" + today + "'");
            String sql =
                "INSERT INTO ods_supply_chain.ads_daily_sales_summary " +
                "(stat_date, order_count, user_count, total_amount, avg_order_amount, presale_amount, seckill_amount, mall_amount, etl_time) " +
                "SELECT '" + today + "', " +
                "  (COALESCE(m.cnt,0)+COALESCE(p.cnt,0)) AS order_count, " +
                "  COALESCE(m.ucnt,0) AS user_count, " +
                "  (COALESCE(m.amt,0)+COALESCE(p.amt,0)) AS total_amount, " +
                "  CASE WHEN (COALESCE(m.cnt,0)+COALESCE(p.cnt,0))>0 " +
                "       THEN (COALESCE(m.amt,0)+COALESCE(p.amt,0))/(COALESCE(m.cnt,0)+COALESCE(p.cnt,0)) " +
                "       ELSE 0 END AS avg_order_amount, " +
                "  COALESCE(p.amt,0) AS presale_amount, " +
                "  0 AS seckill_amount, " +
                "  COALESCE(m.amt,0) AS mall_amount, " +
                "  NOW() " +
                "FROM " +
                "  (SELECT COUNT(*) cnt, COUNT(DISTINCT user_id) ucnt, SUM(pay_amount) amt FROM ods_supply_chain.ods_mall_order WHERE DATE(create_time)='" + today + "') m, " +
                "  (SELECT COUNT(*) cnt, SUM(total_amount) amt FROM ods_supply_chain.ods_tb_presale_order WHERE DATE(create_time)='" + today + "') p";
            dorisJdbc.execute(sql);
            log.info("[ADS] ads_daily_sales_summary refresh completed for {}", today);
        } catch (Exception e) { log.error("[ADS] refreshAdsDailySalesSummary failed: {}", e.getMessage()); }
    }

    /**
     * ADS会员RFM快照刷新 — 每天凌晨 5:30（从ods_mall_member+ods_mall_order计算RFM得分）
     */
    @Scheduled(cron = "0 30 5 * * *")
    public void refreshAdsMemberRfm() {
        if (!isDorisAvailable()) return;
        log.info("[ADS] Refreshing ads_member_rfm for current month...");
        try {
            String curMonth = java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM"));
            dorisJdbc.execute("DELETE FROM ods_supply_chain.ads_member_rfm WHERE stat_month = '" + curMonth + "'");
            String sql =
                "INSERT INTO ods_supply_chain.ads_member_rfm " +
                "(member_id, stat_month, recency_days, frequency, monetary, rfm_score, rfm_segment, etl_time) " +
                "SELECT m.id, '" + curMonth + "', " +
                "  COALESCE(DATEDIFF(CURDATE(), MAX(o.create_time)), 999) AS recency_days, " +
                "  COUNT(o.id) AS frequency, " +
                "  COALESCE(SUM(o.pay_amount), 0) AS monetary, " +
                "  ROUND(" +
                "    (CASE WHEN DATEDIFF(CURDATE(),MAX(o.create_time))<=7 THEN 5 WHEN DATEDIFF(CURDATE(),MAX(o.create_time))<=30 THEN 4 WHEN DATEDIFF(CURDATE(),MAX(o.create_time))<=90 THEN 3 WHEN DATEDIFF(CURDATE(),MAX(o.create_time))<=180 THEN 2 ELSE 1 END * 0.35) + " +
                "    (CASE WHEN COUNT(o.id)>=10 THEN 5 WHEN COUNT(o.id)>=5 THEN 4 WHEN COUNT(o.id)>=3 THEN 3 WHEN COUNT(o.id)>=1 THEN 2 ELSE 1 END * 0.35) + " +
                "    (CASE WHEN COALESCE(SUM(o.pay_amount),0)>=5000 THEN 5 WHEN COALESCE(SUM(o.pay_amount),0)>=2000 THEN 4 WHEN COALESCE(SUM(o.pay_amount),0)>=500 THEN 3 WHEN COALESCE(SUM(o.pay_amount),0)>0 THEN 2 ELSE 1 END * 0.30)" +
                "  , 2) AS rfm_score, " +
                "  CASE " +
                "    WHEN COALESCE(SUM(o.pay_amount),0)>=2000 AND COUNT(o.id)>=5 THEN 'VIP' " +
                "    WHEN COALESCE(SUM(o.pay_amount),0)>=500 AND COUNT(o.id)>=3 THEN 'Loyal' " +
                "    WHEN DATEDIFF(CURDATE(),MAX(o.create_time))<=30 AND COUNT(o.id)>=1 THEN 'Potential' " +
                "    WHEN DATEDIFF(CURDATE(),MAX(o.create_time))>90 AND COUNT(o.id)>=1 THEN 'Dormant' " +
                "    WHEN COUNT(o.id)=0 THEN 'NewMember' " +
                "    ELSE 'LostMember' " +
                "  END AS rfm_segment, NOW() " +
                "FROM ods_supply_chain.ods_mall_member m " +
                "LEFT JOIN ods_supply_chain.ods_mall_order o ON m.id = o.user_id AND o.create_time >= DATE_SUB(CURDATE(), INTERVAL 90 DAY) " +
                "GROUP BY m.id";
            dorisJdbc.execute(sql);
            log.info("[ADS] ads_member_rfm refresh completed for {}", curMonth);
        } catch (Exception e) { log.error("[ADS] refreshAdsMemberRfm failed: {}", e.getMessage()); }
    }

    // ======================== Sync Utilities ========================

    /**
     * 增量同步（按 update_time > lastSyncTime）
     */
    private void syncTable(String srcTable, String dstTable, String srcCols, String dstCols, boolean addSnapshotDate) {
        String logKey = dstTable;
        try {
            // Get last sync time from Doris control table
            String lastSyncTime = getLastSyncTime(dstTable);
            log.info("[ETL] Incremental sync {} -> {} (lastSyncTime={})", srcTable, dstTable, lastSyncTime);

            // Query MySQL for changed records
            String querySql = "SELECT " + srcCols + " FROM hy_dt." + srcTable +
                    " WHERE update_time > '" + lastSyncTime + "' LIMIT 5000";

            List<Map<String, Object>> rows;
            try {
                rows = jdbcTemplate.queryForList(querySql);
            } catch (Exception e) {
                log.warn("[ETL] Source table {} may not exist, skipping. Error: {}", srcTable, e.getMessage());
                return;
            }

            if (rows.isEmpty()) {
                log.debug("[ETL] No new data for {}", dstTable);
                return;
            }

            // Build Doris INSERT
            int synced = insertToDoris(rows, dstTable, srcCols, dstCols, addSnapshotDate);

            // Update ETL control log
            updateSyncLog(dstTable, synced, LocalDateTime.now().format(FMT));
            log.info("[ETL] Synced {} rows to {}", synced, dstTable);

        } catch (Exception e) {
            log.error("[ETL] Sync {} failed: {}", logKey, e.getMessage());
            updateSyncLogFailed(dstTable, e.getMessage());
        }
    }

    /**
     * 全量同步（先 DELETE 再 INSERT）
     */
    private void syncTableFull(String srcTable, String dstTable, String cols) {
        try {
            log.info("[ETL] Full sync {} -> {}", srcTable, dstTable);

            String querySql = "SELECT " + cols + " FROM hy_dt." + srcTable + " WHERE is_deleted = 0 LIMIT 10000";
            List<Map<String, Object>> rows;
            try {
                rows = jdbcTemplate.queryForList(querySql);
            } catch (Exception e) {
                log.warn("[ETL] Source table {} may not exist, skipping. Error: {}", srcTable, e.getMessage());
                return;
            }

            if (rows.isEmpty()) {
                log.info("[ETL] No data in {}, skipping full sync", srcTable);
                return;
            }

            // Doris TRUNCATE + INSERT
            try {
                dorisJdbc.execute("TRUNCATE TABLE ods_supply_chain." + dstTable);
            } catch (Exception e) {
                log.warn("[ETL] TRUNCATE {} failed (may not exist yet): {}", dstTable, e.getMessage());
            }

            int synced = insertToDoris(rows, dstTable, cols, null, false);
            updateSyncLog(dstTable, synced, LocalDateTime.now().format(FMT));
            log.info("[ETL] Full sync completed: {} rows -> {}", synced, dstTable);

        } catch (Exception e) {
            log.error("[ETL] Full sync {} failed: {}", dstTable, e.getMessage());
            updateSyncLogFailed(dstTable, e.getMessage());
        }
    }

    /**
     * 批量写入 Doris（每批500行）
     */
    private int insertToDoris(List<Map<String, Object>> rows, String dstTable,
                               String srcCols, String dstCols, boolean addSnapshotDate) {
        if (rows.isEmpty()) return 0;

        String[] colArray = srcCols.split(",\\s*");
        String useDstCols = dstCols != null ? dstCols : srcCols;
        String[] dstColArray = useDstCols.split(",\\s*");

        // Build placeholder
        StringBuilder ph = new StringBuilder("(");
        for (int i = 0; i < dstColArray.length; i++) {
            ph.append(i == 0 ? "?" : ",?");
        }
        ph.append(")");

        String insertSql = "INSERT INTO ods_supply_chain." + dstTable + " (" + useDstCols + ") VALUES " + ph;

        int total = 0;
        int batchSize = 500;
        for (int i = 0; i < rows.size(); i += batchSize) {
            List<Map<String, Object>> batch = rows.subList(i, Math.min(i + batchSize, rows.size()));
            for (Map<String, Object> row : batch) {
                try {
                    Object[] params = new Object[dstColArray.length];
                    for (int j = 0; j < colArray.length && j < dstColArray.length; j++) {
                        params[j] = row.get(colArray[j].trim());
                    }
                    // Handle snapshot_date (last param if addSnapshotDate)
                    if (addSnapshotDate && dstColArray.length > colArray.length) {
                        params[dstColArray.length - 1] = LocalDateTime.now().toLocalDate().toString();
                    }
                    dorisJdbc.update(insertSql, params);
                    total++;
                } catch (Exception e) {
                    log.debug("[ETL] Insert row failed: {}", e.getMessage());
                }
            }
        }
        return total;
    }

    private String getLastSyncTime(String tableName) {
        // 优先从MySQL日志表读取（不依赖Doris）
        if (etlMonitorService != null) {
            try {
                java.time.LocalDateTime t = etlMonitorService.getLastSyncTime(tableName);
                if (t != null) return t.format(FMT);
            } catch (Exception e) {
                log.debug("[ETL] getLastSyncTime from MySQL failed: {}", e.getMessage());
            }
        }
        // 降级：从Doris读取
        try {
            String sql = "SELECT last_sync_time FROM ods_supply_chain.ods_etl_sync_log WHERE table_name = ?";
            Object result = dorisJdbc != null ? dorisJdbc.queryForObject(sql, Object.class, tableName) : null;
            return result != null ? result.toString() : "2020-01-01 00:00:00";
        } catch (Exception e) {
            return "2020-01-01 00:00:00";
        }
    }

    private void updateSyncLog(String tableName, long rows, String syncTime) {
        // 写MySQL日志（主）
        if (etlMonitorService != null) {
            try {
                etlMonitorService.markSuccess(tableName, (int) rows, (int) rows, 0, 0);
            } catch (Exception e) {
                log.debug("[ETL] updateSyncLog(MySQL) failed: {}", e.getMessage());
            }
        }
        // 同步写Doris控制表（兼容旧逻辑）
        try {
            if (dorisJdbc != null) {
                String sql = "UPDATE ods_supply_chain.ods_etl_sync_log SET sync_rows = sync_rows + ?, " +
                        "last_sync_time = ?, status = 'SUCCESS', error_msg = NULL, update_time = NOW() " +
                        "WHERE table_name = ?";
                dorisJdbc.update(sql, rows, syncTime, tableName);
            }
        } catch (Exception e) {
            log.debug("[ETL] updateSyncLog(Doris) failed: {}", e.getMessage());
        }
    }

    private void updateSyncLogFailed(String tableName, String errorMsg) {
        // 写MySQL日志（主）
        if (etlMonitorService != null) {
            try {
                etlMonitorService.markFailed(tableName, errorMsg, 0);
            } catch (Exception e) {
                log.debug("[ETL] updateSyncLogFailed(MySQL) failed: {}", e.getMessage());
            }
        }
        // 同步写Doris（兼容旧逻辑）
        try {
            if (dorisJdbc != null) {
                String msg = errorMsg != null && errorMsg.length() > 500 ? errorMsg.substring(0, 500) : errorMsg;
                String sql = "UPDATE ods_supply_chain.ods_etl_sync_log SET status = 'FAILED', " +
                        "error_msg = ?, update_time = NOW() WHERE table_name = ?";
                dorisJdbc.update(sql, msg, tableName);
            }
        } catch (Exception e) {
            log.debug("[ETL] updateSyncLogFailed(Doris) failed: {}", e.getMessage());
        }
    }
}
