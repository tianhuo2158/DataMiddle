package com.platform.module.integration.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.platform.common.exception.BusinessException;
import com.platform.module.integration.dto.yunmuliian.YmlApiRequest;
import com.platform.module.integration.dto.yunmuliian.YmlApiResponse;
import com.platform.module.integration.service.YmlIntegrationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 云牧联ERP接口服务实现
 * <p>
 * 接口文档: 云牧联数据中心接口文档v2.0
 * 服务地址: http://192.168.3.128:8021/apiintf
 * 认证方式: 先调用 0001_2 登录获取 linceseid，后续接口携带此 linceseid
 */
@Slf4j
@Service
public class YmlIntegrationServiceImpl implements YmlIntegrationService {

    /** 云牧联接口地址 */
    @Value("${yml.api.url:http://192.168.3.128:8021/apiintf}")
    private String apiUrl;

    /** 云牧联ERP账号 */
    @Value("${yml.api.username:admin}")
    private String username;

    /** 云牧联ERP密码 */
    @Value("${yml.api.password:}")
    private String password;

    /** 请求方系统代码（由云牧联分配） */
    @Value("${yml.api.caller-id:platform}")
    private String callerId;

    /** 默认组织机构代码 */
    @Value("${yml.api.organ-code:00}")
    private String organCode;

    /** 操作员账号（ERP中配置的接口账号） */
    @Value("${yml.api.opter-code:admin}")
    private String opterCode;

    /** 操作员姓名 */
    @Value("${yml.api.opter-name:供应链平台}")
    private String opterName;

    private final RestTemplate restTemplate = new RestTemplate();
    private final AtomicLong seqNo = new AtomicLong(1);

    /** 缓存 linceseid（当天有效） */
    private volatile String linceseid = "init";
    private volatile String linceseidDate = "";

    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // ===================== 认证 =====================

    @Override
    public String login(String yhbh, String mm) {
        Map<String, Object> input = new HashMap<>();
        input.put("yhbh", yhbh);
        input.put("mm", mm);

        YmlApiResponse resp = doCall("SJWH", "0001_2", input);
        if (!resp.isSuccess()) {
            throw new BusinessException("云牧联登录失败: " + resp.getRespon_msg());
        }

        // 解析返回的 linceseid
        Object output = resp.getDataoutput();
        if (output instanceof JSONObject) {
            String newLinceseid = ((JSONObject) output).getString("linceseid");
            if (newLinceseid != null && !newLinceseid.isEmpty()) {
                this.linceseid = newLinceseid;
                this.linceseidDate = LocalDateTime.now().format(DATE_FMT);
                log.info("云牧联登录成功，linceseid={}", newLinceseid);
                return newLinceseid;
            }
        }
        throw new BusinessException("云牧联登录响应中未找到 linceseid");
    }

    /**
     * 自动刷新 linceseid（每天重新登录）
     */
    private String getValidLinceseid() {
        String today = LocalDateTime.now().format(DATE_FMT);
        if (!today.equals(linceseidDate) || "init".equals(linceseid)) {
            if (!password.isEmpty()) {
                try {
                    login(username, password);
                } catch (Exception e) {
                    log.warn("云牧联自动登录失败: {}", e.getMessage());
                }
            }
        }
        return linceseid;
    }

    // ===================== 数据字典 =====================

    @Override
    public YmlApiResponse getOrgInfo() {
        return call("SJWH", "1000", new HashMap<>());
    }

    @Override
    public YmlApiResponse getWarehouseList() {
        return call("SJWH", "1005", new HashMap<>());
    }

    @Override
    public YmlApiResponse getProductList(Map<String, Object> params) {
        return call("SJWH", "1007", params != null ? params : new HashMap<>());
    }

    @Override
    public YmlApiResponse getCustomerSupplierList(Map<String, Object> params) {
        return call("SJWH", "1020", params != null ? params : new HashMap<>());
    }

    @Override
    public YmlApiResponse getProductCategory() {
        return call("SJWH", "1010", new HashMap<>());
    }

    @Override
    public YmlApiResponse getUnitList() {
        return call("SJWH", "1013", new HashMap<>());
    }

    // ===================== 采购管理 =====================

    @Override
    public YmlApiResponse getPurchaseInboundList(Map<String, Object> params) {
        return call("CGGL", "D012_0", params != null ? params : new HashMap<>());
    }

    @Override
    public YmlApiResponse getPurchaseInboundDetail(String djbh) {
        Map<String, Object> input = new HashMap<>();
        input.put("djbh", djbh);
        return call("CGGL", "D012_1", input);
    }

    @Override
    public YmlApiResponse getPurchaseOrderList(Map<String, Object> params) {
        return call("CGGL", "D011_0", params != null ? params : new HashMap<>());
    }

    // ===================== 销售管理 =====================

    @Override
    public YmlApiResponse getSalesOrderList(Map<String, Object> params) {
        return call("XSGL", "F002_0", params != null ? params : new HashMap<>());
    }

    @Override
    public YmlApiResponse getSalesOrderDetail(String djbh) {
        Map<String, Object> input = new HashMap<>();
        input.put("djbh", djbh);
        return call("XSGL", "F002_1", input);
    }

    @Override
    public YmlApiResponse getSalesDeliveryList(Map<String, Object> params) {
        return call("CCGL", "G013_0", params != null ? params : new HashMap<>());
    }

    @Override
    public YmlApiResponse saveSalesDelivery(Map<String, Object> orderData) {
        return call("CCGL", "G013_4", orderData);
    }

    // ===================== 通用调用 =====================

    @Override
    public YmlApiResponse call(String syscode, String busicode, Object datainput) {
        return doCall(syscode, busicode, datainput);
    }

    /**
     * 核心调用方法
     */
    private YmlApiResponse doCall(String syscode, String busicode, Object datainput) {
        String now = LocalDateTime.now().format(DT_FMT);
        String tranno = "P" + System.currentTimeMillis() + seqNo.getAndIncrement();

        YmlApiRequest request = YmlApiRequest.builder()
                .tranno(tranno)
                .trantime(now)
                .callerid(callerId)
                .linceseid("0001_2".equals(busicode) ? "init" : getValidLinceseid())
                .apiversion("V1.0")
                .opter_type("3")
                .opter_code(opterCode)
                .opter_name(opterName)
                .organcode(organCode)
                .syscode(syscode)
                .busicode(busicode)
                .datainput(datainput)
                .build();

        String requestJson = JSON.toJSONString(request);
        log.info("云牧联接口请求 [{}] -> {}", busicode, requestJson.length() > 500 ? requestJson.substring(0, 500) + "..." : requestJson);

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(requestJson, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    apiUrl, HttpMethod.POST, entity, String.class);

            String responseBody = response.getBody();
            log.info("云牧联接口响应 [{}] <- {}", busicode,
                    responseBody != null && responseBody.length() > 500
                            ? responseBody.substring(0, 500) + "..." : responseBody);

            if (responseBody == null || responseBody.isBlank()) {
                log.warn("云牧联接口 [{}] 返回空响应", busicode);
                YmlApiResponse empty = new YmlApiResponse();
                empty.setRespon_code("-1");
                empty.setRespon_msg("接口返回空响应，请确认账号密码和接口参数是否正确");
                return empty;
            }

            // 尝试解析 JSON 响应
            if (responseBody.trim().startsWith("{")) {
                return JSON.parseObject(responseBody, YmlApiResponse.class);
            }

            // 非JSON响应（如HTML），可能是服务端处理异常
            log.warn("云牧联接口 [{}] 返回非JSON响应: {}", busicode, responseBody);
            YmlApiResponse err = new YmlApiResponse();
            err.setRespon_code("-9");
            err.setRespon_msg("接口服务返回异常: " + responseBody.substring(0, Math.min(200, responseBody.length())));
            return err;

        } catch (Exception e) {
            log.error("云牧联接口 [{}] 调用异常: {}", busicode, e.getMessage(), e);
            YmlApiResponse err = new YmlApiResponse();
            err.setRespon_code("-9");
            err.setRespon_msg("接口调用异常: " + e.getMessage());
            return err;
        }
    }
}
