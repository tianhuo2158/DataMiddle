package com.platform.module.integration.dto.yunmuliian;

import com.alibaba.fastjson2.annotation.JSONField;
import lombok.Data;

/**
 * 云牧联接口响应报文
 */
@Data
public class YmlApiResponse {

    /** 交易状态码：0=成功；-1=业务异常；-9=系统异常 */
    @JSONField(name = "respon_code")
    private String respon_code;

    /** 接收方报文ID */
    @JSONField(name = "respon_msgid")
    private String respon_msgid;

    /** 接收报文时间 */
    @JSONField(name = "recieve_time")
    private String recieve_time;

    /** 响应报文时间 */
    @JSONField(name = "respond_time")
    private String respond_time;

    /** 返回信息（成功/错误描述） */
    @JSONField(name = "respon_msg")
    private String respon_msg;

    /** 交易输出数据（JSON 对象或数组） */
    @JSONField(name = "dataoutput")
    private Object dataoutput;

    public boolean isSuccess() {
        return "0".equals(respon_code);
    }
}
