package com.jscm.yxtyg.dto;

import lombok.Data;

/**
 * 用户查询DTO
 */
@Data
public class UserQueryDTO {

    /** 用户名（模糊搜索） */
    private String username;

    /** 真实姓名（模糊搜索） */
    private String realName;

    /** 角色（精确匹配） */
    private String role;

    /** 状态（精确匹配） */
    private Integer status;

    /** 当前页码 */
    private Integer current = 1;

    /** 每页条数 */
    private Integer size = 10;
}
