package com.educycle.service;

import com.educycle.entity.Goods;

import java.util.List;

public interface  GoodsService {
    List<Goods> findByUsername(String username);
}
