package com.mybooks.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.mybooks.common.Result;
import com.mybooks.service.StatisticsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 统计数据控制器
 * <p>
 * 提供系统统计数据查询功能,包括图书借阅统计、热门图书等
 * </p>
 *
 * @author mybooks
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    private final StatisticsService statisticsService;

    /**
     * 构造函数注入服务
     *
     * @param statisticsService 统计服务
     */
    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    /**
     * 获取系统概览数据(仅管理员)
     * <p>
     * 查询系统整体统计数据,包括用户数、图书数、借阅数等
     * 只有管理员角色可以访问此接口
     * </p>
     *
     * @return 系统概览数据
     */
    @SaCheckRole("ADMIN")
    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview() {
        Map<String, Object> overview = statisticsService.getOverview();
        return Result.success(overview);
    }

    /**
     * 获取热门图书统计(仅管理员)
     * <p>
     * 查询借阅次数最多的图书
     * 只有管理员角色可以访问此接口
     * </p>
     *
     * @return 热门图书统计数据
     */
    @SaCheckRole("ADMIN")
    @GetMapping("/popular-books")
    public Result<Map<String, Object>> getPopularBooks() {
        Map<String, Object> popularBooks = statisticsService.getPopularBooks();
        return Result.success(popularBooks);
    }

    /**
     * 获取借阅排行榜(仅管理员)
     * <p>
     * 查询借阅次数最多的用户
     * 只有管理员角色可以访问此接口
     * </p>
     *
     * @return 借阅排行榜数据
     */
    @SaCheckRole("ADMIN")
    @GetMapping("/borrow-ranking")
    public Result<Map<String, Object>> getBorrowRanking() {
        Map<String, Object> borrowRanking = statisticsService.getBorrowRanking();
        return Result.success(borrowRanking);
    }

    /**
     * 获取用户活跃度统计(仅管理员)
     * <p>
     * 查询用户活跃度数据
     * 只有管理员角色可以访问此接口
     * </p>
     *
     * @return 用户活跃度统计数据
     */
    @SaCheckRole("ADMIN")
    @GetMapping("/user-activity")
    public Result<Map<String, Object>> getUserActivity() {
        Map<String, Object> userActivity = statisticsService.getUserActivity();
        return Result.success(userActivity);
    }
}