package com.mybooks;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.mybooks.mapper")
public class MyBooksApplication {

    public static void main(String[] args) {
        SpringApplication.run(MyBooksApplication.class, args);
    }

}