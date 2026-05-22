package com.jscm.yxtyg.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 催办记录实体类
 */
@Data
@TableName("t_urge_record")
public class UrgeRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 需求ID */
    private Long requirementId;

    /** 催办人ID（对应数据库 urger_id） */
    @TableField("urger_id")
    private Long operatorId;

    /** 催办人姓名（对应数据库 urger_name） */
    @TableField("urger_name")
    private String operatorName;

    /** 催办备注（对应数据库 urge_remark） */
    @TableField("urge_remark")
    private String content;

    /** 创建时间 */
    private LocalDateTime createTime;
}
