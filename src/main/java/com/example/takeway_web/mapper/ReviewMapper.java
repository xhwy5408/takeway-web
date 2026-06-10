package com.example.takeway_web.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.takeway_web.model.Review;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ReviewMapper extends BaseMapper<Review> {

    /**
     * 分页查询评价列表（LEFT JOIN users 获取用户名），支持关键字搜索和排序
     */
    IPage<Review> selectPageWithUser(Page<Review> page,
                                     @Param("keyword") String keyword,
                                     @Param("orderBy") String orderBy);

    /**
     * 根据 ID 查询单条评价（含用户名）
     */
    Review selectByIdWithUser(@Param("id") Integer id);
}
