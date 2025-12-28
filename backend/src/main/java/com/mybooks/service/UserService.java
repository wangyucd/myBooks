package com.mybooks.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mybooks.dto.LoginRequest;
import com.mybooks.dto.RegisterRequest;
import com.mybooks.entity.User;

/**
 * 用户服务接口
 * <p>
 * 提供用户相关的业务逻辑处理,包括登录、注册、用户信息管理等
 * </p>
 *
 * @author mybooks
 * @since 1.0.0
 */
public interface UserService extends IService<User> {

    /**
     * 用户登录验证
     * <p>
     * 验证用户名和密码,检查用户状态
     * </p>
     *
     * @param loginRequest 登录请求参数
     * @return 用户信息
     * @throws com.mybooks.exception.BusinessException 当用户不存在、密码错误或账号被禁用时抛出
     */
    User login(LoginRequest loginRequest);

    /**
     * 用户注册
     * <p>
     * 创建新用户账号,设置默认角色和状态
     * </p>
     *
     * @param registerRequest 注册请求参数
     * @throws com.mybooks.exception.BusinessException 当用户名已存在时抛出
     */
    void register(RegisterRequest registerRequest);

    /**
     * 获取用户信息
     * <p>
     * 根据用户 ID 查询用户信息,自动清除密码字段
     * </p>
     *
     * @param userId 用户 ID
     * @return 用户信息(不包含密码)
     * @throws com.mybooks.exception.BusinessException 当用户不存在时抛出
     */
    User getCurrentUser(Long userId);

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
    IPage<User> getUserList(Page<User> page, String keyword);

    /**
     * 修改用户状态
     * <p>
     * 启用或禁用用户账号
     * </p>
     *
     * @param userId 用户 ID
     * @param status 状态值(0-禁用, 1-启用)
     * @throws com.mybooks.exception.BusinessException 当用户不存在时抛出
     */
    void updateUserStatus(Long userId, Integer status);

    /**
     * 修改用户角色
     * <p>
     * 修改用户的角色权限
     * </p>
     *
     * @param userId 用户 ID
     * @param role   角色名称(USER 或 ADMIN)
     * @throws com.mybooks.exception.BusinessException 当用户不存在时抛出
     */
    void updateUserRole(Long userId, String role);

    /**
     * 重置用户密码
     * <p>
     * 管理员重置指定用户的密码
     * </p>
     *
     * @param userId  用户 ID
     * @param password 新密码
     * @throws com.mybooks.exception.BusinessException 当用户不存在时抛出
     */
    void resetPassword(Long userId, String password);
}