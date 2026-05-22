package com.jscm.yxtyg.service.impl;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jscm.yxtyg.common.PageResult;
import com.jscm.yxtyg.dto.RequirementDTO;
import com.jscm.yxtyg.dto.RequirementExcelDTO;
import com.jscm.yxtyg.dto.RequirementQueryDTO;
import com.jscm.yxtyg.entity.Requirement;
import com.jscm.yxtyg.exception.BusinessException;
import com.jscm.yxtyg.mapper.RequirementMapper;
import com.jscm.yxtyg.service.RequirementService;
import com.jscm.yxtyg.vo.RequirementDetailVO;
import com.jscm.yxtyg.vo.RequirementListVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 需求信息服务实现类
 */
@Slf4j
@Service
public class RequirementServiceImpl extends ServiceImpl<RequirementMapper, Requirement> implements RequirementService {

    @Override
    public PageResult<RequirementListVO> queryPage(RequirementQueryDTO queryDTO) {
        log.debug("查询需求列表，条件：{}", queryDTO);

        LambdaQueryWrapper<Requirement> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(queryDTO.getName())) {
            wrapper.like(Requirement::getName, queryDTO.getName());
        }
        if (queryDTO.getProductManagerId() != null) {
            wrapper.eq(Requirement::getProductManagerId, queryDTO.getProductManagerId());
        }
        if (StringUtils.hasText(queryDTO.getSystemName())) {
            wrapper.eq(Requirement::getSystemName, queryDTO.getSystemName());
        }
        if (StringUtils.hasText(queryDTO.getStatus())) {
            wrapper.eq(Requirement::getStatus, queryDTO.getStatus());
        }
        if (StringUtils.hasText(queryDTO.getKeyword())) {
            wrapper.and(w -> w.like(Requirement::getName, queryDTO.getKeyword())
                    .or().like(Requirement::getDescription, queryDTO.getKeyword())
                    .or().like(Requirement::getProductManagerName, queryDTO.getKeyword())
                    .or().like(Requirement::getSystemName, queryDTO.getKeyword()));
        }

        wrapper.orderByDesc(Requirement::getCreateTime);

        Page<Requirement> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        Page<Requirement> result = this.page(page, wrapper);

        List<RequirementListVO> voList = result.getRecords().stream().map(req -> {
            RequirementListVO vo = new RequirementListVO();
            BeanUtils.copyProperties(req, vo);
            return vo;
        }).collect(Collectors.toList());

        log.info("查询需求列表完成，共{}条记录", result.getTotal());
        return PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), voList);
    }

    @Override
    public RequirementDetailVO getDetail(Long id) {
        log.debug("获取需求详情，ID：{}", id);

        Requirement requirement = this.getById(id);
        if (requirement == null) {
            throw new BusinessException(400, "需求不存在");
        }

        RequirementDetailVO vo = new RequirementDetailVO();
        BeanUtils.copyProperties(requirement, vo);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> importExcel(MultipartFile file) {
        log.info("开始导入需求Excel，文件名：{}，大小：{}字节", file.getOriginalFilename(), file.getSize());

        Map<String, Object> result = new HashMap<>();
        List<String> failMessages = new ArrayList<>();
        int successCount = 0;
        int failCount = 0;

        if (file.isEmpty()) {
            result.put("success", false);
            result.put("message", "上传文件不能为空");
            return result;
        }

        try {
            List<RequirementExcelDTO> dataList = EasyExcel.read(file.getInputStream())
                    .head(RequirementExcelDTO.class)
                    .sheet()
                    .doReadSync();

            log.info("Excel解析完成，共{}条数据", dataList.size());

            for (int i = 0; i < dataList.size(); i++) {
                RequirementExcelDTO dto = dataList.get(i);
                int rowNum = i + 2;

                try {
                    // 校验必填字段
                    if (!StringUtils.hasText(dto.getName())) {
                        failMessages.add(String.format("第%d行：需求名称不能为空", rowNum));
                        failCount++;
                        continue;
                    }

                    Requirement requirement = new Requirement();
                    requirement.setName(dto.getName());
                    requirement.setDescription(dto.getDescription());
                    requirement.setProductManagerName(dto.getProductManagerName());
                    requirement.setSystemName(dto.getSystemName());

                    // 如果是产品经理姓名，尝试查找对应的用户
                    if (StringUtils.hasText(dto.getProductManagerName())) {
                        // 这里不强制关联用户表，只记录姓名
                    }

                    // 解析初核工作量
                    if (StringUtils.hasText(dto.getInitialWorkload())) {
                        try {
                            requirement.setInitialWorkload(new BigDecimal(dto.getInitialWorkload()));
                        } catch (NumberFormatException e) {
                            failMessages.add(String.format("第%d行：初核工作量[%s]格式不正确，请输入数字", rowNum, dto.getInitialWorkload()));
                            failCount++;
                            continue;
                        }
                    }

                    // 解析初核金额
                    if (StringUtils.hasText(dto.getInitialAmount())) {
                        try {
                            requirement.setInitialAmount(new BigDecimal(dto.getInitialAmount()));
                        } catch (NumberFormatException e) {
                            failMessages.add(String.format("第%d行：初核金额[%s]格式不正确，请输入数字", rowNum, dto.getInitialAmount()));
                            failCount++;
                            continue;
                        }
                    }

                    requirement.setStatus("PENDING");
                    requirement.setReducedWorkload(BigDecimal.ZERO);
                    requirement.setCreateTime(LocalDateTime.now());
                    requirement.setUpdateTime(LocalDateTime.now());

                    this.save(requirement);
                    successCount++;

                } catch (Exception e) {
                    log.error("导入第{}行数据失败", rowNum, e);
                    failMessages.add(String.format("第%d行：导入失败，%s", rowNum, e.getMessage()));
                    failCount++;
                }
            }

        } catch (IOException e) {
            log.error("读取Excel文件失败", e);
            result.put("success", false);
            result.put("message", "文件读取失败：" + e.getMessage());
            return result;
        }

        log.info("导入完成，成功{}条，失败{}条", successCount, failCount);

        result.put("success", true);
        result.put("message", String.format("导入完成！成功%d条，失败%d条。%s",
                successCount, failCount,
                failMessages.isEmpty() ? "" : "失败详情：" + String.join("；", failMessages)));
        result.put("successCount", successCount);
        result.put("failCount", failCount);
        result.put("failMessages", failMessages);

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addRequirement(RequirementDTO dto) {
        log.info("新增需求，名称：{}", dto.getName());

        if (!StringUtils.hasText(dto.getName())) {
            throw new BusinessException(400, "需求名称不能为空");
        }

        Requirement requirement = new Requirement();
        BeanUtils.copyProperties(dto, requirement);
        requirement.setStatus("PENDING");
        requirement.setReducedWorkload(BigDecimal.ZERO);
        requirement.setCreateTime(LocalDateTime.now());
        requirement.setUpdateTime(LocalDateTime.now());

        this.save(requirement);
        log.info("新增需求成功，ID：{}", requirement.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRequirement(RequirementDTO dto) {
        log.info("更新需求，ID：{}", dto.getId());

        if (dto.getId() == null) {
            throw new BusinessException(400, "需求ID不能为空");
        }

        Requirement existing = this.getById(dto.getId());
        if (existing == null) {
            throw new BusinessException(400, "需求不存在");
        }

        Requirement requirement = new Requirement();
        BeanUtils.copyProperties(dto, requirement);
        requirement.setUpdateTime(LocalDateTime.now());

        this.updateById(requirement);
        log.info("更新需求成功，ID：{}", dto.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRequirement(Long id) {
        log.info("删除需求，ID：{}", id);

        Requirement requirement = this.getById(id);
        if (requirement == null) {
            throw new BusinessException(400, "需求不存在");
        }

        this.removeById(id);
        log.info("删除需求成功，ID：{}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDeleteRequirements(List<Long> ids) {
        log.info("批量删除需求，共{}条", ids.size());

        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(400, "删除ID列表不能为空");
        }

        this.removeByIds(ids);
        log.info("批量删除需求成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void fillFinalWorkload(Long id, BigDecimal finalWorkload) {
        log.info("填写最终核定工作量，需求ID：{}，工作量：{}", id, finalWorkload);

        Requirement requirement = this.getById(id);
        if (requirement == null) {
            throw new BusinessException(400, "需求不存在");
        }

        if (!"PENDING".equals(requirement.getStatus())) {
            throw new BusinessException(400, "当前状态不允许填写最终核定工作量");
        }

        if (finalWorkload == null || finalWorkload.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(400, "最终核定工作量必须大于等于0");
        }

        requirement.setFinalWorkload(finalWorkload);

        // 计算核减工作量 = 初核工作量 - 最终核定工作量
        if (requirement.getInitialWorkload() != null) {
            requirement.setReducedWorkload(requirement.getInitialWorkload().subtract(finalWorkload));
        } else {
            requirement.setReducedWorkload(BigDecimal.ZERO);
        }

        requirement.setUpdateTime(LocalDateTime.now());
        this.updateById(requirement);

        log.info("填写最终核定工作量成功，需求ID：{}，核减工作量：{}", id, requirement.getReducedWorkload());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitReview(Long id) {
        log.info("提交审核，需求ID：{}", id);

        Requirement requirement = this.getById(id);
        if (requirement == null) {
            throw new BusinessException(400, "需求不存在");
        }

        if (!"PENDING".equals(requirement.getStatus())) {
            throw new BusinessException(400, "当前状态不允许提交审核");
        }

        if (requirement.getFinalWorkload() == null) {
            throw new BusinessException(400, "请先填写最终核定工作量");
        }

        requirement.setStatus("FILLED");
        requirement.setUpdateTime(LocalDateTime.now());
        this.updateById(requirement);

        log.info("提交审核成功，需求ID：{}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveRequirement(Long id) {
        log.info("核定需求，ID：{}", id);

        Requirement requirement = this.getById(id);
        if (requirement == null) {
            throw new BusinessException(400, "需求不存在");
        }

        if (!"FILLED".equals(requirement.getStatus())) {
            throw new BusinessException(400, "当前状态不允许核定");
        }

        requirement.setStatus("APPROVED");
        requirement.setUpdateTime(LocalDateTime.now());
        this.updateById(requirement);

        log.info("核定需求成功，ID：{}", id);
    }

    @Override
    public void downloadTemplate(HttpServletResponse response) {
        log.info("开始下载需求导入模板");

        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String fileName = URLEncoder.encode("需求信息导入模板", "UTF-8").replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

            List<RequirementExcelDTO> emptyList = new ArrayList<>();
            EasyExcel.write(response.getOutputStream(), RequirementExcelDTO.class)
                    .sheet("需求信息导入模板")
                    .doWrite(emptyList);

            log.info("下载需求导入模板成功");
        } catch (IOException e) {
            log.error("下载需求导入模板失败", e);
            throw new RuntimeException("下载模板失败", e);
        }
    }
}
