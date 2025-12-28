package com.mybooks.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mybooks.dto.BorrowQuery;
import com.mybooks.entity.Book;
import com.mybooks.entity.Borrow;
import com.mybooks.entity.User;
import com.mybooks.exception.BusinessException;
import com.mybooks.mapper.BorrowMapper;
import com.mybooks.service.BookService;
import com.mybooks.service.BorrowService;
import com.mybooks.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 借阅服务实现类
 * <p>
 * 实现图书借阅相关的业务逻辑处理
 * </p>
 *
 * @author mybooks
 * @since 1.0.0
 */
@Service
public class BorrowServiceImpl extends ServiceImpl<BorrowMapper, Borrow> implements BorrowService {

    @Autowired
    private UserService userService;

    @Autowired
    private BookService bookService;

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
    @Override
    public IPage<Borrow> getBorrowList(Page<Borrow> page, BorrowQuery query) {
        LambdaQueryWrapper<Borrow> wrapper = new LambdaQueryWrapper<>();

        // 用户筛选
        if (query.getUserId() != null) {
            wrapper.eq(Borrow::getUserId, query.getUserId());
        }

        // 状态筛选
        if (query.getStatus() != null) {
            wrapper.eq(Borrow::getStatus, query.getStatus());
        }

        // 按借阅日期降序排序
        wrapper.orderByDesc(Borrow::getBorrowDate);
        return this.page(page, wrapper);
    }

    /**
     * 借阅图书
     * <p>
     * 用户借阅指定图书,需要检查图书库存、图书状态和用户借阅数量限制
     * 使用事务确保借阅记录创建和库存更新的原子性
     * </p>
     *
     * @param userId 用户 ID
     * @param bookId 图书 ID
     * @throws BusinessException 当图书不可借阅或超出借阅限制时抛出
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void borrowBook(Long userId, Long bookId) {
        // 获取用户信息
        User user = userService.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 获取图书信息
        Book book = bookService.getById(bookId);
        if (book == null) {
            throw new BusinessException("图书不存在");
        }

        // 检查图书库存
        if (book.getAvailableQuantity() <= 0) {
            throw new BusinessException("图书库存不足");
        }

        // 检查图书状态
        if (book.getStatus() == 0) {
            throw new BusinessException("图书已下架");
        }

        // 检查用户当前借阅数量
        long currentBorrowCount = this.lambdaQuery()
                .eq(Borrow::getUserId, userId)
                .eq(Borrow::getStatus, "BORROWED")
                .count();

        if (currentBorrowCount >= user.getMaxBorrow()) {
            throw new BusinessException("已达到最大借阅数量");
        }

        // 创建借阅记录
        Borrow borrow = new Borrow();
        borrow.setUserId(userId);
        borrow.setBookId(bookId);
        borrow.setBorrowDate(LocalDateTime.now());
        borrow.setDueDate(LocalDateTime.now().plusDays(30)); // 默认借阅期限 30 天
        borrow.setStatus("BORROWED");
        this.save(borrow);

        // 更新图书库存
        book.setAvailableQuantity(book.getAvailableQuantity() - 1);
        bookService.updateById(book);
    }

    /**
     * 归还图书
     * <p>
     * 归还已借阅的图书,更新图书库存和借阅记录状态
     * 使用事务确保归还记录更新和库存更新的原子性
     * </p>
     *
     * @param borrowId 借阅记录 ID
     * @throws BusinessException 当借阅记录不存在或状态不正确时抛出
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void returnBook(Long borrowId) {
        // 获取借阅记录
        Borrow borrow = this.getById(borrowId);
        if (borrow == null) {
            throw new BusinessException("借阅记录不存在");
        }

        // 检查借阅状态
        if (!"BORROWED".equals(borrow.getStatus())) {
            throw new BusinessException("该图书已归还");
        }

        // 更新借阅记录状态
        borrow.setStatus("RETURNED");
        borrow.setReturnDate(LocalDateTime.now());
        this.updateById(borrow);

        // 更新图书库存
        Book book = bookService.getById(borrow.getBookId());
        if (book != null) {
            book.setAvailableQuantity(book.getAvailableQuantity() + 1);
            bookService.updateById(book);
        }
    }
}