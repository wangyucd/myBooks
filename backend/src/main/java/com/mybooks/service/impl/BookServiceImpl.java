package com.mybooks.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mybooks.dto.BookExportDTO;
import com.mybooks.dto.BookQuery;
import com.mybooks.entity.Book;
import com.mybooks.mapper.BookMapper;
import com.mybooks.service.BookService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 图书服务实现类
 * <p>
 * 实现图书相关的业务逻辑处理
 * </p>
 *
 * @author mybooks
 * @since 1.0.0
 */
@Service
public class BookServiceImpl extends ServiceImpl<BookMapper, Book> implements BookService {

    /**
     * 分页查询图书列表
     * <p>
     * 支持关键字搜索(书名、作者、ISBN)、分类筛选、状态筛选
     * </p>
     *
     * @param page  分页参数
     * @param query 查询条件
     * @return 分页图书列表
     */
    @Override
    public IPage<Book> getBookList(Page<Book> page, BookQuery query) {
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();

        // 关键字搜索:支持书名、作者、ISBN
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w.like(Book::getTitle, query.getKeyword())
                    .or().like(Book::getAuthor, query.getKeyword())
                    .or().like(Book::getIsbn, query.getKeyword()));
        }

        // 分类筛选
        if (query.getCategoryId() != null) {
            wrapper.eq(Book::getCategoryId, query.getCategoryId());
        }

        // 状态筛选
        if (query.getStatus() != null) {
            wrapper.eq(Book::getStatus, query.getStatus());
        }

        // 按创建时间降序排序
        wrapper.orderByDesc(Book::getCreateTime);
        return this.page(page, wrapper);
    }

    /**
     * 获取图书详情
     * <p>
     * 根据图书 ID 查询图书详细信息
     * </p>
     *
     * @param id 图书 ID
     * @return 图书详情
     */
    @Override
    public Book getBookDetail(Long id) {
        return this.getById(id);
    }

    /**
     * 导出图书数据
     * <p>
     * 根据查询条件导出图书数据为 Excel 文件
     * </p>
     *
     * @param query 查询条件（分类、状态等）
     * @return 图书导出数据列表
     */
    @Override
    public List<BookExportDTO> exportBooks(BookQuery query) {
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();

        // 分类筛选
        if (query.getCategoryId() != null) {
            wrapper.eq(Book::getCategoryId, query.getCategoryId());
        }

        // 状态筛选
        if (query.getStatus() != null) {
            wrapper.eq(Book::getStatus, query.getStatus());
        }

        // 按创建时间降序排序
        wrapper.orderByDesc(Book::getCreateTime);

        // 查询所有符合条件的图书
        List<Book> books = this.list(wrapper);

        // 转换为导出 DTO
        return books.stream().map(book -> {
            BookExportDTO dto = new BookExportDTO();
            dto.setId(book.getId());
            dto.setIsbn(book.getIsbn());
            dto.setTitle(book.getTitle());
            dto.setAuthor(book.getAuthor());
            dto.setPublisher(book.getPublisher());
            dto.setPublishDate(book.getPublishDate());
            dto.setCategoryName(book.getCategoryId() != null ? "分类" + book.getCategoryId() : "未分类");
            dto.setPrice(book.getPrice());
            dto.setTotalQuantity(book.getTotalQuantity());
            dto.setAvailableQuantity(book.getAvailableQuantity());
            dto.setStatusText(book.getStatus() == 1 ? "上架" : "下架");
            return dto;
        }).collect(Collectors.toList());
    }
}