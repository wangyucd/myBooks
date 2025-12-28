package com.mybooks.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mybooks.entity.Category;
import com.mybooks.mapper.CategoryMapper;
import com.mybooks.service.CategoryService;
import org.springframework.stereotype.Service;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {
}