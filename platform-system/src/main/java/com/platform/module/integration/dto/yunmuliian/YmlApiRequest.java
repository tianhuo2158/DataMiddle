package com.platform.module.integration.dto.yunmuliian;

import com.alibaba.fastjson2.annotation.JSONField;
import lombok.Builder;
import lombok.Data;

/**
 * 云牧联接口请求报文
 * 所有接口统一使用此格式，通过 busicode 区分不同业务
 */
@Data
@Builder
public class YmlApiRequest {

    /** 交易流水号（唯一，用于追踪） */
    @JSONField(name = "tranno")
    private String tranno;

    /** 交易日期 YYYY-MM-DD HH:MM:SS */
    @JSONField(name = "trantime")
    private String trantime;

    /** 请求方系统代码 */
    @JSONField(name = "callerid")
    private String callerid;

    /** 登录成功后返回的 linceseid（首次登录传 "init"） */
    @JSONField(name = "linceseid")
    private String linceseid;

    /** 接口版本号，如 "V1.0" */
    @JSONField(name = "apiversion")
    private String apiversion;

    /** 操作类型：1-APP；2-小程序；3-其他 */
    @JSONField(name = "opter_type")
    private String opter_type;

    /** 操作员代码（ERP用户账号） */
    @JSONField(name = "opter_code")
    private String opter_code;

    /** 操作员姓名 */
    @JSONField(name = "opter_name")
    private String opter_name;

    /** 组织机构代码 */
    @JSONField(name = "organcode")
    private String organcode;

    /** 子系统编号：SJWH/CGGL/XSGL/CCGL 等 */
    @JSONField(name = "syscode")
    private String syscode;

    /** 交易接口编号，如 "0001_2"、"1007"、"D012_0" 等 */
    @JSONField(name = "busicode")
    private String busicode;

    /** 交易输入（JSON 对象或数组） */
    @JSONField(name = "datainput")
    private Object datainput;
}
