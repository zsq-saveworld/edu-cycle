package com.educycle.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.educycle.DTO.GoodsDTO;
import com.educycle.entity.Goods;
import com.educycle.entity.User;
import com.educycle.mapper.GoodsMapper;
import com.educycle.service.GoodsService;
import com.educycle.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class GoodsServiceImpl implements GoodsService {

    @Autowired
    private GoodsMapper goodsMapper;
    @Autowired
    private UserService userService;
    private final String baseUploadDir = "src/assets/goods/";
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
    @Override
    @Transactional
    public Goods publishGoods(String username, GoodsDTO goodsDTO) {
        User user = userService.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        Goods goods = goodsDTO.toEntity();
        goods.setUserId(user.getUserId());
        goods.setStatus("ON_SALE");
        goods.setViewCount(0);
        goods.setCreatedAt(new Date());
        goodsMapper.insert(goods);

        // 传入分类参数
        if (goodsDTO.getImages() != null && !goodsDTO.getImages().isEmpty()) {
            saveGoodsImages(goods.getGoodsId(), goodsDTO.getCategory(), goodsDTO.getImages());
        }

        return goods;
    }


    private void saveGoodsImages(Integer goodsId, String category, List<MultipartFile> images) {
        try {
            // 创建分类目录（如：src/assets/goods/digital/）
            String categoryDir = baseUploadDir + category.toLowerCase() + "/";
            Path dirPath = Paths.get(categoryDir);
            if (!Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
            }

            for (int i = 0; i < images.size(); i++) {
                MultipartFile file = images.get(i);
                String originalFilename = file.getOriginalFilename();
                String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));

                // 生成文件名：商品ID-序号.扩展名（如：1-1.jpg）
                String newFilename = goodsId + "-" + (i + 1) + fileExtension;

                // 保存文件到分类目录
                Path filePath = dirPath.resolve(newFilename);
                Files.copy(file.getInputStream(), filePath);

                // 数据库存储路径格式：/digital/1-1.jpg
                String dbPath = "/" + category.toLowerCase() + "/" + newFilename;
                goodsMapper.insertGoodsImage(goodsId, dbPath);
            }
        } catch (IOException e) {
            throw new RuntimeException("图片保存失败", e);
        }
    }

    @Override
    public Goods findByIdAndUsername(Integer id, String username) {
        User user = userService.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        Goods goods = goodsMapper.selectById(id);
        if (goods == null || !goods.getUserId().equals(user.getUserId())) {
            throw new RuntimeException("商品不存在或无权访问");
        }

        // 处理图片信息
        List<String> urls = goodsMapper.findImagesByGoodsId(goods.getGoodsId());
        goods.setImages(urls);
        if (urls != null && !urls.isEmpty()) {
            goods.setMainImage(urls.get(0));
        }

        return goods;
    }

    @Override
    @Transactional
    public Goods updateGoods(String username, GoodsDTO goodsDTO, List<MultipartFile> images) {
        User user = userService.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 验证商品所有权
        Goods existingGoods = goodsMapper.selectById(goodsDTO.getGoodsId());
        if (existingGoods == null || !existingGoods.getUserId().equals(user.getUserId())) {
            throw new RuntimeException("商品不存在或无权修改");
        }

        // 更新商品信息
        Goods goods = goodsDTO.toEntity();
        goods.setUserId(user.getUserId());
        goods.setStatus(existingGoods.getStatus());
        goods.setCreatedAt(existingGoods.getCreatedAt());
        goods.setViewCount(existingGoods.getViewCount());

        goodsMapper.updateById(goods);

        // 处理新上传的图片
        if (images != null && !images.isEmpty()) {
            // 先删除旧图片
            goodsMapper.deleteImagesByGoodsId(goods.getGoodsId());
            // 保存新图片
            saveGoodsImages(goods.getGoodsId(), goodsDTO.getCategory(), images);
        }

        return goods;
    }

    @Override
    public void updateStatus(String username, Integer id, String status) {
        User user = userService.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        Goods goods = goodsMapper.selectById(id);
        if (goods == null || !goods.getUserId().equals(user.getUserId())) {
            throw new RuntimeException("商品不存在或无权操作");
        }

        // 验证状态转换是否合法
        if (!isValidStatusTransition(goods.getStatus(), status)) {
            throw new RuntimeException("非法的状态转换");
        }

        // 更新状态
        goods.setStatus(status);
        goodsMapper.updateById(goods);
    }

    // 验证状态转换是否合法
    private boolean isValidStatusTransition(String currentStatus, String newStatus) {
        // 定义允许的状态转换
        Map<String, List<String>> allowedTransitions = Map.of(
                "ON_SALE", List.of("TRADING", "OFF_SHELF"),
                "TRADING", List.of("SOLD"),
                "OFF_SHELF", List.of("ON_SALE")
        );

        return allowedTransitions.getOrDefault(currentStatus, List.of())
                .contains(newStatus);
    }
}