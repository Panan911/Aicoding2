package com.jscm.yxtyg.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jscm.yxtyg.common.PageResult;
import com.jscm.yxtyg.dto.RequirementDTO;
import com.jscm.yxtyg.dto.RequirementQueryDTO;
import com.jscm.yxtyg.entity.Requirement;
import com.jscm.yxtyg.vo.RequirementDetailVO;
import com.jscm.yxtyg.vo.RequirementListVO;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 需求信息服务接口
 */
public interface RequirementService extends IService<Requirement> {

    /**
     * 分页查询需求列表
     */
    PageResult<RequirementListVO> queryPage(RequirementQueryDTO queryDTO);

    /**
     * 获取需求详情
     */
    RequirementDetailVO getDetail(Long id);

    /**
     * 导入需求Excel
     */
    Map<String, Object> importExcel(MultipartFile file);

    /**
     * 新增需求
     */
    void addRequirement(RequirementDTO dto);

    /**
     * 更新需求
     */
    void updateRequirement(RequirementDTO dto);

    /**
     * 删除需求
     */
    void deleteRequirement(Long id);

    /**
     * 批量删除需求
     */
    void batchDeleteRequirements(List<Long> ids);

    /**
     * 填写最终核定工作量
     *
     * @param id 需求ID
     * @param finalWorkload 最终核定工作量
     */
    void fillFinalWorkload(Long id, BigDecimal finalWorkload);

    /**
     * 提交审核（状态改为"已填写"）
     */
    void submitReview(Long id);

    /**
     * 核定（状态改为"已核定"）
     */
    void approveRequirement(Long id);

    /**
     * 下载导入模板
     */
    void downloadTemplate(HttpServletResponse response);
}
