package com.platform.module.integration.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.platform.module.integration.service.ProductionRelayService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.net.ssl.*;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 生产数据库转发服务实现
 * 使用原生 HttpURLConnection，禁用连接复用，避免 keep-alive 导致的 EOF 问题
 */
@Slf4j
@Service
public class ProductionRelayServiceImpl implements ProductionRelayService {

    @Value("${production.relay.url:http://192.168.50.16:9090}")
    private String relayUrl;

    @Value("${production.relay.token:relay_token_2026}")
    private String relayToken;

    @Value("${production.relay.timeout:30000}")
    private int timeout;

    static {
        // 全局禁用 HTTP keep-alive 连接复用，彻底避免 EOF 问题
        System.setProperty("http.keepAlive", "false");
        System.setProperty("http.maxConnections", "0");
    }

    /**
     * 执行 GET 请求
     */
    private String doGet(String urlStr) throws IOException {
        HttpURLConnection conn = openConnection(urlStr);
        conn.setRequestMethod("GET");
        return readResponse(conn);
    }

    /**
     * 执行 GET 请求（带 query 参数）
     */
    private String doGetWithParam(String urlStr, String paramName, String paramValue) throws IOException {
        String fullUrl = urlStr + "?" + paramName + "=" + encode(paramValue);
        return doGet(fullUrl);
    }

    /**
     * 执行 POST 请求（JSON body）
     */
    private String doPost(String urlStr, Object bodyObj) throws IOException {
        HttpURLConnection conn = openConnection(urlStr);
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/json;charset=UTF-8");

        byte[] bodyBytes = JSON.toJSONString(bodyObj).getBytes(StandardCharsets.UTF_8);
        conn.setRequestProperty("Content-Length", String.valueOf(bodyBytes.length));
        try (OutputStream os = conn.getOutputStream()) {
            os.write(bodyBytes);
            os.flush();
        }
        return readResponse(conn);
    }

    /**
     * 创建 HttpURLConnection，统一设置公共参数
     */
    private HttpURLConnection openConnection(String urlStr) throws IOException {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        // 关闭连接复用
        conn.setRequestProperty("Connection", "close");
        conn.setRequestProperty("X-Relay-Token", relayToken);
        conn.setRequestProperty("Accept", "application/json");
        conn.setUseCaches(false);
        conn.setConnectTimeout(timeout);
        conn.setReadTimeout(timeout);

        // 如果是 HTTPS，信任所有证书
        if (conn instanceof HttpsURLConnection) {
            HttpsURLConnection https = (HttpsURLConnection) conn;
            https.setSSLSocketFactory(buildTrustAllSslFactory());
            https.setHostnameVerifier((h, s) -> true);
        }
        return conn;
    }

    /**
     * 读取响应体
     */
    private String readResponse(HttpURLConnection conn) throws IOException {
        int code = conn.getResponseCode();
        InputStream is = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();
        if (is == null) return "";
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
            return sb.toString();
        } finally {
            conn.disconnect();
        }
    }

    /**
     * URL 编码
     */
    private String encode(String s) {
        try {
            return java.net.URLEncoder.encode(s, "UTF-8");
        } catch (Exception e) {
            return s;
        }
    }

    /**
     * 构建信任所有证书的 SSLSocketFactory
     */
    private SSLSocketFactory buildTrustAllSslFactory() {
        try {
            TrustManager[] trustAll = new TrustManager[]{
                new X509TrustManager() {
                    public void checkClientTrusted(X509Certificate[] chain, String authType) {}
                    public void checkServerTrusted(X509Certificate[] chain, String authType) {}
                    public X509Certificate[] getAcceptedIssuers() { return new X509Certificate[0]; }
                }
            };
            SSLContext sc = SSLContext.getInstance("TLS");
            sc.init(null, trustAll, new SecureRandom());
            return sc.getSocketFactory();
        } catch (Exception e) {
            log.warn("构建TrustAll SSLSocketFactory失败: {}", e.getMessage());
            return null;
        }
    }

    // ==================== 连通性测试 ====================
    @Override
    public JSONObject ping() {
        try {
            String body = doGet(relayUrl + "/relay/ping");
            return JSON.parseObject(body);
        } catch (Exception e) {
            log.error("生产库转发服务ping失败: {}", e.getMessage());
            return errorResult("连接转发服务失败: " + e.getMessage());
        }
    }

    // ==================== 获取所有表名 ====================
    @Override
    public JSONObject getTables() {
        return getTables(null);
    }

    @Override
    public JSONObject getTables(String db) {
        try {
            String url = relayUrl + "/relay/tables";
            String body = (db != null && !db.isBlank())
                    ? doGetWithParam(url, "db", db)
                    : doGet(url);
            return JSON.parseObject(body);
        } catch (Exception e) {
            log.error("获取生产库表名失败: {}", e.getMessage());
            return errorResult("获取表名失败: " + e.getMessage());
        }
    }

    // ==================== 获取表字段结构 ====================
    @Override
    public JSONObject getColumns(String tableName) {
        try {
            String body = doGet(relayUrl + "/relay/columns/" + tableName);
            return JSON.parseObject(body);
        } catch (Exception e) {
            log.error("获取表字段结构失败, table={}: {}", tableName, e.getMessage());
            return errorResult("获取字段结构失败: " + e.getMessage());
        }
    }

    // ==================== 自定义SQL查询 ====================
    @Override
    public JSONObject query(String sql, List<Object> params, int page, int pageSize) {
        return query(sql, params, page, pageSize, null);
    }

    @Override
    public JSONObject query(String sql, List<Object> params, int page, int pageSize, String db) {
        try {
            Map<String, Object> reqBody = new HashMap<>();
            reqBody.put("sql", sql);
            reqBody.put("params", params != null ? params : List.of());
            reqBody.put("page", page);
            reqBody.put("pageSize", pageSize);
            if (db != null && !db.isBlank()) reqBody.put("db", db);

            String body = doPost(relayUrl + "/relay/query", reqBody);
            return JSON.parseObject(body);
        } catch (Exception e) {
            log.error("生产库查询失败, sql={}: {}", sql, e.getMessage());
            return errorResult("查询失败: " + e.getMessage());
        }
    }

    // ==================== 增量数据拉取 ====================
    @Override
    public JSONObject incremental(String table, String timeField, String lastSyncTime,
                                  List<String> fields, int pageSize) {
        try {
            Map<String, Object> reqBody = new HashMap<>();
            reqBody.put("table", table);
            reqBody.put("timeField", timeField);
            reqBody.put("lastSyncTime", lastSyncTime);
            reqBody.put("fields", fields != null ? fields : List.of());
            reqBody.put("pageSize", pageSize > 0 ? pageSize : 500);

            log.info("增量拉取: table={}, timeField={}, lastSyncTime={}", table, timeField, lastSyncTime);
            String body = doPost(relayUrl + "/relay/incremental", reqBody);
            JSONObject result = JSON.parseObject(body);
            if (result != null && result.getIntValue("code") == 200) {
                log.info("增量拉取完成: table={}, 本次条数={}, latestTime={}",
                        table, result.getIntValue("total"), result.getString("latestTime"));
            }
            return result;
        } catch (Exception e) {
            log.error("增量数据拉取失败, table={}: {}", table, e.getMessage());
            return errorResult("增量拉取失败: " + e.getMessage());
        }
    }

    // ==================== 私有方法 ====================
    private JSONObject errorResult(String msg) {
        JSONObject result = new JSONObject();
        result.put("code", 500);
        result.put("msg", msg);
        return result;
    }
}
