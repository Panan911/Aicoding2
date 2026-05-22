package com.jscm.yxtyg.controller;

import com.jscm.yxtyg.common.PageResult;
import com.jscm.yxtyg.common.Result;
import com.jscm.yxtyg.dto.LoginDTO;
import com.jscm.yxtyg.dto.UserQueryDTO;
import com.jscm.yxtyg.entity.User;
import com.jscm.yxtyg.service.UserService;
import com.jscm.yxtyg.vo.UserVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<UserVO> login(@RequestBody LoginDTO loginDTO) {
        log.info("收到登录请求，用户名：{}", loginDTO.getUsername());
        User user = userService.login(loginDTO.getUsername(), loginDTO.getPassword());
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        log.info("用户登录成功：{}，角色：{}", user.getUsername(), user.getRole());
        return Result.success(vo);
    }

    /**
     * 分页查询用户列表
     */
    @GetMapping("/list")
    public Result<PageResult<User>> list(UserQueryDTO queryDTO) {
        log.info("收到查询用户列表请求，条件：{}", queryDTO);
        return Result.success(userService.queryPage(queryDTO));
    }

    /**
     * 根据ID获取用户
     */
    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Long id) {
        log.info("收到获取用户详情请求，ID：{}", id);
        User user = userService.getById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        return Result.success(user);
    }

    /**
     * 新增用户
     */
    @PostMapping("/add")
    public Result<Void> add(@RequestBody User user) {
        log.info("收到新增用户请求：{}", user.getUsername());
        userService.saveUser(user);
        return Result.success();
    }

    /**
     * 更新用户
     */
    @PutMapping("/update")
    public Result<Void> update(@RequestBody User user) {
        log.info("收到更新用户请求，ID：{}", user.getId());
        userService.updateUser(user);
        return Result.success();
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        log.info("收到删除用户请求，ID：{}", id);
        userService.deleteUser(id);
        return Result.success();
    }

    /**
     * 批量删除用户
     */
    @PostMapping("/batchDelete")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        log.info("收到批量删除用户请求，共{}条", ids.size());
        userService.batchDeleteUsers(ids);
        return Result.success();
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/current")
    public Result<UserVO> current(@RequestHeader("X-User-Id") Long userId) {
        log.info("收到获取当前用户信息请求，用户ID：{}", userId);
        User user = userService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        return Result.success(vo);
    }
}
