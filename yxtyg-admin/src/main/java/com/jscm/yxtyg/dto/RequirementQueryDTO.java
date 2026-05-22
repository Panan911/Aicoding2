package com.jscm.yxtyg.dto;

import lombok.Data;

/**
 * 需求信息查询DTO
 */
@Data
public class RequirementQueryDTO {

    /** 需求名称（模糊搜索） */
    private String name;

    /** 产品经理ID（精确匹配，用于数据权限过滤） */
    private Long productManagerId;

    /** 归属系统（精确匹配） */
    private String systemName;

    /** 状态（精确匹配） */
    private String status;

    /** 关键词（通用模糊搜索） */
    private String keyword;

    /** 当前页码 */
    private Integer current = 1;

    /** 每页条数 */
    private Integer size = 10;
}
