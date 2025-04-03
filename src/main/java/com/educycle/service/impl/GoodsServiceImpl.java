package com.educycle.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.educycle.entity.Goods;
import com.educycle.entity.User;
import com.educycle.mapper.GoodsMapper;
import com.educycle.service.GoodsService;
import com.educycle.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GoodsServiceImpl  implements GoodsService {
    @Autowired

    private GoodsMapper goodsMapper;
    @Autowired
    private UserService userService;

    public List<Goods> findByUsername(String username) {
        User user = userService.findByUsername(username);
        QueryWrapper<Goods> query = new QueryWrapper<>();
        query.eq("user_id", user.getUserId())
                .orderByDesc("created_at");
        return goodsMapper.selectList(query);
    }
}
