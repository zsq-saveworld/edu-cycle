package com.educycle.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.educycle.DTO.GoodsDTO;
import com.educycle.entity.Goods;
import com.educycle.entity.User;
import com.educycle.mapper.GoodsMapper;
import com.educycle.service.GoodsService;
import com.educycle.service.UserService;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.PutObjectRequest;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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
    
    // 注入OSS配置
    @Value("${oss.endpoint}")
    private String endpoint;
    
    @Value("${oss.access-key-id}")
    private String accessKeyId;
    
    @Value("${oss.access-key-secret}")
    private String accessKeySecret;
    
    @Value("${oss.bucket}")
    private String bucket;
    
    @Value("${oss.base-url}")
    private String baseUrl;

    @Override
    public List<Goods> findByUsername(String username) {
        return findByUsernameAndStatus(username, null);
    }

    // 带状态筛选的方法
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

        // 状态筛选条件
        if (StringUtils.hasText(status) && !"all".equalsIgnoreCase(status)) {
            queryWrapper.eq("status", status);
        }

        // 执行查询
        List<Goods> goodsList = goodsMapper.selectList(queryWrapper);

        // 处理图片信息（保持原有逻辑）
        processGoodsImages(goodsList);

        return goodsList;
    }

    // 商品主图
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
        // 删除旧图片（数据库记录）
        goodsMapper.deleteImagesByGoodsId(goodsId);
        
        if (images == null || images.isEmpty()) {
            return;
        }
        
        // 创建OSS客户端实例
        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
        
        try {
            for (MultipartFile file : images) {
                if (file.isEmpty()) {
                    continue;
                }
                
                // 获取文件扩展名
                String ext = FilenameUtils.getExtension(file.getOriginalFilename());
                // 生成随机文件名
                String filename = UUID.randomUUID() + "." + ext;
                // 构建OSS对象名称: 分类目录/文件名
                String objectName = "goods/" + category.toLowerCase() + "/" + filename;
                
                // 上传文件到OSS
                PutObjectRequest putObjectRequest = new PutObjectRequest(bucket, objectName, file.getInputStream());
                ossClient.putObject(putObjectRequest);
                
                // 构建完整的图片URL
                String imageUrl = baseUrl + objectName;
                // 保存图片URL到数据库
                goodsMapper.insertGoodsImage(goodsId, imageUrl);
            }
        } catch (IOException e) {
            throw new RuntimeException("图片上传到OSS失败", e);
        } finally {
            // 关闭OSS客户端
            if (ossClient != null) {
                ossClient.shutdown();
            }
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
        Goods goods = goodsMapper.selectById(id);
        if (!isValidStatusTransition(goods.getStatus(), status)) {
            throw new RuntimeException("非法状态转换: " + goods.getStatus() + " -> " + status);
        }
        goods.setStatus(status);
        goodsMapper.updateById(goods);
    }

    // 验证状态转换是否合法
    private boolean isValidStatusTransition(String currentStatus, String newStatus) {
        Map<String, List<String>> allowedTransitions = Map.of(
                "ON_SALE", List.of("TRADING", "SOLD"), // 下架即标记为已售出
                "TRADING", List.of("SOLD", "ON_SALE"),
                "SOLD", List.of("ON_SALE")
        );
        return allowedTransitions.getOrDefault(currentStatus, List.of()).contains(newStatus);
    }


    @Override
    @Transactional
    public void deleteGoods(String username, Integer id) {
        User user = userService.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        Goods goods = goodsMapper.selectById(id);
        if (goods == null || !goods.getUserId().equals(user.getUserId())) {
            throw new RuntimeException("商品不存在或无权删除");
        }

        // 先删除图片记录
        goodsMapper.deleteImagesByGoodsId(id);
        // 再删除商品
        goodsMapper.deleteById(id);
    }

    @Override
    public Goods findById(Integer id) {
        Goods goods = goodsMapper.selectById(id);
        if (goods == null) {
            throw new RuntimeException("商品不存在");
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
    public void incrementViewCount(Integer id) {
        return;
    }

}