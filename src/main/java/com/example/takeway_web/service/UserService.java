package com.example.takeway_web.service;

import com.example.takeway_web.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public void register(String username, String password) {
        String sql = "INSERT INTO users (username, password) VALUES (?, ?)";
        jdbcTemplate.update(sql, username, encoder.encode(password));
    }

    public User login(String username, String rawPassword) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try {
            User user = jdbcTemplate.queryForObject(sql,
                (rs, rowNum) -> new User(
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("password")
                ),
                username
            );
            if (user != null && encoder.matches(rawPassword, user.getPassword())) {
                return user;
            }
        } catch (Exception e) {
            // 用户不存在或其他数据库异常，统一返回 null
        }
        return null;
    }

    public boolean isUsernameExists(String username) {
        String sql = "SELECT count(*) FROM users WHERE username = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, username);
        return count != null && count > 0;
    }
}
