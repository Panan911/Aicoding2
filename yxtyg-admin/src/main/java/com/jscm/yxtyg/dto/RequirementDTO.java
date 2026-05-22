package com.jscm.yxtyg.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 需求信息新增/修改DTO
 */
@Data
public class RequirementDTO {

    /** 主键ID（修改时必填） */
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
}
