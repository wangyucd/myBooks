package com.mybooks.dto;

import lombok.Data;

@Data
public class BorrowQuery {
    private Long userId;
    private String status;
}