package com.mybooks.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.mybooks.common.Result;
import com.mybooks.entity.Comment;
import com.mybooks.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 评论管理控制器
 * <p>
 * 提供图书评论的增删改查功能
 * </p>
 *
 * @author mybooks
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/comment")
public class CommentController {

    private final CommentService commentService;

    /**
     * 构造函数注入服务
     *
     * @param commentService 评论服务
     */
    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    /**
     * 添加评论
     * <p>
     * 用户对图书进行评论
     * </p>
     *
     * @param comment 评论内容
     * @return 操作结果
     */
    @PostMapping
    public Result<Void> addComment(@Valid @RequestBody Comment comment) {
        Long userId = StpUtil.getLoginIdAsLong();
        comment.setUserId(userId);
        commentService.save(comment);
        return Result.success("评论成功", null);
    }

    /**
     * 获取图书评论列表
     * <p>
     * 查询指定图书的所有评论
     * </p>
     *
     * @param bookId 图书 ID
     * @return 评论列表
     */
    @GetMapping("/book/{bookId}")
    public Result<List<Comment>> getCommentsByBookId(@PathVariable Long bookId) {
        List<Comment> comments = commentService.getCommentsByBookId(bookId);
        return Result.success(comments);
    }

    /**
     * 删除评论(仅管理员)
     * <p>
     * 根据评论 ID 删除评论
     * 只有管理员角色可以访问此接口
     * </p>
     *
     * @param id 评论 ID
     * @return 操作结果
     */
    @SaCheckRole("ADMIN")
    @DeleteMapping("/{id}")
    public Result<Void> deleteComment(@PathVariable Long id) {
        commentService.removeById(id);
        return Result.success("删除成功", null);
    }
}