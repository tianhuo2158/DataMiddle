package com.platform.module.integration.dto.yml;

import lombok.Data;

/**
 * 云牧联对接响应结果
 */
@Data
public class YmlDocumentResult {

    /** 是否成功 */
    private boolean success;

    /** 云牧联返回的单据号 */
    private String ymlDocNo;

    /** 数据中心单据号 */
    private String srcDocNo;

    /** 单据类型 */
    private String docType;

    /** 消息 */
    private String message;

    /** 原始响应（调试用） */
    private String rawResponse;

    public static YmlDocumentResult ok(String srcDocNo, String ymlDocNo, String docType) {
        YmlDocumentResult r = new YmlDocumentResult();
        r.success = true;
        r.srcDocNo = srcDocNo;
        r.ymlDocNo = ymlDocNo;
        r.docType = docType;
        r.message = "success";
        return r;
    }

    public static YmlDocumentResult fail(String srcDocNo, String docType, String reason) {
        YmlDocumentResult r = new YmlDocumentResult();
        r.success = false;
        r.srcDocNo = srcDocNo;
        r.docType = docType;
        r.message = reason;
        return r;
    }
}
