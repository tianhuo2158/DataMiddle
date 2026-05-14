package com.platform.module.integration.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 工序任务单实体类（云牧联→中台 receiveProcessTask）
 */
@Data
@TableName("tb_process_task")
public class ProcessTask implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 云牧联单据号 */
    private String ymlDocNo;

    /** 中台关联单据号 */
    private String srcDocNo;

    /** 机构编号 */
    private String jgbh;

    /** 机构名称 */
    private String jgmc;

    /** 仓库编号 */
    private String ckbh;

    /** 仓库名称 */
    private String ckmc;

    /** 单据日期 */
    private LocalDate djrq;

    /** 工序名称 */
    private String processName;

    /** 计划日期 */
    private LocalDate taskDate;

    /** 状态：0-待执行 1-执行中 2-已完成 3-已取消 */
    private Integer status;

    /** 备注 */
    private String bz;

    /** 接收时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 逻辑删除 */
    @TableLogic
    private Integer isDeleted;
}
