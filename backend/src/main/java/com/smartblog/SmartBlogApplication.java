package com.smartblog;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.smartblog.mapper")
public class SmartBlogApplication {
    public static void main(String[] args) {
        SpringApplication.run(SmartBlogApplication.class, args);
    }
}
