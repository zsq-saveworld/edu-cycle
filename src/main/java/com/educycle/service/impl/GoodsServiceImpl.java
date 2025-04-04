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
        Integer userId = user.getUserId();
       //获取用户基本信息
        List<Goods>goodsList = goodsMapper.selectList(
                new QueryWrapper<Goods>().eq("user_id",userId)
        );
        //图片信息
        goodsList.forEach(goods -> {
            List<String>urls=goodsMapper.findImagesByGoodsId(goods.getGoodsId());
            goods.setImages(urls);
            if(!urls.isEmpty()){
                goods.setMainImage(urls.get(0));
            }
        });
        return goodsList;
    }
}
