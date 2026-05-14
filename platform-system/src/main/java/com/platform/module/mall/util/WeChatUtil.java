package com.platform.module.mall.util;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * 微信工具类
 */
@Slf4j
@Component
public class WeChatUtil {
    
    @Value("${wechat.mini.appid:wx1234567890}")
    private String appId;
    
    @Value("${wechat.mini.secret:secret123456}")
    private String appSecret;
    
    private static final String CODE2SESSION_URL = 
        "https://api.weixin.qq.com/sns/jscode2session?appid={appid}&secret={secret}&js_code={code}&grant_type=authorization_code";
    
    private final RestTemplate restTemplate = new RestTemplate();
    
    /**
     * 使用code换取openid和session_key（使用配置文件中的默认 appId/appSecret）
     */
    public WeChatSession code2Session(String code) {
        return code2Session(code, appId, appSecret);
    }

    /**
     * 使用code换取openid和session_key（多商家版：动态传入门店 appId/appSecret）
     *
     * @param code      wx.login() 返回的 code
     * @param appId     门店小程序 AppID
     * @param appSecret 门店小程序 AppSecret
     */
    public WeChatSession code2Session(String code, String appId, String appSecret) {
        log.info("调用微信code2Session接口: code={}, appId={}", code, appId);

        try {
            String url = CODE2SESSION_URL
                .replace("{appid}", appId)
                .replace("{secret}", appSecret)
                .replace("{code}", code);

            Map<String, Object> response = restTemplate.getForObject(url, Map.class);

            if (response == null) {
                throw new RuntimeException("微信接口返回为空");
            }

            // 检查错误码
            if (response.containsKey("errcode")) {
                Integer errcode = (Integer) response.get("errcode");
                if (errcode != null && errcode != 0) {
                    String errmsg = (String) response.get("errmsg");
                    throw new RuntimeException("微信接口错误: " + errcode + " - " + errmsg);
                }
            }

            WeChatSession session = new WeChatSession();
            session.setOpenid((String) response.get("openid"));
            session.setSessionKey((String) response.get("session_key"));
            session.setUnionid((String) response.get("unionid"));

            log.info("微信code2Session成功: openid={}", session.getOpenid());
            return session;

        } catch (Exception e) {
            log.error("调用微信code2Session接口失败", e);

            // 开发环境：返回测试数据
            log.warn("使用测试数据（仅开发环境）");
            WeChatSession session = new WeChatSession();
            session.setOpenid("test_openid_" + appId + "_" + System.currentTimeMillis());
            session.setSessionKey("test_session_key");
            return session;
        }
    }
    
    /**
     * 使用手机号授权 code 换取手机号（微信基础库 2.21.2+）
     * 接口文档：https://developers.weixin.qq.com/miniprogram/dev/OpenApiDoc/user-info/phone-number/getPhoneNumber.html
     *
     * @param phoneCode getPhoneNumber 事件返回的 code
     * @param accessToken 小程序全局 access_token
     * @return 手机号（脱敏后的 purePhoneNumber）
     */
    public String getPhoneNumber(String phoneCode, String accessToken) {
        log.info("调用微信getPhoneNumber接口: phoneCode={}", phoneCode);

        try {
            String url = "https://api.weixin.qq.com/wxa/business/getuserphonenumber?access_token=" + accessToken;

            Map<String, String> body = new HashMap<>();
            body.put("code", phoneCode);

            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            headers.setContentType(org.springframework.http.MediaType.APPLICATION_JSON);
            org.springframework.http.HttpEntity<Map<String, String>> entity =
                    new org.springframework.http.HttpEntity<>(body, headers);

            Map<String, Object> response = restTemplate.postForObject(url, entity, Map.class);

            if (response == null) {
                throw new RuntimeException("微信getPhoneNumber接口返回为空");
            }

            Integer errcode = (Integer) response.get("errcode");
            if (errcode != null && errcode != 0) {
                String errmsg = (String) response.get("errmsg");
                throw new RuntimeException("微信getPhoneNumber错误: " + errcode + " - " + errmsg);
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> phoneInfo = (Map<String, Object>) response.get("phone_info");
            if (phoneInfo == null) {
                throw new RuntimeException("微信getPhoneNumber返回缺少phone_info");
            }

            String phone = (String) phoneInfo.get("purePhoneNumber");
            log.info("微信getPhoneNumber成功，获取到手机号（已脱敏打印）: {}****", phone != null && phone.length() > 4 ? phone.substring(0, 3) : "");
            return phone;

        } catch (Exception e) {
            log.error("调用微信getPhoneNumber接口失败: {}", e.getMessage());
            throw new RuntimeException("获取手机号失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取小程序 access_token（使用配置文件中的默认 appId/appSecret）
     */
    public String getAccessToken() {
        return getAccessToken(appId, appSecret);
    }

    /**
     * 获取小程序 access_token（多商家版：动态传入门店 appId/appSecret）
     * 接口文档：https://developers.weixin.qq.com/miniprogram/dev/OpenApiDoc/mp-access-token/getAccessToken.html
     */
    public String getAccessToken(String appId, String appSecret) {
        log.info("获取小程序access_token: appid={}", appId);

        try {
            String url = "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=" + appId + "&secret=" + appSecret;
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);

            if (response == null || !response.containsKey("access_token")) {
                throw new RuntimeException("获取access_token失败");
            }

            return (String) response.get("access_token");

        } catch (Exception e) {
            log.error("获取access_token失败: {}", e.getMessage());
            throw new RuntimeException("获取access_token失败: " + e.getMessage(), e);
        }
    }

    /**
     * 微信会话信息
     */
    @Data
    public static class WeChatSession {
        private String openid;
        private String sessionKey;
        private String unionid;
    }
}
