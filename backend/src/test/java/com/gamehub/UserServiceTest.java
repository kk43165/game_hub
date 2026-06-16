package com.gamehub;

import com.gamehub.service.UserService;
import com.gamehub.dto.LoginRequest;
import com.gamehub.dto.RegisterRequest;
import com.gamehub.vo.LoginVO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 用户服务单元测试
 */
@SpringBootTest
public class UserServiceTest {

    @Autowired
    private UserService userService;

    @Test
    public void testRegister() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("testuser_" + System.currentTimeMillis());
        request.setPassword("123456");
        request.setEmail("test_" + System.currentTimeMillis() + "@test.com");

        LoginVO vo = userService.register(request);

        assertNotNull(vo);
        assertNotNull(vo.getToken());
        assertEquals(request.getUsername(), vo.getUsername());
    }

    @Test
    public void testLogin() {
        // 先注册
        String username = "loginuser_" + System.currentTimeMillis();
        RegisterRequest regReq = new RegisterRequest();
        regReq.setUsername(username);
        regReq.setPassword("123456");
        userService.register(regReq);

        // 再登录
        LoginRequest loginReq = new LoginRequest();
        loginReq.setUsername(username);
        loginReq.setPassword("123456");

        LoginVO vo = userService.login(loginReq);

        assertNotNull(vo);
        assertNotNull(vo.getToken());
        assertEquals(username, vo.getUsername());
    }

    @Test
    public void testLoginWrongPassword() {
        String username = "wrongpwd_" + System.currentTimeMillis();
        RegisterRequest regReq = new RegisterRequest();
        regReq.setUsername(username);
        regReq.setPassword("123456");
        userService.register(regReq);

        LoginRequest loginReq = new LoginRequest();
        loginReq.setUsername(username);
        loginReq.setPassword("wrongpwd");

        assertThrows(Exception.class, () -> userService.login(loginReq));
    }
}
