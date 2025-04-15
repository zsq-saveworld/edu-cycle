package com.educycle.controller;

import com.educycle.DTO.GoodsDTO;
import com.educycle.entity.Goods;
import com.educycle.service.GoodsService;
import com.educycle.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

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

    @PostMapping("/publish")
    public ResponseEntity<?> publishGoods(
            Authentication authentication,
            @RequestPart("goods") GoodsDTO goodsDTO,
            @RequestPart("images") List<MultipartFile> images) {
        String username = authentication.getName();
        goodsDTO.setImages(images);
        Goods goods = goodsService.publishGoods(username, goodsDTO);
        return ResponseEntity.ok(Map.of(
                "code", 200,
                "message", "商品发布成功",
                "data", goods
        ));
    }
    // 获取单个商品详情
    @GetMapping("/{id}")
    public ResponseEntity<Goods> getGoodsDetail(
            @PathVariable Integer id
    ) {

        Goods goods = goodsService.findById(id);
        return ResponseEntity.ok(goods);
    }

    // 更新商品信息
    @PutMapping("/update")
    public ResponseEntity<?> updateGoods(
            Authentication authentication,
            @RequestPart("goods") GoodsDTO goodsDTO,
            @RequestPart(value = "images", required = false) List<MultipartFile> images
    ) {
        String username = authentication.getName();
        // 确保DTO中有goodsId
        if (goodsDTO.getGoodsId() == null) {
            return ResponseEntity.badRequest().body(Map.of(
                    "code", 400,
                    "message", "商品ID不能为空"
            ));
        }
        Goods goods = goodsService.updateGoods(username, goodsDTO, images);
        return ResponseEntity.ok(Map.of(
                "code", 200,
                "message", "商品更新成功",
                "data", goods
        ));
    }

    // 更新商品状态
    @PutMapping("/status/{id}")
    public ResponseEntity<?> updateStatus(
            @PathVariable Integer id,
            @RequestBody Map<String, String> body
    ) {
        String status = body.get("status");
        // 确保只允许 ON_SALE -> SOLD 或 TRADING -> SOLD
        goodsService.updateStatus(SecurityUtils.getCurrentUsername(), id, status);
        return ResponseEntity.ok(Map.of("code", 200, "message", "操作成功"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteGoods(
            @PathVariable Integer id,
            Authentication authentication
    ) {
        String username = authentication.getName();
        goodsService.deleteGoods(username, id);
        return ResponseEntity.ok(Map.of(
                "code", 200,
                "message", "商品删除成功"
        ));
    }

    @PutMapping("/viewCount/{id}")
    public ResponseEntity<?> updateViewCount(@PathVariable Integer id) {
        goodsService.incrementViewCount(id);
        return ResponseEntity.ok().build();
    }
}