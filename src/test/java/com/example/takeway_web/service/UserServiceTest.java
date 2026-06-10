package com.example.takeway_web.service;

import com.example.takeway_web.model.User;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class UserServiceTest {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    @Order(1)
    @DisplayName("注册用户（密码 BCrypt 加密）")
    void testRegister() {
        userService.register("alice", "password123");
        assertTrue(userService.isUsernameExists("alice"));

        // 验证密码已加密
        UserDetails user = userService.loadUserByUsername("alice");
        assertTrue(user.getPassword().startsWith("$2a$"));
        assertTrue(passwordEncoder.matches("password123", user.getPassword()));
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
    @DisplayName("loadUserByUsername 正确加载用户")
    void testLoadUserSuccess() {
        UserDetails user = userService.loadUserByUsername("alice");
        assertNotNull(user);
        assertEquals("alice", user.getUsername());
        assertTrue(user.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_USER")));
    }

    @Test
    @Order(4)
    @DisplayName("loadUserByUsername 不存在的用户抛异常")
    void testLoadUserNotFound() {
        assertThrows(UsernameNotFoundException.class, () -> {
            userService.loadUserByUsername("ghost");
        });
    }

    @Test
    @Order(5)
    @DisplayName("注册第二个用户验证 BCrypt")
    void testRegisterAnother() {
        userService.register("bob", "secret");
        UserDetails bob = userService.loadUserByUsername("bob");
        assertTrue(passwordEncoder.matches("secret", bob.getPassword()));
        assertFalse(passwordEncoder.matches("wrong", bob.getPassword()));
    }
}
