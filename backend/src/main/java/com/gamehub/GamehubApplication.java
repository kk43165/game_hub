package com.gamehub;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * GameHub 应用启动类
 *
 * @author GameHub
 * @since 2026-06-12
 */
@SpringBootApplication
@MapperScan("com.gamehub.mapper")
public class GamehubApplication {

    public static void main(String[] args) {
        SpringApplication.run(GamehubApplication.class, args);
        System.out.println("====================================");
        System.out.println("  GameHub API 启动成功！");
        System.out.println("  Swagger 文档: http://localhost:8080/doc.html");
        System.out.println("====================================");
    }
}
