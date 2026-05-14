package com.platform.module.crm.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 客户拜访记录实体类
 */
@Data
@TableName("customer_visit")
public class CustomerVisit implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 关联客户ID */
    private Long customerId;

    /** 客户编码 */
    private String customerCode;

    /** 客户名称 */
    private String customerName;

    /** 拜访单号 */
    private String visitNo;

    /** 拜访类型: 1-上门拜访 2-电话回访 3-线上沟通 4-展会拜访 */
    private Integer visitType;

    /** 拜访时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime visitTime;

    /** 拜访人(销售人员) */
    private String visitor;

    /** 被拜访联系人 */
    private String contactPerson;

    /** 拜访地点 */
    private String location;

    /** 拜访目的 */
    private String purpose;

    /** 拜访内容/会谈记录 */
    private String content;

    /** 拜访成果 */
    private String outcome;

    /** 后续跟进事项 */
    private String followUp;

    /** 下次拜访时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime nextVisitTime;

    /** 状态: 1-计划中 2-已完成 3-已取消 */
    private Integer status;

    /** 图片URL列表(JSON数组) */
    private String images;

    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;

    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}
