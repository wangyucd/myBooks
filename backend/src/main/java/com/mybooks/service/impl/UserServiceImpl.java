package com.mybooks.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mybooks.common.ResultCode;
import com.mybooks.config.SaTokenConfig;
import com.mybooks.dto.LoginRequest;
import com.mybooks.dto.RegisterRequest;
import com.mybooks.entity.User;
import com.mybooks.exception.BusinessException;
import com.mybooks.mapper.UserMapper;
import com.mybooks.service.UserService;
import org.springframework.stereotype.Service;

/**
 * 用户服务实现类
 * <p>
 * 实现用户相关的业务逻辑处理
 * </p>
 *
 * @author mybooks
 * @since 1.0.0
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final SaTokenConfig.PasswordEncoder passwordEncoder;

    /**
     * 构造函数注入密码编码器
     *
     * @param passwordEncoder 密码编码器
     */
    public UserServiceImpl(SaTokenConfig.PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 用户登录验证
     * <p>
     * 验证用户名和密码,检查用户状态
     * </p>
     *
     * @param loginRequest 登录请求参数
     * @return 用户信息
     * @throws BusinessException 当用户不存在、密码错误或账号被禁用时抛出
     */
    @Override
    public User login(LoginRequest loginRequest) {
        // 根据用户名查询用户
        User user = lambdaQuery()
                .eq(User::getUsername, loginRequest.getUsername())
                .one();

        // 用户不存在
        if (user == null) {
            throw new BusinessException(ResultCode.FORBIDDEN, "用户名或密码错误");
        }

        // 验证密码
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "用户名或密码错误");
        }

        // 检查用户状态
        if (user.getStatus() == 0) {
            throw new BusinessException(ResultCode.FORBIDDEN, "账号已被禁用");
        }

        // 将用户角色存储到 Sa-Token Session 中，供 @SaCheckRole 注解使用
        StpUtil.getSession().set("role", user.getRole());

        return user;
    }

    /**
     * 用户注册
     * <p>
     * 创建新用户账号,设置默认角色和状态
     * </p>
     *
     * @param registerRequest 注册请求参数
     * @throws BusinessException 当用户名已存在时抛出
     */
    @Override
    public void register(RegisterRequest registerRequest) {
        // 检查用户名是否已存在
        User existingUser = lambdaQuery()
                .eq(User::getUsername, registerRequest.getUsername())
                .one();

        if (existingUser != null) {
            throw new BusinessException(ResultCode.USER_ALREADY_EXISTS);
        }

        // 创建新用户
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        // 密码加密存储
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setRealName(registerRequest.getRealName());
        user.setEmail(registerRequest.getEmail());
        user.setPhone(registerRequest.getPhone());
        user.setRole("USER"); // 默认角色为普通用户
        user.setStatus(1); // 默认状态为启用
        user.setMaxBorrow(5); // 默认最大借阅数量

        save(user);
    }

    /**
     * 获取用户信息
     * <p>
     * 根据用户 ID 查询用户信息,自动清除密码字段
     * </p>
     *
     * @param userId 用户 ID
     * @return 用户信息(不包含密码)
     * @throws BusinessException 当用户不存在时抛出
     */
    @Override
    public User getCurrentUser(Long userId) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        // 清除密码信息,不返回给调用方
        user.setPassword(null);
        return user;
    }

    /**
     * 分页查询用户列表
     * <p>
     * 支持关键字搜索,可搜索用户名、真实姓名、邮箱
     * </p>
     *
     * @param page    分页参数
     * @param keyword 搜索关键字(可选)
     * @return 分页用户列表
     */
    @Override
    public IPage<User> getUserList(Page<User> page, String keyword) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        // 如果有关键字,构建搜索条件
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(User::getUsername, keyword)
                    .or().like(User::getRealName, keyword)
                    .or().like(User::getEmail, keyword));
        }
        // 按创建时间降序排序
        wrapper.orderByDesc(User::getCreateTime);
        return page(page, wrapper);
    }

    /**
     * 修改用户状态
     * <p>
     * 启用或禁用用户账号
     * </p>
     *
     * @param userId 用户 ID
     * @param status 状态值(0-禁用, 1-启用)
     * @throws BusinessException 当用户不存在时抛出
     */
    @Override
    public void updateUserStatus(Long userId, Integer status) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        user.setStatus(status);
        updateById(user);
    }

    /**
     * 修改用户角色
     * <p>
     * 修改用户的角色权限
     * </p>
     *
     * @param userId 用户 ID
     * @param role   角色名称(USER 或 ADMIN)
     * @throws BusinessException 当用户不存在时抛出
     */
    @Override
    public void updateUserRole(Long userId, String role) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        user.setRole(role);
        updateById(user);
    }

    /**
     * 重置用户密码
     * <p>
     * 管理员重置指定用户的密码
     * </p>
     *
     * @param userId  用户 ID
     * @param password 新密码
     * @throws BusinessException 当用户不存在时抛出
     */
    @Override
    public void resetPassword(Long userId, String password) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        // 密码加密存储
        user.setPassword(passwordEncoder.encode(password));
        updateById(user);
    }
}