package com.jscm.yxtyg.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户信息VO（不包含密码）
 */
@Data
public class UserVO {

    /** 主键ID */
    private Long id;

    /** 用户名 */
    private String username;

    /** 真实姓名 */
    private String realName;

    /** 角色 */
    private String role;

    /** 手机号 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 状态 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
