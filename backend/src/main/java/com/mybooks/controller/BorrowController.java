package com.mybooks.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mybooks.common.Result;
import com.mybooks.dto.BorrowQuery;
import com.mybooks.entity.Borrow;
import com.mybooks.entity.Reservation;
import com.mybooks.service.BorrowService;
import com.mybooks.service.ReservationService;
import org.springframework.web.bind.annotation.*;

/**
 * 借阅管理控制器
 * <p>
 * 提供图书借阅、归还、预约等功能
 * </p>
 *
 * @author mybooks
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/borrow")
public class BorrowController {

    private final BorrowService borrowService;
    private final ReservationService reservationService;

    /**
     * 构造函数注入服务
     *
     * @param borrowService      借阅服务
     * @param reservationService 预约服务
     */
    public BorrowController(BorrowService borrowService, ReservationService reservationService) {
        this.borrowService = borrowService;
        this.reservationService = reservationService;
    }

    /**
     * 借阅图书
     * <p>
     * 用户借阅指定图书,需要检查图书库存和用户借阅数量限制
     * </p>
     *
     * @param bookId 图书 ID
     * @return 操作结果
     * @throws com.mybooks.exception.BusinessException 当图书不可借阅或超出借阅限制时抛出
     */
    @PostMapping("/{bookId}")
    public Result<Void> borrowBook(@PathVariable Long bookId) {
        Long userId = StpUtil.getLoginIdAsLong();
        borrowService.borrowBook(userId, bookId);
        return Result.success("借阅成功", null);
    }

    /**
     * 归还图书
     * <p>
     * 归还已借阅的图书,更新图书库存和借阅记录
     * </p>
     *
     * @param id 借阅记录 ID
     * @return 操作结果
     * @throws com.mybooks.exception.BusinessException 当借阅记录不存在或状态不正确时抛出
     */
    @PutMapping("/{id}/return")
    public Result<Void> returnBook(@PathVariable Long id) {
        borrowService.returnBook(id);
        return Result.success("归还成功", null);
    }

    /**
     * 获取我的借阅列表
     * <p>
     * 查询当前登录用户的借阅记录,支持状态筛选
     * </p>
     *
     * @param current 当前页码,默认为 1
     * @param size    每页大小,默认为 10
     * @param status  借阅状态(可选)
     * @return 分页借阅列表
     */
    @GetMapping("/my-borrows")
    public Result<IPage<Borrow>> getMyBorrows(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String status) {
        Page<Borrow> page = new Page<>(current, size);
        Long userId = StpUtil.getLoginIdAsLong();
        BorrowQuery query = new BorrowQuery();
        query.setUserId(userId);
        query.setStatus(status);
        IPage<Borrow> borrowPage = borrowService.getBorrowList(page, query);
        return Result.success(borrowPage);
    }

    /**
     * 获取借阅列表(仅管理员)
     * <p>
     * 查询所有用户的借阅记录,支持用户筛选和状态筛选
     * 只有管理员角色可以访问此接口
     * </p>
     *
     * @param current 当前页码,默认为 1
     * @param size    每页大小,默认为 10
     * @param userId  用户 ID(可选)
     * @param status  借阅状态(可选)
     * @return 分页借阅列表
     */
    @SaCheckRole("ADMIN")
    @GetMapping("/list")
    public Result<IPage<Borrow>> getBorrowList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String status) {
        Page<Borrow> page = new Page<>(current, size);
        BorrowQuery query = new BorrowQuery();
        query.setUserId(userId);
        query.setStatus(status);
        IPage<Borrow> borrowPage = borrowService.getBorrowList(page, query);
        return Result.success(borrowPage);
    }

    /**
     * 预约图书
     * <p>
     * 用户预约指定图书,当图书库存不足时可以预约
     * </p>
     *
     * @param bookId 图书 ID
     * @return 操作结果
     * @throws com.mybooks.exception.BusinessException 当图书不存在或已预约时抛出
     */
    @PostMapping("/reservation/{bookId}")
    public Result<Void> reserveBook(@PathVariable Long bookId) {
        Long userId = StpUtil.getLoginIdAsLong();
        reservationService.reserveBook(userId, bookId);
        return Result.success("预约成功", null);
    }

    /**
     * 获取我的预约列表
     * <p>
     * 查询当前登录用户的预约记录
     * </p>
     *
     * @param current 当前页码,默认为 1
     * @param size    每页大小,默认为 10
     * @return 分页预约列表
     */
    @GetMapping("/reservation/my-reservations")
    public Result<IPage<Reservation>> getMyReservations(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<Reservation> page = new Page<>(current, size);
        Long userId = StpUtil.getLoginIdAsLong();
        IPage<Reservation> reservationPage = reservationService.getMyReservations(page, userId);
        return Result.success(reservationPage);
    }

    /**
     * 取消预约
     * <p>
     * 取消图书预约
     * </p>
     *
     * @param id 预约记录 ID
     * @return 操作结果
     * @throws com.mybooks.exception.BusinessException 当预约记录不存在或状态不正确时抛出
     */
    @PutMapping("/reservation/{id}/cancel")
    public Result<Void> cancelReservation(@PathVariable Long id) {
        reservationService.cancelReservation(id);
        return Result.success("取消预约成功", null);
    }
}