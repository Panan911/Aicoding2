package com.jscm.yxtyg.controller;

import com.jscm.yxtyg.common.PageResult;
import com.jscm.yxtyg.common.Result;
import com.jscm.yxtyg.entity.UrgeRecord;
import com.jscm.yxtyg.service.UrgeRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.net.URLDecoder;

/**
 * 催办控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/urge")
public class UrgeController {

    @Autowired
    private UrgeRecordService urgeRecordService;

    /**
     * 催办操作
     */
    @PostMapping("/urge/{requirementId}")
    public Result<Void> urge(@PathVariable Long requirementId,
                              @RequestParam String content,
                              @RequestHeader("X-User-Id") Long operatorId,
                              @RequestHeader("X-User-Name") String operatorName) {
        // 解码中文字段
        String decodedName;
        try {
            decodedName = URLDecoder.decode(operatorName, "UTF-8");
        } catch (java.io.UnsupportedEncodingException e) {
            decodedName = operatorName;
        }
        log.info("收到催办请求，需求ID：{}，催办人：{}，内容：{}", requirementId, decodedName, content);
        urgeRecordService.urge(requirementId, operatorId, decodedName, content);
        return Result.success();
    }

    /**
     * 查询某个需求的催办记录
     */
    @GetMapping("/list/{requirementId}")
    public Result<PageResult<UrgeRecord>> list(@PathVariable Long requirementId,
                                                @RequestParam(defaultValue = "1") int current,
                                                @RequestParam(defaultValue = "100") int size) {
        log.info("收到查询催办记录请求，需求ID：{}", requirementId);
        PageResult<UrgeRecord> result = urgeRecordService.queryPage(requirementId, current, size);
        return Result.success(result);
    }
}
