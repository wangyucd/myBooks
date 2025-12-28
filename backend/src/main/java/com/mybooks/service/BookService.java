package com.mybooks.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mybooks.dto.BookExportDTO;
import com.mybooks.dto.BookQuery;
import com.mybooks.entity.Book;

import java.util.List;

/**
 * 图书服务接口
 * <p>
 * 提供图书相关的业务逻辑处理,包括图书查询、详情获取、导出等
 * </p>
 *
 * @author mybooks
 * @since 1.0.0
 */
public interface BookService extends IService<Book> {

    /**
     * 分页查询图书列表
     * <p>
     * 支持关键字搜索、分类筛选、状态筛选
     * </p>
     *
     * @param page  分页参数
     * @param query 查询条件
     * @return 分页图书列表
     */
    IPage<Book> getBookList(Page<Book> page, BookQuery query);

    /**
     * 获取图书详情
     * <p>
     * 根据图书 ID 查询图书详细信息
     * </p>
     *
     * @param id 图书 ID
     * @return 图书详情
     * @throws com.mybooks.exception.BusinessException 当图书不存在时抛出
     */
    Book getBookDetail(Long id);

    /**
     * 导出图书数据
     * <p>
     * 根据查询条件导出图书数据为 Excel 文件
     * </p>
     *
     * @param query 查询条件（分类、状态等）
     * @return 图书导出数据列表
     */
    List<BookExportDTO> exportBooks(BookQuery query);
}