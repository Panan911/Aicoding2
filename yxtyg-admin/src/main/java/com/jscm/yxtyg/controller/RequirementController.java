package com.jscm.yxtyg.controller;

import com.jscm.yxtyg.common.PageResult;
import com.jscm.yxtyg.common.Result;
import com.jscm.yxtyg.dto.RequirementDTO;
import com.jscm.yxtyg.dto.RequirementQueryDTO;
import com.jscm.yxtyg.service.RequirementService;
import com.jscm.yxtyg.vo.RequirementDetailVO;
import com.jscm.yxtyg.vo.RequirementListVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 需求信息控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/requirement")
public class RequirementController {

    @Autowired
    private RequirementService requirementService;

    /**
     * 分页查询需求列表
     * 产品经理只能看到自己的需求，开发管理员和系统管理员可以看到全部
     */
    @GetMapping("/list")
    public Result<PageResult<RequirementListVO>> list(RequirementQueryDTO queryDTO,
                                                       @RequestHeader("X-User-Id") Long userId,
                                                       @RequestHeader("X-User-Role") String userRole) {
        log.info("收到查询需求列表请求，条件：{}，用户ID：{}，角色：{}", queryDTO, userId, userRole);

        // 产品经理只能看到自己的需求
        if ("PRODUCT_MANAGER".equals(userRole)) {
            queryDTO.setProductManagerId(userId);
        }

        PageResult<RequirementListVO> result = requirementService.queryPage(queryDTO);
        return Result.success(result);
    }

    /**
     * 获取需求详情
     */
    @GetMapping("/detail/{id}")
    public Result<RequirementDetailVO> detail(@PathVariable Long id) {
        log.info("收到获取需求详情请求，ID：{}", id);
        RequirementDetailVO detail = requirementService.getDetail(id);
        return Result.success(detail);
    }

    /**
     * 导入需求Excel
     */
    @PostMapping("/import")
    public Result<Map<String, Object>> importExcel(@RequestParam("file") MultipartFile file) {
        log.info("收到导入需求Excel请求，文件名：{}", file.getOriginalFilename());
        Map<String, Object> result = requirementService.importExcel(file);
        if (Boolean.FALSE.equals(result.get("success"))) {
            return Result.error((String) result.get("message"));
        }
        return Result.success(result);
    }

    /**
     * 新增需求
     */
    @PostMapping("/add")
    public Result<Void> add(@RequestBody RequirementDTO dto) {
        log.info("收到新增需求请求：{}", dto.getName());
        requirementService.addRequirement(dto);
        return Result.success();
    }

    /**
     * 更新需求
     */
    @PutMapping("/update")
    public Result<Void> update(@RequestBody RequirementDTO dto) {
        log.info("收到更新需求请求，ID：{}", dto.getId());
        requirementService.updateRequirement(dto);
        return Result.success();
    }

    /**
     * 删除需求
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        log.info("收到删除需求请求，ID：{}", id);
        requirementService.deleteRequirement(id);
        return Result.success();
    }

    /**
     * 批量删除需求
     */
    @PostMapping("/batchDelete")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        log.info("收到批量删除需求请求，共{}条", ids.size());
        requirementService.batchDeleteRequirements(ids);
        return Result.success();
    }

    /**
     * 填写最终核定工作量
     */
    @PutMapping("/fillWorkload/{id}")
    public Result<Void> fillWorkload(@PathVariable Long id, @RequestParam BigDecimal finalWorkload) {
        log.info("收到填写最终核定工作量请求，需求ID：{}，工作量：{}", id, finalWorkload);
        requirementService.fillFinalWorkload(id, finalWorkload);
        return Result.success();
    }

    /**
     * 提交审核
     */
    @PutMapping("/submitReview/{id}")
    public Result<Void> submitReview(@PathVariable Long id) {
        log.info("收到提交审核请求，需求ID：{}", id);
        requirementService.submitReview(id);
        return Result.success();
    }

    /**
     * 核定
     */
    @PutMapping("/approve/{id}")
    public Result<Void> approve(@PathVariable Long id) {
        log.info("收到核定请求，需求ID：{}", id);
        requirementService.approveRequirement(id);
        return Result.success();
    }

    /**
     * 下载导入模板
     */
    @GetMapping("/template")
    public void downloadTemplate(HttpServletResponse response) {
        log.info("收到下载需求导入模板请求");
        requirementService.downloadTemplate(response);
    }
}
