package com.jscm.yxtyg.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 需求信息实体类
 */
@Data
@TableName("t_requirement")
public class Requirement implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 需求名称（对应数据库 title 字段） */
    @TableField("title")
    private String name;

    /** 需求描述 */
    private String description;

    /** 产品经理ID */
    private Long productManagerId;

    /** 产品经理姓名（冗余） */
    private String productManagerName;

    /** 归属系统（对应数据库 module_name 字段） */
    @TableField("module_name")
    private String systemName;

    /** 优先级：P1-紧急 P2-高 P3-中 P4-低 */
    private String priority;

    /** 需求来源 */
    private String source;

    /** 初核工作量（人天） */
    private BigDecimal initialWorkload;

    /** 初核金额（元） */
    private BigDecimal initialAmount;

    /** 最终核定工作量（人天） */
    private BigDecimal finalWorkload;

    /** 核减工作量（人天），系统自动计算 */
    private BigDecimal reducedWorkload;

    /** 备注 */
    private String remark;

    /** 是否对接：0-未对接 1-已对接 */
    @TableField("is_contact")
    private Integer isContact;

    /** 需求状态：PENDING-待填写 FILLED-已填写 APPROVED-已核定 */
    private String status;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
