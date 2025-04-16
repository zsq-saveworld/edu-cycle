package com.educycle.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.educycle.entity.Goods;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface GoodsMapper extends BaseMapper<Goods> {
    @Select("select image_url from goods_image where goods_id =#{goodsId} order by image_id")
    List<String> findImagesByGoodsId(@Param("goodsId") Integer goodsId);

    @Insert("INSERT INTO goods_image(goods_id, image_url) VALUES(#{goodsId}, #{imageUrl})")
    int insertGoodsImage(@Param("goodsId") Integer goodsId, @Param("imageUrl") String imageUrl);

    @Delete("DELETE FROM goods_image WHERE goods_id = #{goodsId}")
    int deleteImagesByGoodsId(@Param("goodsId") Integer goodsId);


    int updateStatus(
            @Param("userId") String userId,
            @Param("goodsId") Integer goodsId,
            @Param("newStatus") String newStatus
    );
}
