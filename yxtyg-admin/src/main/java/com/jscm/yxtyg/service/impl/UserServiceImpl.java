package com.jscm.yxtyg.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jscm.yxtyg.common.PageResult;
import com.jscm.yxtyg.dto.UserQueryDTO;
import com.jscm.yxtyg.entity.User;
import com.jscm.yxtyg.exception.BusinessException;
import com.jscm.yxtyg.mapper.UserMapper;
import com.jscm.yxtyg.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户服务实现类
 */
@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    public PageResult<User> queryPage(UserQueryDTO queryDTO) {
        log.debug("查询用户列表，条件：{}", queryDTO);

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(queryDTO.getUsername())) {
            wrapper.like(User::getUsername, queryDTO.getUsername());
        }
        if (StringUtils.hasText(queryDTO.getRealName())) {
            wrapper.like(User::getRealName, queryDTO.getRealName());
        }
        if (StringUtils.hasText(queryDTO.getRole())) {
            wrapper.eq(User::getRole, queryDTO.getRole());
        }
        if (queryDTO.getStatus() != null) {
            wrapper.eq(User::getStatus, queryDTO.getStatus());
        }

        wrapper.orderByAsc(User::getId);

        Page<User> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        Page<User> result = this.page(page, wrapper);

        log.info("查询用户列表完成，共{}条记录", result.getTotal());
        return PageResult.of(result);
    }

    @Override
    public User login(String username, String password) {
        log.info("用户登录尝试，用户名：{}", username);

        if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
            throw new BusinessException(400, "用户名和密码不能为空");
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        User user = this.getOne(wrapper);

        if (user == null) {
            log.warn("登录失败，用户不存在：{}", username);
            throw new BusinessException(400, "用户名或密码错误");
        }

        if (user.getStatus() != null && user.getStatus() == 0) {
            log.warn("登录失败，账号已禁用：{}", username);
            throw new BusinessException(400, "该账号已被禁用");
        }

        if (!user.getPassword().equals(password)) {
            log.warn("登录失败，密码错误：{}", username);
            throw new BusinessException(400, "用户名或密码错误");
        }

        log.info("用户登录成功：{}，角色：{}", username, user.getRole());
        return user;
    }

    @Override
    public User getByUsername(String username) {
        log.debug("根据用户名查询用户：{}", username);

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        return this.getOne(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveUser(User user) {
        log.info("新增用户，用户名：{}，角色：{}", user.getUsername(), user.getRole());

        // 校验必填字段
        if (!StringUtils.hasText(user.getUsername())) {
            throw new BusinessException(400, "用户名不能为空");
        }
        if (!StringUtils.hasText(user.getPassword())) {
            throw new BusinessException(400, "密码不能为空");
        }
        if (!StringUtils.hasText(user.getRealName())) {
            throw new BusinessException(400, "真实姓名不能为空");
        }
        if (!StringUtils.hasText(user.getRole())) {
            throw new BusinessException(400, "角色不能为空");
        }

        // 检查用户名唯一性
        User existUser = getByUsername(user.getUsername());
        if (existUser != null) {
            throw new BusinessException(400, "用户名已存在");
        }

        // 设置默认值
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        this.save(user);
        log.info("新增用户成功，ID：{}", user.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(User user) {
        log.info("更新用户，ID：{}", user.getId());

        if (user.getId() == null) {
            throw new BusinessException(400, "用户ID不能为空");
        }

        User existUser = this.getById(user.getId());
        if (existUser == null) {
            throw new BusinessException(400, "用户不存在");
        }

        // 如果修改了用户名，检查唯一性
        if (StringUtils.hasText(user.getUsername()) && !user.getUsername().equals(existUser.getUsername())) {
            User sameNameUser = getByUsername(user.getUsername());
            if (sameNameUser != null) {
                throw new BusinessException(400, "用户名已存在");
            }
        }

        user.setUpdateTime(LocalDateTime.now());
        this.updateById(user);
        log.info("更新用户成功，ID：{}", user.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long id) {
        log.info("删除用户，ID：{}", id);

        User user = this.getById(id);
        if (user == null) {
            throw new BusinessException(400, "用户不存在");
        }

        this.removeById(id);
        log.info("删除用户成功，ID：{}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDeleteUsers(List<Long> ids) {
        log.info("批量删除用户，共{}条", ids.size());

        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(400, "删除ID列表不能为空");
        }

        this.removeByIds(ids);
        log.info("批量删除用户成功");
    }
}
