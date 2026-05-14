package com.platform.module.integration.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.platform.common.exception.BusinessException;
import com.platform.module.integration.dto.yml.YmlCallbackRequest;
import com.platform.module.integration.dto.yml.YmlDocumentItem;
import com.platform.module.integration.dto.yml.YmlDocumentRequest;
import com.platform.module.integration.dto.yml.YmlDocumentResult;
import com.platform.module.integration.entity.ProcessTask;
import com.platform.module.integration.mapper.ProcessTaskMapper;
import com.platform.module.integration.service.YmlDocumentService;
import com.platform.module.inventory.dto.StockAdjustDTO;
import com.platform.module.inventory.service.InventoryService;
import com.platform.module.masterdata.entity.Product;
import com.platform.module.masterdata.mapper.ProductMapper;
import com.platform.module.system.entity.Warehouse;
import com.platform.module.system.mapper.WarehouseMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 云牧联单据对接服务实现
 * <p>
 * 对接方式：标准 REST API + JSON POST（云牧联 /apiintf 端点）
 * 认证方式：linceseid（通过 YmlIntegrationService.login() 获取，当天有效）
 * <p>
 * 接口说明：
 *   云牧联提供了 /apiintf 统一接口，通过 busicode 区分业务：
 *   - 读取类：SJWH/D012_0/F002_0 等（已在 YmlIntegrationService 实现）
 *   - 写入类：各单据推送接口（本类实现）
 * <p>
 * 注意：接收类接口（云牧联→中台）由 YmlDocumentController 的 POST 端点接收，
 * 本类负责处理接收到的单据数据（入库/出库流程联动等）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class YmlDocumentServiceImpl implements YmlDocumentService {

    @Value("${yml.api.url:http://192.168.3.128:8021/apiintf}")
    private String apiUrl;

    @Value("${yml.api.linceseid:}")
    private String linceseid;

    /**
     * 默认法人主体ID（云牧联场景使用，可通过配置覆盖）
     */
    @Value("${yml.default.legal-entity-id:1}")
    private Long defaultLegalEntityId;

    /**
     * 默认成品仓ID（云牧联生产入库使用，可通过配置覆盖）
     */
    @Value("${yml.default.finished-warehouse-id:1}")
    private Long defaultFinishedWarehouseId;

    /**
     * 默认行政仓/原料仓ID（辅料领用/退库使用）
     */
    @Value("${yml.default.material-warehouse-id:1}")
    private Long defaultMaterialWarehouseId;

    private final RestTemplate restTemplate = new RestTemplate();
    private final InventoryService inventoryService;
    private final ProductMapper productMapper;
    private final WarehouseMapper warehouseMapper;
    private final ProcessTaskMapper processTaskMapper;

    // ======================================================
    //  中台 → 云牧联  推送实现
    // ======================================================

    @Override
    public YmlDocumentResult pushEntrustInbound(YmlDocumentRequest req) {
        // 场景2.1 受托材料入库单（委外）
        // busicode: D_IN_ENTRUST（具体交易码以云牧联对接文档为准）
        Map<String, Object> datainput = buildDocInput(req);
        datainput.put("djtype", "ENTRUST_IN"); // 单据类型标识
        return callYmlPushApi("CCGL", "D_IN_ENTRUST_4", datainput, req.getSrcDocNo(), "ENTRUST_INBOUND");
    }

    @Override
    public YmlDocumentResult pushTransferApply(YmlDocumentRequest req) {
        // 场景2.1 调拨申请单
        Map<String, Object> datainput = buildDocInput(req);
        return callYmlPushApi("CCGL", "T_APPLY_4", datainput, req.getSrcDocNo(), "TRANSFER_APPLY");
    }

    @Override
    public YmlDocumentResult pushMaterialInbound(YmlDocumentRequest req) {
        // 场景2.3 领料入库单（辅料入库通知云牧联）
        Map<String, Object> datainput = buildDocInput(req);
        return callYmlPushApi("CCGL", "M_IN_4", datainput, req.getSrcDocNo(), "MATERIAL_INBOUND");
    }

    @Override
    public YmlDocumentResult pushSemiTransferApply(YmlDocumentRequest req) {
        // 场景2.4 半成品调拨申请单
        Map<String, Object> datainput = buildDocInput(req);
        return callYmlPushApi("CCGL", "SEMI_T_APPLY_4", datainput, req.getSrcDocNo(), "SEMI_TRANSFER");
    }

    @Override
    public YmlDocumentResult pushMasterData(YmlDocumentRequest req) {
        // 场景2.5 物料主数据同步
        Map<String, Object> datainput = buildDocInput(req);
        return callYmlPushApi("SJWH", "MATERIAL_SYNC_4", datainput, req.getSrcDocNo(), "MASTER_DATA");
    }

    @Override
    public YmlDocumentResult pushProcessReport(YmlDocumentRequest req) {
        // 场景2.6 工序报工单（锯骨称重回写）
        Map<String, Object> datainput = buildDocInput(req);
        datainput.put("taskdocno", req.getTaskDocNo());
        return callYmlPushApi("SCGL", "PROC_REPORT_4", datainput, req.getSrcDocNo(), "PROCESS_REPORT");
    }

    @Override
    public YmlDocumentResult pushGiftBoxReport(YmlDocumentRequest req) {
        // 场景2.7 礼盒加工单（分部位称重回写）
        Map<String, Object> datainput = buildDocInput(req);
        datainput.put("gifttaskno", req.getGiftBoxTaskNo());
        return callYmlPushApi("SCGL", "GIFTBOX_4", datainput, req.getSrcDocNo(), "GIFT_BOX_REPORT");
    }

    // ======================================================
    //  云牧联 → 中台  接收实现
    // ======================================================

    /**
     * 【场景2.1】接收受托材料出库单（委外）
     * 胴体回退确认：云牧联确认出库 → 中台执行委外成品仓入库（增加库存）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public YmlDocumentResult receiveEntrustOutbound(YmlCallbackRequest req) {
        log.info("[YML回调] 受托材料出库单 ymlDocNo={} items={}", req.getYmlDocNo(),
                req.getItems() == null ? 0 : req.getItems().size());
        if (req.getItems() == null || req.getItems().isEmpty()) {
            return YmlDocumentResult.ok(req.getSrcDocNo(), req.getYmlDocNo(), "ENTRUST_OUTBOUND");
        }
        // 受托出库→中台视为委外成品入库（增加成品仓库存）
        adjustStockFromItems(req, "IN", 5, // reasonCode=5 系统调整
                "云牧联委外受托出库 ymlDocNo=" + req.getYmlDocNo(),
                defaultFinishedWarehouseId);
        return YmlDocumentResult.ok(req.getSrcDocNo(), req.getYmlDocNo(), "ENTRUST_OUTBOUND");
    }

    /**
     * 【场景2.2 & 2.8】接收生产入库单
     * 成品/废料入库 → 增加成品仓库存（FINISHED），废料另行处理
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public YmlDocumentResult receiveProductionInbound(YmlCallbackRequest req) {
        log.info("[YML回调] 生产入库单 ymlDocNo={} materialType={} items={}",
                req.getYmlDocNo(), req.getMaterialType(),
                req.getItems() == null ? 0 : req.getItems().size());
        if (req.getItems() == null || req.getItems().isEmpty()) {
            return YmlDocumentResult.ok(req.getSrcDocNo(), req.getYmlDocNo(), "PROD_INBOUND");
        }

        boolean isWaste = "WASTE".equalsIgnoreCase(req.getMaterialType());
        String remark = isWaste
                ? "云牧联生产废料入库 ymlDocNo=" + req.getYmlDocNo()
                : "云牧联生产成品入库 ymlDocNo=" + req.getYmlDocNo();

        // 成品和废料都增加库存（废料可根据业务需要区分仓库）
        adjustStockFromItems(req, "IN", 5, remark, defaultFinishedWarehouseId);
        return YmlDocumentResult.ok(req.getSrcDocNo(), req.getYmlDocNo(), "PROD_INBOUND");
    }

    /**
     * 【场景2.2 & 2.8】接收生产领料单
     * 生产过程领料 → 扣减原料仓库存，用于成本计算
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public YmlDocumentResult receiveProductionPicking(YmlCallbackRequest req) {
        log.info("[YML回调] 生产领料单 ymlDocNo={} items={}", req.getYmlDocNo(),
                req.getItems() == null ? 0 : req.getItems().size());
        if (req.getItems() == null || req.getItems().isEmpty()) {
            return YmlDocumentResult.ok(req.getSrcDocNo(), req.getYmlDocNo(), "PROD_PICKING");
        }
        adjustStockFromItems(req, "OUT", 5,
                "云牧联生产领料 ymlDocNo=" + req.getYmlDocNo(),
                defaultMaterialWarehouseId);
        return YmlDocumentResult.ok(req.getSrcDocNo(), req.getYmlDocNo(), "PROD_PICKING");
    }

    /**
     * 【场景2.2】接收其他入库单
     * 调拨/形态转换/盘点/组装-拆卸入库 → 增加库存
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public YmlDocumentResult receiveOtherInbound(YmlCallbackRequest req) {
        log.info("[YML回调] 其他入库单 ymlDocNo={} items={}", req.getYmlDocNo(),
                req.getItems() == null ? 0 : req.getItems().size());
        if (req.getItems() == null || req.getItems().isEmpty()) {
            return YmlDocumentResult.ok(req.getSrcDocNo(), req.getYmlDocNo(), "OTHER_INBOUND");
        }
        // 根据单据子类型选择仓库：优先从明细行的 ckbh 确定，无法识别时用默认成品仓
        adjustStockFromItems(req, "IN", 1, // reasonCode=1 盘盈/入库
                "云牧联其他入库 ymlDocNo=" + req.getYmlDocNo(),
                defaultFinishedWarehouseId);
        return YmlDocumentResult.ok(req.getSrcDocNo(), req.getYmlDocNo(), "OTHER_INBOUND");
    }

    /**
     * 【场景2.2】接收其他出库单
     * 调拨/形态转换/盘点/拆卸出库 → 扣减库存
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public YmlDocumentResult receiveOtherOutbound(YmlCallbackRequest req) {
        log.info("[YML回调] 其他出库单 ymlDocNo={} items={}", req.getYmlDocNo(),
                req.getItems() == null ? 0 : req.getItems().size());
        if (req.getItems() == null || req.getItems().isEmpty()) {
            return YmlDocumentResult.ok(req.getSrcDocNo(), req.getYmlDocNo(), "OTHER_OUTBOUND");
        }
        adjustStockFromItems(req, "OUT", 2, // reasonCode=2 盘亏/出库
                "云牧联其他出库 ymlDocNo=" + req.getYmlDocNo(),
                defaultFinishedWarehouseId);
        return YmlDocumentResult.ok(req.getSrcDocNo(), req.getYmlDocNo(), "OTHER_OUTBOUND");
    }

    /**
     * 【场景2.3】接收用料申请单
     * 云牧联生产过程包辅材/调料领料申请 → 扣减行政仓库存
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public YmlDocumentResult receiveMaterialApply(YmlCallbackRequest req) {
        log.info("[YML回调] 用料申请单 ymlDocNo={} items={}", req.getYmlDocNo(),
                req.getItems() == null ? 0 : req.getItems().size());
        if (req.getItems() == null || req.getItems().isEmpty()) {
            return YmlDocumentResult.ok(req.getSrcDocNo(), req.getYmlDocNo(), "MATERIAL_APPLY");
        }
        // 用料申请 → 行政仓出库（扣减辅料库存）
        adjustStockFromItems(req, "OUT", 5,
                "云牧联用料申请领料 ymlDocNo=" + req.getYmlDocNo(),
                defaultMaterialWarehouseId);
        return YmlDocumentResult.ok(req.getSrcDocNo(), req.getYmlDocNo(), "MATERIAL_APPLY");
    }

    /**
     * 【场景2.3】接收材料退库单
     * 包辅材/调料退库 → 增加行政仓库存
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public YmlDocumentResult receiveMaterialReturn(YmlCallbackRequest req) {
        log.info("[YML回调] 材料退库单 ymlDocNo={} items={}", req.getYmlDocNo(),
                req.getItems() == null ? 0 : req.getItems().size());
        if (req.getItems() == null || req.getItems().isEmpty()) {
            return YmlDocumentResult.ok(req.getSrcDocNo(), req.getYmlDocNo(), "MATERIAL_RETURN");
        }
        // 材料退库 → 行政仓入库（增加辅料库存）
        adjustStockFromItems(req, "IN", 5,
                "云牧联材料退库 ymlDocNo=" + req.getYmlDocNo(),
                defaultMaterialWarehouseId);
        return YmlDocumentResult.ok(req.getSrcDocNo(), req.getYmlDocNo(), "MATERIAL_RETURN");
    }

    /**
     * 【场景2.4】接收分布式调拨单
     * 半成品调拨确认 → 扣减源仓库存（调拨出库）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public YmlDocumentResult receiveDistTransfer(YmlCallbackRequest req) {
        log.info("[YML回调] 分布式调拨单 ymlDocNo={} items={}", req.getYmlDocNo(),
                req.getItems() == null ? 0 : req.getItems().size());
        if (req.getItems() == null || req.getItems().isEmpty()) {
            return YmlDocumentResult.ok(req.getSrcDocNo(), req.getYmlDocNo(), "DIST_TRANSFER");
        }
        // 调拨单确认 → 扣减发出仓库存
        adjustStockFromItems(req, "OUT", 5,
                "云牧联分布式调拨出库 ymlDocNo=" + req.getYmlDocNo(),
                defaultFinishedWarehouseId);
        return YmlDocumentResult.ok(req.getSrcDocNo(), req.getYmlDocNo(), "DIST_TRANSFER");
    }

    /**
     * 【场景2.4】接收半成品调拨入库单
     * 半成品到达确认 → 增加目标仓库存（WMS原料仓入库）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public YmlDocumentResult receiveSemiInbound(YmlCallbackRequest req) {
        log.info("[YML回调] 半成品调拨入库单 ymlDocNo={} items={}", req.getYmlDocNo(),
                req.getItems() == null ? 0 : req.getItems().size());
        if (req.getItems() == null || req.getItems().isEmpty()) {
            return YmlDocumentResult.ok(req.getSrcDocNo(), req.getYmlDocNo(), "SEMI_INBOUND");
        }
        // 半成品调拨入库 → 增加原料仓库存
        adjustStockFromItems(req, "IN", 5,
                "云牧联半成品调拨入库 ymlDocNo=" + req.getYmlDocNo(),
                defaultMaterialWarehouseId);
        return YmlDocumentResult.ok(req.getSrcDocNo(), req.getYmlDocNo(), "SEMI_INBOUND");
    }

    /**
     * 【场景2.6】接收工序任务单
     * 云牧联下发锯骨工序任务 → 持久化到 tb_process_task，供操作终端展示
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public YmlDocumentResult receiveProcessTask(YmlCallbackRequest req) {
        log.info("[YML回调] 工序任务单 ymlDocNo={} processName={} taskDate={}",
                req.getYmlDocNo(), req.getProcessName(), req.getTaskDate());

        // 幂等检查：同一云牧联单据号不重复创建
        Long existCount = processTaskMapper.selectCount(
                new LambdaQueryWrapper<ProcessTask>()
                        .eq(ProcessTask::getYmlDocNo, req.getYmlDocNo())
        );
        if (existCount != null && existCount > 0) {
            log.info("[YML回调] 工序任务单已存在，跳过重复创建 ymlDocNo={}", req.getYmlDocNo());
            return YmlDocumentResult.ok(req.getSrcDocNo(), req.getYmlDocNo(), "PROCESS_TASK");
        }

        ProcessTask task = new ProcessTask();
        task.setYmlDocNo(req.getYmlDocNo());
        task.setSrcDocNo(req.getSrcDocNo());
        task.setJgbh(req.getJgbh());
        task.setJgmc(req.getJgmc());
        task.setCkbh(req.getCkbh());
        task.setCkmc(req.getCkmc());
        task.setProcessName(req.getProcessName());
        task.setBz(req.getBz());
        task.setStatus(0); // 待执行

        if (req.getDjrq() != null && !req.getDjrq().isBlank()) {
            try {
                task.setDjrq(LocalDate.parse(req.getDjrq(), DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            } catch (Exception e) {
                log.warn("[YML回调] 工序任务单日期格式异常 djrq={}", req.getDjrq());
            }
        }
        if (req.getTaskDate() != null && !req.getTaskDate().isBlank()) {
            try {
                task.setTaskDate(LocalDate.parse(req.getTaskDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            } catch (Exception e) {
                log.warn("[YML回调] 工序任务单计划日期格式异常 taskDate={}", req.getTaskDate());
            }
        }

        processTaskMapper.insert(task);
        log.info("[YML回调] 工序任务单已持久化 id={} ymlDocNo={}", task.getId(), task.getYmlDocNo());
        return YmlDocumentResult.ok(req.getSrcDocNo(), req.getYmlDocNo(), "PROCESS_TASK");
    }

    // ======================================================
    //  Internal helpers
    // ======================================================

    /**
     * 批量按明细行调整库存
     *
     * @param req            回调请求（含明细行）
     * @param adjustType     IN-入库/OUT-出库
     * @param reasonCode     调整原因码
     * @param remark         备注
     * @param defaultWarehouseId 当明细行无法匹配仓库时使用的默认仓库ID
     */
    private void adjustStockFromItems(YmlCallbackRequest req, String adjustType,
                                      int reasonCode, String remark, Long defaultWarehouseId) {
        List<YmlDocumentItem> items = req.getItems();
        if (items == null || items.isEmpty()) {
            return;
        }
        for (YmlDocumentItem item : items) {
            if (item.getCpbm() == null || item.getSl() == null
                    || item.getSl().compareTo(BigDecimal.ZERO) <= 0) {
                log.warn("[YML库存调整] 明细行数据不完整，跳过: cpbm={} sl={}", item.getCpbm(), item.getSl());
                continue;
            }

            // 1. 根据商品编码查询商品ID
            Product product = productMapper.selectOne(
                    new LambdaQueryWrapper<Product>()
                            .eq(Product::getProductCode, item.getCpbm())
                            .last("LIMIT 1")
            );
            if (product == null) {
                log.warn("[YML库存调整] 商品不存在，跳过: cpbm={}", item.getCpbm());
                continue;
            }

            // 2. 根据明细行 ckbh 查询仓库ID，无法匹配时使用默认仓库
            Long warehouseId = resolveWarehouseId(item.getCkbh(), defaultWarehouseId);

            // 3. 执行库存调整
            StockAdjustDTO dto = new StockAdjustDTO();
            dto.setWarehouseId(warehouseId);
            dto.setProductId(product.getId());
            dto.setLegalEntityId(product.getLegalEntityId() != null
                    ? product.getLegalEntityId() : defaultLegalEntityId);
            dto.setAdjustmentType(adjustType);
            dto.setAdjustQuantity(item.getSl().intValue());
            dto.setReasonCode(reasonCode);
            dto.setReasonDesc(remark);
            dto.setUnitCost(item.getDj());
            dto.setBatchNo(item.getPch());
            dto.setAdjustedBy("YML_SYSTEM");
            dto.setRemark(remark);

            try {
                inventoryService.adjustStock(dto);
                log.info("[YML库存调整] {} {} productCode={} qty={} warehouseId={}",
                        adjustType, req.getYmlDocNo(), item.getCpbm(), item.getSl(), warehouseId);
            } catch (BusinessException e) {
                log.error("[YML库存调整] 调整失败 productCode={} error={}", item.getCpbm(), e.getMessage());
                throw e;
            }
        }
    }

    /**
     * 根据仓库编号（ckbh）解析仓库ID，找不到时使用默认仓库ID
     */
    private Long resolveWarehouseId(String ckbh, Long defaultWarehouseId) {
        if (ckbh == null || ckbh.isBlank()) {
            return defaultWarehouseId;
        }
        try {
            Warehouse warehouse = warehouseMapper.selectOne(
                    new LambdaQueryWrapper<Warehouse>()
                            .eq(Warehouse::getWarehouseCode, ckbh)
                            .last("LIMIT 1")
            );
            return warehouse != null ? warehouse.getId() : defaultWarehouseId;
        } catch (Exception e) {
            log.warn("[YML仓库解析] 仓库编号查询失败 ckbh={}, 使用默认仓库ID={}", ckbh, defaultWarehouseId);
            return defaultWarehouseId;
        }
    }

    /**
     * 调用云牧联 API 推送单据
     */
    private YmlDocumentResult callYmlPushApi(String syscode, String busicode,
                                              Map<String, Object> datainput,
                                              String srcDocNo, String docType) {
        try {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("linceseid", linceseid);
            body.put("syscode", syscode);
            body.put("busicode", busicode);
            body.put("datainput", datainput);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    apiUrl, HttpMethod.POST, entity,
                    (Class<Map<String, Object>>) (Class<?>) Map.class);
            Map<String, Object> resp = response.getBody();
            if (resp == null) {
                return YmlDocumentResult.fail(srcDocNo, docType, "云牧联返回空响应");
            }

            Object code = resp.get("respon_code");
            Object msg = resp.get("respon_msg");
            boolean success = "0".equals(String.valueOf(code)) || "success".equalsIgnoreCase(String.valueOf(code));
            if (!success) {
                log.warn("[YML推送失败] busicode={} srcDocNo={} code={} msg={}", busicode, srcDocNo, code, msg);
                return YmlDocumentResult.fail(srcDocNo, docType, String.valueOf(msg));
            }

            // 尝试从 dataoutput 中获取云牧联单据号
            String ymlDocNo = null;
            Object dataoutput = resp.get("dataoutput");
            if (dataoutput instanceof Map<?, ?> outMap) {
                Object djbh = outMap.get("djbh");
                if (djbh != null) ymlDocNo = String.valueOf(djbh);
            }
            log.info("[YML推送成功] busicode={} srcDocNo={} ymlDocNo={}", busicode, srcDocNo, ymlDocNo);
            return YmlDocumentResult.ok(srcDocNo, ymlDocNo, docType);

        } catch (Exception e) {
            log.error("[YML推送异常] busicode={} srcDocNo={} error={}", busicode, srcDocNo, e.getMessage(), e);
            return YmlDocumentResult.fail(srcDocNo, docType, "推送异常: " + e.getMessage());
        }
    }

    /**
     * 构建通用单据请求体（主档信息 + 明细行）
     */
    private Map<String, Object> buildDocInput(YmlDocumentRequest req) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("srcdocno", req.getSrcDocNo());
        m.put("jgbh", req.getJgbh());
        m.put("jgmc", req.getJgmc());
        m.put("src_ckbh", req.getSrcCkbh());
        m.put("dest_ckbh", req.getDestCkbh());
        m.put("djrq", req.getDjrq());
        m.put("jsr", req.getJsr());
        m.put("bz", req.getBz());

        if (req.getItems() != null) {
            List<Map<String, Object>> itemList = new ArrayList<>();
            for (YmlDocumentItem item : req.getItems()) {
                Map<String, Object> im = new LinkedHashMap<>();
                im.put("cpbm", item.getCpbm());
                im.put("cpmc", item.getCpmc());
                im.put("gg", item.getGg());
                im.put("dw", item.getDw());
                im.put("sl", item.getSl());
                im.put("dj", item.getDj());
                im.put("je", item.getJe());
                im.put("pch", item.getPch());
                im.put("ckbh", item.getCkbh());
                im.put("ckmc", item.getCkmc());
                im.put("hwbh", item.getHwbh());
                im.put("bz", item.getBz());
                itemList.add(im);
            }
            m.put("items", itemList);
        }
        return m;
    }
}
