package com.platform.module.logistics.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.platform.module.logistics.service.IKdniaoApiService;
import com.platform.module.logistics.vo.LogisticsTrackVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/**
 * 快递鸟API服务实现
 * API文档: https://www.kdniao.com/documents
 *
 * @author system
 * @since 2026-01-26
 */
@Slf4j
@Service
public class KdniaoApiServiceImpl implements IKdniaoApiService {

    /**
     * 快递鸟商户ID（EBusinessID）
     */
    @Value("${kdniao.ebusiness-id:test1234567}")
    private String eBusinessId;

    /**
     * 快递鸟API Key
     */
    @Value("${kdniao.api-key:testkey123456}")
    private String apiKey;

    /**
     * 即时查询接口URL
     */
    @Value("${kdniao.query-url:https://api.kdniao.com/Ebusiness/EbusinessOrderHandle.aspx}")
    private String queryUrl;

    /**
     * 物流跟踪订阅接口URL
     */
    @Value("${kdniao.subscribe-url:https://api.kdniao.com/api/dist}")
    private String subscribeUrl;

    /**
     * 是否启用快递鸟API（默认false，避免无账号时报错）
     */
    @Value("${kdniao.enabled:false}")
    private boolean enabled;

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public LogisticsTrackVO queryTrack(String trackingNo, String companyCode) {
        if (!enabled) {
            log.warn("快递鸟API未启用，返回模拟数据");
            return createMockData(trackingNo, companyCode);
        }

        try {
            // 1. 构建请求参数
            JSONObject requestData = new JSONObject();
            requestData.put("OrderCode", "");
            requestData.put("ShipperCode", companyCode);
            requestData.put("LogisticCode", trackingNo);

            String requestDataStr = requestData.toJSONString();

            // 2. 生成签名
            String dataSign = generateSign(requestDataStr);

            // 3. 构建POST参数
            String postData = "RequestData=" + URLEncoder.encode(requestDataStr, StandardCharsets.UTF_8)
                    + "&EBusinessID=" + eBusinessId
                    + "&RequestType=1002"
                    + "&DataSign=" + URLEncoder.encode(dataSign, StandardCharsets.UTF_8)
                    + "&DataType=2";

            // 4. 发送HTTP请求
            String response = sendPost(queryUrl, postData);

            // 5. 解析响应
            return parseQueryResponse(response, trackingNo, companyCode);

        } catch (Exception e) {
            log.error("查询快递鸟物流失败: {}", e.getMessage(), e);
            return createMockData(trackingNo, companyCode);
        }
    }

    @Override
    public boolean subscribe(String trackingNo, String companyCode) {
        if (!enabled) {
            log.warn("快递鸟API未启用，跳过订阅");
            return false;
        }

        try {
            // 1. 构建请求参数
            JSONObject requestData = new JSONObject();
            requestData.put("OrderCode", "");
            requestData.put("ShipperCode", companyCode);
            requestData.put("LogisticCode", trackingNo);
            requestData.put("CallBack", "http://yourdomain.com/api/logistics/track/callback");

            String requestDataStr = requestData.toJSONString();

            // 2. 生成签名
            String dataSign = generateSign(requestDataStr);

            // 3. 构建POST参数
            String postData = "RequestData=" + URLEncoder.encode(requestDataStr, StandardCharsets.UTF_8)
                    + "&EBusinessID=" + eBusinessId
                    + "&RequestType=1008"
                    + "&DataSign=" + URLEncoder.encode(dataSign, StandardCharsets.UTF_8)
                    + "&DataType=2";

            // 4. 发送HTTP请求
            String response = sendPost(subscribeUrl, postData);

            // 5. 解析响应
            JSONObject result = JSON.parseObject(response);
            boolean success = result.getBooleanValue("Success", false);

            if (success) {
                log.info("订阅物流成功: {}", trackingNo);
            } else {
                log.warn("订阅物流失败: {}", result.getString("Reason"));
            }

            return success;

        } catch (Exception e) {
            log.error("订阅快递鸟物流失败: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public String handleCallback(String requestData) {
        try {
            // 解析推送数据
            JSONObject data = JSON.parseObject(requestData);
            String trackingNo = data.getString("LogisticCode");
            String companyCode = data.getString("ShipperCode");
            String state = data.getString("State");

            log.info("收到快递鸟推送: 单号={}, 公司={}, 状态={}", trackingNo, companyCode, state);

            // TODO: 更新数据库中的物流轨迹

            // 返回成功响应
            JSONObject response = new JSONObject();
            response.put("EBusinessID", eBusinessId);
            response.put("UpdateTime", LocalDateTime.now().format(DATE_TIME_FORMATTER));
            response.put("Success", true);
            response.put("Reason", "");

            return response.toJSONString();

        } catch (Exception e) {
            log.error("处理快递鸟推送失败: {}", e.getMessage(), e);

            // 返回失败响应
            JSONObject response = new JSONObject();
            response.put("EBusinessID", eBusinessId);
            response.put("UpdateTime", LocalDateTime.now().format(DATE_TIME_FORMATTER));
            response.put("Success", false);
            response.put("Reason", e.getMessage());

            return response.toJSONString();
        }
    }

    /**
     * 生成数据签名（MD5加密）
     */
    private String generateSign(String requestData) throws Exception {
        String signStr = requestData + apiKey;
        MessageDigest md5 = MessageDigest.getInstance("MD5");
        byte[] digest = md5.digest(signStr.getBytes(StandardCharsets.UTF_8));

        // 转换为Base64
        return Base64.getEncoder().encodeToString(digest);
    }

    /**
     * 发送POST请求
     */
    private String sendPost(String urlStr, String postData) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setDoInput(true);
        conn.setUseCaches(false);
        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded;charset=utf-8");

        // 发送请求
        try (OutputStreamWriter writer = new OutputStreamWriter(conn.getOutputStream(), StandardCharsets.UTF_8)) {
            writer.write(postData);
            writer.flush();
        }

        // 读取响应
        StringBuilder response = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
        }

        return response.toString();
    }

    /**
     * 解析查询响应
     */
    private LogisticsTrackVO parseQueryResponse(String response, String trackingNo, String companyCode) {
        JSONObject result = JSON.parseObject(response);

        LogisticsTrackVO vo = new LogisticsTrackVO();
        vo.setTrackingNo(trackingNo);
        vo.setCompanyCode(companyCode);

        boolean success = result.getBooleanValue("Success", false);
        if (!success) {
            log.warn("快递鸟查询失败: {}", result.getString("Reason"));
            vo.setLogisticsState("NO_TRACK");
            vo.setLogisticsStateDesc("暂无物流信息");
            return vo;
        }

        // 解析物流状态
        String state = result.getString("State");
        vo.setLogisticsState(convertState(state));
        vo.setLogisticsStateDesc(getStateDesc(state));

        // 解析轨迹列表
        JSONArray traces = result.getJSONArray("Traces");
        if (traces != null && !traces.isEmpty()) {
            List<LogisticsTrackVO.TraceItem> traceList = new ArrayList<>();

            for (int i = 0; i < traces.size(); i++) {
                JSONObject trace = traces.getJSONObject(i);

                LogisticsTrackVO.TraceItem item = new LogisticsTrackVO.TraceItem();
                item.setTraceTime(LocalDateTime.parse(trace.getString("AcceptTime"), DATE_TIME_FORMATTER));
                item.setTraceDesc(trace.getString("AcceptStation"));
                item.setTraceLocation(trace.getString("Location"));
                item.setOperator(trace.getString("Remark"));

                traceList.add(item);
            }

            vo.setTraceList(traceList);
        }

        vo.setLastUpdateTime(LocalDateTime.now());

        return vo;
    }

    /**
     * 转换物流状态
     */
    private String convertState(String kdniaoState) {
        if (kdniaoState == null) return "NO_TRACK";

        switch (kdniaoState) {
            case "0": return "NO_TRACK";    // 无轨迹
            case "1": return "RECEIVED";    // 已揽收
            case "2": return "IN_TRANSIT";  // 在途中
            case "3": return "DELIVERING";  // 派送中
            case "4": return "DELIVERED";   // 已签收
            case "5": return "PROBLEM";     // 问题件
            default: return "NO_TRACK";
        }
    }

    /**
     * 获取状态描述
     */
    private String getStateDesc(String kdniaoState) {
        if (kdniaoState == null) return "暂无物流信息";

        switch (kdniaoState) {
            case "0": return "暂无物流信息";
            case "1": return "已揽收";
            case "2": return "运输中";
            case "3": return "派送中";
            case "4": return "已签收";
            case "5": return "问题件";
            default: return "未知状态";
        }
    }

    /**
     * 创建模拟数据（开发测试用）
     */
    private LogisticsTrackVO createMockData(String trackingNo, String companyCode) {
        LogisticsTrackVO vo = new LogisticsTrackVO();
        vo.setTrackingNo(trackingNo);
        vo.setCompanyCode(companyCode);
        vo.setLogisticsState("IN_TRANSIT");
        vo.setLogisticsStateDesc("运输中");

        List<LogisticsTrackVO.TraceItem> traceList = new ArrayList<>();

        // 模拟轨迹1
        LogisticsTrackVO.TraceItem item1 = new LogisticsTrackVO.TraceItem();
        item1.setTraceTime(LocalDateTime.now().minusHours(24));
        item1.setTraceDesc("【北京市】已揽收");
        item1.setTraceLocation("北京分拨中心");
        item1.setOperator("张三");
        traceList.add(item1);

        // 模拟轨迹2
        LogisticsTrackVO.TraceItem item2 = new LogisticsTrackVO.TraceItem();
        item2.setTraceTime(LocalDateTime.now().minusHours(20));
        item2.setTraceDesc("【北京市】已发出，下一站【天津市】");
        item2.setTraceLocation("北京分拨中心");
        item2.setOperator("李四");
        traceList.add(item2);

        // 模拟轨迹3
        LogisticsTrackVO.TraceItem item3 = new LogisticsTrackVO.TraceItem();
        item3.setTraceTime(LocalDateTime.now().minusHours(16));
        item3.setTraceDesc("【天津市】已到达天津分拨中心");
        item3.setTraceLocation("天津分拨中心");
        item3.setOperator("王五");
        traceList.add(item3);

        // 模拟轨迹4
        LogisticsTrackVO.TraceItem item4 = new LogisticsTrackVO.TraceItem();
        item4.setTraceTime(LocalDateTime.now().minusHours(2));
        item4.setTraceDesc("【天津市】派送中，派送员：赵六，电话：138****5678");
        item4.setTraceLocation("天津XX营业部");
        item4.setOperator("赵六");
        traceList.add(item4);

        vo.setTraceList(traceList);
        vo.setLastUpdateTime(LocalDateTime.now());

        log.info("返回模拟物流数据: 单号={}, 轨迹数量={}", trackingNo, traceList.size());

        return vo;
    }
}
