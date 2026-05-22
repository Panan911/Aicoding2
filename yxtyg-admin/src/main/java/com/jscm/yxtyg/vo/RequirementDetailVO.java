package com.jscm.yxtyg.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 需求信息详情VO
 */
@Data
public class RequirementDetailVO {

    /** 主键ID */
    private Long id;

    /** 需求名称 */
    private String name;

    /** 需求描述 */
    private String description;

    /** 产品经理ID */
    private Long productManagerId;

    /** 产品经理姓名 */
    private String productManagerName;

    /** 归属系统 */
    private String systemName;

    /** 初核工作量（人天） */
    private BigDecimal initialWorkload;

    /** 初核金额（元） */
    private BigDecimal initialAmount;

    /** 最终核定工作量（人天） */
    private BigDecimal finalWorkload;

    /** 核减工作量（人天） */
    private BigDecimal reducedWorkload;

    /** 需求状态 */
    private String status;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
