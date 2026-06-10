package com.example.takeway_web.service;

import com.example.takeway_web.model.User;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class UserServiceTest {

    @Autowired
    private UserService userService;

    @Test
    @Order(1)
    @DisplayName("注册用户")
    void testRegister() {
        userService.register("alice", "password123");
        assertTrue(userService.isUsernameExists("alice"));
    }

    @Test
    @Order(2)
    @DisplayName("用户名已存在时返回 true")
    void testUsernameExists() {
        assertTrue(userService.isUsernameExists("alice"));
        assertFalse(userService.isUsernameExists("nonexistent"));
    }

    @Test
    @Order(3)
    @DisplayName("正确密码登录成功")
    void testLoginSuccess() {
        User user = userService.login("alice", "password123");
        assertNotNull(user);
        assertEquals("alice", user.getUsername());
    }

    @Test
    @Order(4)
    @DisplayName("错误密码登录失败")
    void testLoginFailWrongPassword() {
        User user = userService.login("alice", "wrongpassword");
        assertNull(user);
    }

    @Test
    @Order(5)
    @DisplayName("不存在的用户登录失败")
    void testLoginFailNonexistentUser() {
        User user = userService.login("ghost", "whatever");
        assertNull(user);
    }

    @Test
    @Order(6)
    @DisplayName("密码以 BCrypt 存储（非明文）")
    void testPasswordIsHashed() {
        userService.register("bob", "secret");
        User bob = userService.login("bob", "secret");
        assertNotNull(bob);
        // BCrypt hash 以 $2a$ 开头
        assertTrue(bob.getPassword().startsWith("$2a$"));
    }
}
