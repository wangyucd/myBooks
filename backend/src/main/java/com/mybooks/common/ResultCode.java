package com.mybooks.common;

import lombok.Getter;

@Getter
public enum ResultCode {
    SUCCESS(200, "操作成功"),
    ERROR(500, "操作失败"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),

    USER_NOT_FOUND(1001, "用户不存在"),
    USER_ALREADY_EXISTS(1002, "用户已存在"),
    PASSWORD_ERROR(1003, "密码错误"),
    TOKEN_INVALID(1004, "令牌无效"),
    TOKEN_EXPIRED(1005, "令牌已过期"),

    BOOK_NOT_FOUND(2001, "图书不存在"),
    BOOK_NOT_AVAILABLE(2002, "图书不可借阅"),
    BOOK_ALREADY_BORROWED(2003, "图书已被借阅"),

    BORROW_LIMIT_EXCEEDED(3001, "借阅数量超限"),
    BORROW_RECORD_NOT_FOUND(3002, "借阅记录不存在"),
    BORROW_ALREADY_RETURNED(3003, "图书已归还"),

    CATEGORY_NOT_FOUND(4001, "分类不存在"),
    CATEGORY_HAS_BOOKS(4002, "分类下有图书,无法删除"),

    COMMENT_NOT_FOUND(5001, "评论不存在");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}