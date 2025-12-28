package com.mybooks.dto;

import lombok.Data;

@Data
public class BookQuery {
    private String keyword;
    private Long categoryId;
    private Integer status;
}