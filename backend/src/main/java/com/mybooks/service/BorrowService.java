package com.mybooks.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mybooks.dto.BorrowQuery;
import com.mybooks.entity.Borrow;

/**
 * 借阅服务接口
 * <p>
 * 提供图书借阅相关的业务逻辑处理
 * </p>
 *
 * @author mybooks
 * @since 1.0.0
 */
public interface BorrowService extends IService<Borrow> {

    /**
     * 分页查询借阅列表
     * <p>
     * 支持用户筛选和状态筛选
     * </p>
     *
     * @param page  分页参数
     * @param query 查询条件
     * @return 分页借阅列表
     */
    IPage<Borrow> getBorrowList(Page<Borrow> page, BorrowQuery query);

    /**
     * 借阅图书
     * <p>
     * 用户借阅指定图书,需要检查图书库存和用户借阅数量限制
     * </p>
     *
     * @param userId 用户 ID
     * @param bookId 图书 ID
     * @throws com.mybooks.exception.BusinessException 当图书不可借阅或超出借阅限制时抛出
     */
    void borrowBook(Long userId, Long bookId);

    /**
     * 归还图书
     * <p>
     * 归还已借阅的图书,更新图书库存和借阅记录
     * </p>
     *
     * @param borrowId 借阅记录 ID
     * @throws com.mybooks.exception.BusinessException 当借阅记录不存在或状态不正确时抛出
     */
    void returnBook(Long borrowId);
}