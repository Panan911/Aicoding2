package com.jscm.yxtyg.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jscm.yxtyg.common.PageResult;
import com.jscm.yxtyg.entity.Requirement;
import com.jscm.yxtyg.entity.UrgeRecord;
import com.jscm.yxtyg.exception.BusinessException;
import com.jscm.yxtyg.mapper.UrgeRecordMapper;
import com.jscm.yxtyg.service.RequirementService;
import com.jscm.yxtyg.service.UrgeRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 催办记录服务实现类
 */
@Slf4j
@Service
public class UrgeRecordServiceImpl extends ServiceImpl<UrgeRecordMapper, UrgeRecord> implements UrgeRecordService {

    @Autowired
    private RequirementService requirementService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void urge(Long requirementId, Long operatorId, String operatorName, String content) {
        log.info("催办操作，需求ID：{}，催办人：{}，内容：{}", requirementId, operatorName, content);

        // 检查需求是否存在
        Requirement requirement = requirementService.getById(requirementId);
        if (requirement == null) {
            throw new BusinessException(400, "需求不存在");
        }

        // 只有"待填写"状态的需求可以催办
        if (!"PENDING".equals(requirement.getStatus())) {
            throw new BusinessException(400, "当前需求状态不允许催办");
        }

        // 创建催办记录
        UrgeRecord record = new UrgeRecord();
        record.setRequirementId(requirementId);
        record.setOperatorId(operatorId);
        record.setOperatorName(operatorName);
        record.setContent(content);
        record.setCreateTime(LocalDateTime.now());

        this.save(record);
        log.info("催办记录已保存，记录ID：{}", record.getId());
    }

    @Override
    public PageResult<UrgeRecord> queryPage(Long requirementId, int current, int size) {
        log.debug("查询催办记录，需求ID：{}", requirementId);

        LambdaQueryWrapper<UrgeRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UrgeRecord::getRequirementId, requirementId);
        wrapper.orderByDesc(UrgeRecord::getCreateTime);

        Page<UrgeRecord> page = new Page<>(current, size);
        Page<UrgeRecord> result = this.page(page, wrapper);

        return PageResult.of(result);
    }
}
