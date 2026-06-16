package com.gamehub;

import com.gamehub.controller.GameController;
import com.gamehub.controller.AuthController;
import com.gamehub.controller.NewsController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Spring Boot 集成测试
 * 验证所有核心 Bean 能够正常加载
 */
@SpringBootTest
public class ApplicationTest {

    @Autowired
    private GameController gameController;

    @Autowired
    private AuthController authController;

    @Autowired
    private NewsController newsController;

    @Test
    public void contextLoads() {
        // 验证 Spring 上下文能够正常加载
        assertNotNull(gameController);
        assertNotNull(authController);
        assertNotNull(newsController);
    }
}
