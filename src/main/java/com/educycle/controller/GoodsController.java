package com.educycle.controller;

import com.educycle.entity.Goods;
import com.educycle.service.GoodsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/goods")
public class GoodsController {

    @Autowired
    private GoodsService goodsService;

    // 添加status请求参数
    @GetMapping("/my")
    public ResponseEntity<List<Goods>> getMyGoods(
            Authentication authentication,
            @RequestParam(required = false) String status  // 新增筛选参数
    ) {
        String username = authentication.getName();
        List<Goods> goodsList = goodsService.findByUsernameAndStatus(username, status);
        return ResponseEntity.ok(goodsList);
    }

    @GetMapping("/random")
    public ResponseEntity<List<Goods>> getRandomGoods(
            @RequestParam(defaultValue = "5") int count
    ) {
        List<Goods> goodsList = goodsService.findRandomGoods(count);
        return ResponseEntity.ok(goodsList);
    }

    @GetMapping("/all")
    public ResponseEntity<List<Goods>> getAllGoods(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        List<Goods> goodsList = goodsService.findAllGoods(category, keyword, page, size);
        return ResponseEntity.ok(goodsList);
    }
}