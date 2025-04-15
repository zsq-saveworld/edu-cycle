package com.educycle.service;

import com.educycle.DTO.GoodsDTO;
import com.educycle.entity.Goods;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface GoodsService {
    // 原始方法保留（如果有其他代码依赖）
    List<Goods> findByUsername(String username);

    // 新增带状态筛选的方法
    List<Goods> findByUsernameAndStatus(String username, String status);

    List<Goods> findRandomGoods(int count);

    List<Goods> findAllGoods(String category, String keyword, int page, int size);
    Goods publishGoods(String username, GoodsDTO goodsDTO);

    // 接口新增方法
    Goods findByIdAndUsername(Integer id, String username);
    Goods updateGoods(String username, GoodsDTO goodsDTO, List<MultipartFile> images);
    void updateStatus(String username, Integer id, String status);

    void deleteGoods(String username, Integer id);

    Goods findById(Integer id);

    void incrementViewCount(Integer id);
}