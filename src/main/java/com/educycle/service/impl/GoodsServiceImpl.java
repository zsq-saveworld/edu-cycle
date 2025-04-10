package com.educycle.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.educycle.entity.Goods;
import com.educycle.entity.User;
import com.educycle.mapper.GoodsMapper;
import com.educycle.service.GoodsService;
import com.educycle.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class GoodsServiceImpl implements GoodsService {

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private UserService userService;

    // 原始方法改为调用新方法
    @Override
    public List<Goods> findByUsername(String username) {
        return findByUsernameAndStatus(username, null);
    }

    // 新增带状态筛选的方法
    @Override
    public List<Goods> findByUsernameAndStatus(String username, String status) {
        // 获取用户信息
        User user = userService.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        Integer userId = user.getUserId();

        // 构建查询条件
        QueryWrapper<Goods> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);

        // 添加状态筛选条件
        if (StringUtils.hasText(status) && !"all".equalsIgnoreCase(status)) {
            queryWrapper.eq("status", status);
        }

        // 执行查询
        List<Goods> goodsList = goodsMapper.selectList(queryWrapper);

        // 处理图片信息（保持原有逻辑）
        processGoodsImages(goodsList);

        return goodsList;
    }

    // 提取图片处理为独立方法
    private void processGoodsImages(List<Goods> goodsList) {
        goodsList.forEach(goods -> {
            List<String> urls = goodsMapper.findImagesByGoodsId(goods.getGoodsId());
            goods.setImages(urls);
            if (urls != null && !urls.isEmpty()) {
                goods.setMainImage(urls.get(0));
            } else {
                goods.setMainImage("/default-goods.png"); // 设置默认图片
            }
        });
    }

    @Override
    public List<Goods> findRandomGoods(int count) {
        // 获取所有在售商品
        QueryWrapper<Goods> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", "ON_SALE");
        List<Goods> allGoods = goodsMapper.selectList(queryWrapper);

        // 随机打乱列表
        Collections.shuffle(allGoods);

        // 取前count个商品
        List<Goods> randomGoods = allGoods.stream()
                .limit(count)
                .collect(Collectors.toList());

        // 处理图片信息
        processGoodsImages(randomGoods);

        return randomGoods;
    }
    @Override
    public List<Goods> findAllGoods(String category, String keyword, int page, int size) {
        QueryWrapper<Goods> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", "ON_SALE"); // 只显示在售商品

        if (StringUtils.hasText(category)) {
            queryWrapper.eq("category", category);
        }

        if (StringUtils.hasText(keyword)) {
            queryWrapper.like("description", keyword);
        }

        // 分页查询
        Page<Goods> pageInfo = new Page<>(page, size);
        goodsMapper.selectPage(pageInfo, queryWrapper);

        List<Goods> goodsList = pageInfo.getRecords();
        processGoodsImages(goodsList);

        return goodsList;
    }
}