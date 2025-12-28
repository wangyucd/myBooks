package com.mybooks.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mybooks.common.Result;
import com.mybooks.dto.LoginRequest;
import com.mybooks.dto.RegisterRequest;
import com.mybooks.entity.User;
import com.mybooks.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户管理控制器
 * <p>
 * 提供用户登录、注册、信息查询、用户列表管理等功能
 * </p>
 *
 * @author mybooks
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    /**
     * 构造函数注入 UserService
     *
     * @param userService 用户服务
     */
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 用户登录
     * <p>
     * 验证用户名和密码,成功后生成 Sa-Token 并返回用户信息
     * </p>
     *
     * @param loginRequest 登录请求参数(包含用户名和密码)
     * @return 包含 token 和用户信息的响应
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginRequest loginRequest) {
        // 验证用户名和密码
        User user = userService.login(loginRequest);
        // 清除密码信息,不返回给前端
        user.setPassword(null);

        // 使用 Sa-Token 进行登录,生成 token
        StpUtil.login(user.getId());
        String token = StpUtil.getTokenValue();

        // 构造返回数据
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", user);
        return Result.success(data);
    }

    /**
     * 用户注册
     * <p>
     * 创建新用户账号,默认角色为 USER,状态为启用
     * </p>
     *
     * @param registerRequest 注册请求参数
     * @return 操作结果
     */
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterRequest registerRequest) {
        userService.register(registerRequest);
        return Result.success("注册成功", null);
    }

    /**
     * 获取当前登录用户信息
     * <p>
     * 根据 Sa-Token 中的用户 ID 查询用户信息
     * </p>
     *
     * @return 当前用户信息(不包含密码)
     */
    @GetMapping("/info")
    public Result<User> getCurrentUser() {
        // 从 Sa-Token 中获取当前登录用户的 ID
        Long userId = StpUtil.getLoginIdAsLong();
        User user = userService.getCurrentUser(userId);
        return Result.success(user);
    }

    /**
     * 获取用户列表(仅管理员)
     * <p>
     * 分页查询用户列表,支持关键字搜索
     * 只有管理员角色可以访问此接口
     * </p>
     *
     * @param current 当前页码,默认为 1
     * @param size    每页大小,默认为 10
     * @param keyword 搜索关键字(可选),支持用户名、真实姓名、邮箱搜索
     * @return 分页用户列表(不包含密码)
     */
    @SaCheckRole("ADMIN")
    @GetMapping("/list")
    public Result<IPage<User>> getUserList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword) {
        // 分页查询用户列表
        Page<User> page = new Page<>(current, size);
        IPage<User> userPage = userService.getUserList(page, keyword);
        // 清除密码信息
        userPage.getRecords().forEach(user -> user.setPassword(null));
        return Result.success(userPage);
    }

    /**
     * 修改用户状态(仅管理员)
     * <p>
     * 启用或禁用用户账号
     * 只有管理员角色可以访问此接口
     * </p>
     *
     * @param id     用户 ID
     * @param status 状态值(0-禁用, 1-启用)
     * @return 操作结果
     */
    @SaCheckRole("ADMIN")
    @PutMapping("/{id}/status")
    public Result<Void> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        userService.updateUserStatus(id, status);
        return Result.success("状态修改成功", null);
    }

    /**
     * 修改用户角色(仅管理员)
     * <p>
     * 修改用户的角色权限
     * 只有管理员角色可以访问此接口
     * </p>
     *
     * @param id   用户 ID
     * @param role 角色名称(USER 或 ADMIN)
     * @return 操作结果
     */
    @SaCheckRole("ADMIN")
    @PutMapping("/{id}/role")
    public Result<Void> updateUserRole(@PathVariable Long id, @RequestParam String role) {
        userService.updateUserRole(id, role);
        return Result.success("角色修改成功", null);
    }

    /**
     * 重置用户密码(仅管理员)
     * <p>
     * 管理员重置指定用户的密码
     * 只有管理员角色可以访问此接口
     * </p>
     *
     * @param id      用户 ID
     * @param password 新密码
     * @return 操作结果
     */
    @SaCheckRole("ADMIN")
    @PutMapping("/{id}/password")
    public Result<Void> resetUserPassword(@PathVariable Long id, @RequestParam String password) {
        userService.resetPassword(id, password);
        return Result.success("密码重置成功", null);
    }
}