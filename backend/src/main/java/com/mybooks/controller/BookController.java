package com.mybooks.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mybooks.common.Result;
import com.mybooks.dto.BookExportDTO;
import com.mybooks.dto.BookQuery;
import com.mybooks.entity.Book;
import com.mybooks.service.BookService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 图书管理控制器
 * <p>
 * 提供图书的增删改查、封面上传、搜索、导出等功能
 * </p>
 *
 * @author mybooks
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/book")
public class BookController {

    private final BookService bookService;

    /**
     * 文件上传路径配置
     */
    @Value("${file.upload.path}")
    private String uploadPath;

    /**
     * 构造函数注入服务
     *
     * @param bookService 图书服务
     */
    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    /**
     * 获取图书列表
     * <p>
     * 支持分页查询、关键字搜索、分类筛选、状态筛选
     * </p>
     *
     * @param current   当前页码,默认为 1
     * @param size      每页大小,默认为 10
     * @param keyword   搜索关键字(可选)
     * @param categoryId 分类 ID(可选)
     * @param status    图书状态(可选)
     * @return 分页图书列表
     */
    @GetMapping("/list")
    public Result<IPage<Book>> getBookList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status) {
        Page<Book> page = new Page<>(current, size);
        BookQuery query = new BookQuery();
        query.setKeyword(keyword);
        query.setCategoryId(categoryId);
        query.setStatus(status);
        IPage<Book> bookPage = bookService.getBookList(page, query);
        return Result.success(bookPage);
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
    @GetMapping("/{id}")
    public Result<Book> getBookDetail(@PathVariable Long id) {
        Book book = bookService.getBookDetail(id);
        return Result.success(book);
    }

    /**
     * 添加图书(仅管理员)
     * <p>
     * 创建新的图书信息
     * 只有管理员角色可以访问此接口
     * </p>
     *
     * @param book 图书信息
     * @return 操作结果
     */
    @SaCheckRole("ADMIN")
    @PostMapping
    public Result<Void> addBook(@Valid @RequestBody Book book) {
        bookService.save(book);
        return Result.success("添加成功", null);
    }

    /**
     * 更新图书信息(仅管理员)
     * <p>
     * 修改图书信息
     * 只有管理员角色可以访问此接口
     * </p>
     *
     * @param id   图书 ID
     * @param book 图书信息
     * @return 操作结果
     */
    @SaCheckRole("ADMIN")
    @PutMapping("/{id}")
    public Result<Void> updateBook(@PathVariable Long id, @Valid @RequestBody Book book) {
        book.setId(id);
        bookService.updateById(book);
        return Result.success("更新成功", null);
    }

    /**
     * 删除图书(仅管理员)
     * <p>
     * 根据图书 ID 删除图书
     * 只有管理员角色可以访问此接口
     * </p>
     *
     * @param id 图书 ID
     * @return 操作结果
     */
    @SaCheckRole("ADMIN")
    @DeleteMapping("/{id}")
    public Result<Void> deleteBook(@PathVariable Long id) {
        bookService.removeById(id);
        return Result.success("删除成功", null);
    }

    /**
     * 上传图书封面(仅管理员)
     * <p>
     * 上传图书封面图片,支持 jpg、png、gif 等格式
     * 只有管理员角色可以访问此接口
     * </p>
     *
     * @param id   图书 ID
     * @param file 封面图片文件
     * @return 包含图片 URL 的响应
     * @throws IOException 文件操作异常
     */
    @SaCheckRole("ADMIN")
    @PostMapping("/{id}/upload-cover")
    public Result<Map<String, String>> uploadCover(@PathVariable Long id, @RequestParam("file") MultipartFile file) throws IOException {
        // 验证文件
        if (file.isEmpty()) {
            return Result.error("文件不能为空");
        }

        // 生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String filename = UUID.randomUUID().toString() + extension;

        // 确保上传目录存在
        Path uploadDir = Paths.get(uploadPath);
        if (!Files.exists(uploadDir)) {
            Files.createDirectories(uploadDir);
        }

        // 保存文件
        Path filePath = uploadDir.resolve(filename);
        file.transferTo(filePath.toFile());

        // 更新图书封面 URL
        String imageUrl = "/uploads/" + filename;
        Book book = new Book();
        book.setId(id);
        book.setCoverImage(imageUrl);
        bookService.updateById(book);

        // 返回图片 URL
        Map<String, String> data = new HashMap<>();
        data.put("url", imageUrl);
        return Result.success("上传成功", data);
    }

    /**
     * 搜索图书
     * <p>
     * 根据关键字搜索图书
     * </p>
     *
     * @param keyword 搜索关键字
     * @param current 当前页码,默认为 1
     * @param size    每页大小,默认为 10
     * @return 分页图书列表
     */
    @GetMapping("/search")
    public Result<IPage<Book>> searchBooks(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<Book> page = new Page<>(current, size);
        BookQuery query = new BookQuery();
        query.setKeyword(keyword);
        IPage<Book> bookPage = bookService.getBookList(page, query);
        return Result.success(bookPage);
    }

    /**
     * 导出图书数据(仅管理员)
     * <p>
     * 根据查询条件导出图书数据为 Excel 文件
     * 支持按分类、状态等条件筛选导出
     * 只有管理员角色可以访问此接口
     * </p>
     *
     * @param categoryId 分类 ID(可选)
     * @param status    图书状态(可选)
     * @param response  HTTP 响应
     * @throws IOException 文件操作异常
     */
    @SaCheckRole("ADMIN")
    @GetMapping("/export")
    public void exportBooks(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status,
            HttpServletResponse response) throws IOException {
        // 构建查询条件
        BookQuery query = new BookQuery();
        query.setCategoryId(categoryId);
        query.setStatus(status);

        // 查询数据
        List<BookExportDTO> books = bookService.exportBooks(query);

        // 生成文件名（包含时间戳）
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String filename = "图书导出_" + timestamp + ".xlsx";

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + URLEncoder.encode(filename, StandardCharsets.UTF_8));

        // 使用 EasyExcel 写入响应流
        EasyExcel.write(response.getOutputStream(), BookExportDTO.class)
                .sheet("图书列表")
                .doWrite(books);
    }
}