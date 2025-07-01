package com.ecadmin.market.DTO;

import com.ecadmin.market.entity.Goods;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@Data
public class GoodsDTO {
    private Integer goodsId;  // 商品ID字段
    private String category;
    private String description;
    private BigDecimal price;
    private BigDecimal discountPrice;
    private String condition;
    private List<MultipartFile> images;

    public Goods toEntity() {
        Goods goods = new Goods();
        goods.setGoodsId(goodsId);  // 设置商品ID
        goods.setCategory(category);
        goods.setDescription(description);
        goods.setPrice(price);
        goods.setDiscountPrice(discountPrice);
        goods.setCondition(condition);
        return goods;
    }
}