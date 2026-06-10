package com.example.takeway_web.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.takeway_web.model.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
