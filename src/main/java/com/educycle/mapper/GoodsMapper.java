package com.educycle.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.educycle.entity.Goods;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GoodsMapper extends BaseMapper<Goods> {
}