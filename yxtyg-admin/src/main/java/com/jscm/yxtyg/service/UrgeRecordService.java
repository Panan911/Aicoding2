package com.jscm.yxtyg.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jscm.yxtyg.common.PageResult;
import com.jscm.yxtyg.entity.UrgeRecord;

/**
 * 催办记录服务接口
 */
public interface UrgeRecordService extends IService<UrgeRecord> {

    /**
     * 执行催办操作
     *
     * @param requirementId 需求ID
     * @param operatorId 催办人ID
     * @param operatorName 催办人姓名
     * @param content 催办内容
     */
    void urge(Long requirementId, Long operatorId, String operatorName, String content);

    /**
     * 查询某个需求的催办记录
     */
    PageResult<UrgeRecord> queryPage(Long requirementId, int current, int size);
}
