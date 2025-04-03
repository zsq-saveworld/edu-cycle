package com.educycle.controller;

import com.educycle.entity.Goods;
import com.educycle.service.GoodsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/goods")
public class GoodsController {

    @Autowired
    private GoodsService goodsService;

    @GetMapping("/my")
    public ResponseEntity<List<Goods>> getMyGoods(Authentication authentication) {
        String username = authentication.getName();
        List<Goods> goodsList = goodsService.findByUsername(username);
        return ResponseEntity.ok(goodsList);
    }
}