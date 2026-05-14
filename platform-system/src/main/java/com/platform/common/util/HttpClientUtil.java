package com.platform.common.util;

import com.alibaba.fastjson2.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * HTTP客户端工具类
 */
@Slf4j
@Component
public class HttpClientUtil {

    private final RestTemplate restTemplate;

    public HttpClientUtil() {
        this.restTemplate = new RestTemplate();
    }

    /**
     * POST请求(JSON格式)
     */
    public String post(String url, Object requestBody) {
        return post(url, requestBody, null);
    }

    /**
     * POST请求(JSON格式,带自定义请求头)
     */
    public String post(String url, Object requestBody, Map<String, String> headers) {
        try {
            HttpHeaders httpHeaders = new HttpHeaders();
            httpHeaders.setContentType(MediaType.APPLICATION_JSON);
            
            // 添加自定义请求头
            if (headers != null && !headers.isEmpty()) {
                headers.forEach(httpHeaders::set);
            }

            String jsonBody = JSON.toJSONString(requestBody);
            HttpEntity<String> entity = new HttpEntity<>(jsonBody, httpHeaders);

            log.info("HTTP POST请求: URL={}, Body={}", url, jsonBody);
            
            ResponseEntity<String> response = restTemplate.exchange(
                url, 
                HttpMethod.POST, 
                entity, 
                String.class
            );

            String responseBody = response.getBody();
            log.info("HTTP POST响应: Status={}, Body={}", response.getStatusCode(), responseBody);
            
            return responseBody;
            
        } catch (Exception e) {
            log.error("HTTP POST请求失败: URL={}, Error={}", url, e.getMessage(), e);
            throw new RuntimeException("HTTP请求失败: " + e.getMessage(), e);
        }
    }

    /**
     * GET请求
     */
    public String get(String url) {
        return get(url, null);
    }

    /**
     * GET请求(带自定义请求头)
     */
    public String get(String url, Map<String, String> headers) {
        try {
            HttpHeaders httpHeaders = new HttpHeaders();
            
            // 添加自定义请求头
            if (headers != null && !headers.isEmpty()) {
                headers.forEach(httpHeaders::set);
            }

            HttpEntity<String> entity = new HttpEntity<>(httpHeaders);

            log.info("HTTP GET请求: URL={}", url);
            
            ResponseEntity<String> response = restTemplate.exchange(
                url, 
                HttpMethod.GET, 
                entity, 
                String.class
            );

            String responseBody = response.getBody();
            log.info("HTTP GET响应: Status={}, Body={}", response.getStatusCode(), responseBody);
            
            return responseBody;
            
        } catch (Exception e) {
            log.error("HTTP GET请求失败: URL={}, Error={}", url, e.getMessage(), e);
            throw new RuntimeException("HTTP请求失败: " + e.getMessage(), e);
        }
    }

    /**
     * PUT请求
     */
    public String put(String url, Object requestBody) {
        return put(url, requestBody, null);
    }

    /**
     * PUT请求(带自定义请求头)
     */
    public String put(String url, Object requestBody, Map<String, String> headers) {
        try {
            HttpHeaders httpHeaders = new HttpHeaders();
            httpHeaders.setContentType(MediaType.APPLICATION_JSON);
            
            if (headers != null && !headers.isEmpty()) {
                headers.forEach(httpHeaders::set);
            }

            String jsonBody = JSON.toJSONString(requestBody);
            HttpEntity<String> entity = new HttpEntity<>(jsonBody, httpHeaders);

            log.info("HTTP PUT请求: URL={}, Body={}", url, jsonBody);
            
            ResponseEntity<String> response = restTemplate.exchange(
                url, 
                HttpMethod.PUT, 
                entity, 
                String.class
            );

            String responseBody = response.getBody();
            log.info("HTTP PUT响应: Status={}, Body={}", response.getStatusCode(), responseBody);
            
            return responseBody;
            
        } catch (Exception e) {
            log.error("HTTP PUT请求失败: URL={}, Error={}", url, e.getMessage(), e);
            throw new RuntimeException("HTTP请求失败: " + e.getMessage(), e);
        }
    }
}
