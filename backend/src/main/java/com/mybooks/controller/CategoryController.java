package com.mybooks.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mybooks.common.Result;
import com.mybooks.entity.Category;
import com.mybooks.service.CategoryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 分类管理控制器
 * <p>
 * 提供图书分类的增删改查功能
 * </p>
 *
 * @author mybooks
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/category")
public class CategoryController {

    private final CategoryService categoryService;

    /**
     * 构造函数注入服务
     *
     * @param categoryService 分类服务
     */
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /**
     * 获取分类列表
     * <p>
     * 查询所有图书分类,按排序字段升序排列
     * </p>
     *
     * @return 分类列表
     */
    @GetMapping("/list")
    public Result<List<Category>> getCategoryList() {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Category::getSortOrder);
        List<Category> categories = categoryService.list(wrapper);
        return Result.success(categories);
    }

    /**
     * 添加分类(仅管理员)
     * <p>
     * 创建新的图书分类
     * 只有管理员角色可以访问此接口
     * </p>
     *
     * @param category 分类信息
     * @return 操作结果
     */
    @SaCheckRole("ADMIN")
    @PostMapping
    public Result<Void> addCategory(@RequestBody Category category) {
        categoryService.save(category);
        return Result.success("添加成功", null);
    }

    /**
     * 更新分类(仅管理员)
     * <p>
     * 修改图书分类信息
     * 只有管理员角色可以访问此接口
     * </p>
     *
     * @param id       分类 ID
     * @param category 分类信息
     * @return 操作结果
     */
    @SaCheckRole("ADMIN")
    @PutMapping("/{id}")
    public Result<Void> updateCategory(@PathVariable Long id, @RequestBody Category category) {
        category.setId(id);
        categoryService.updateById(category);
        return Result.success("更新成功", null);
    }

    /**
     * 删除分类(仅管理员)
     * <p>
     * 根据分类 ID 删除分类
     * 只有管理员角色可以访问此接口
     * </p>
     *
     * @param id 分类 ID
     * @return 操作结果
     */
    @SaCheckRole("ADMIN")
    @DeleteMapping("/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        categoryService.removeById(id);
        return Result.success("删除成功", null);
    }
}