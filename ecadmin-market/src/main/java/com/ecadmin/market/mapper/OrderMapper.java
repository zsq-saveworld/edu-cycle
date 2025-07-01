package com.ecadmin.market.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecadmin.market.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;
@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    @Select("SELECT o.*, g.user_id as seller_id " +
            "FROM orders o " +
            "JOIN goods g ON o.goods_id = g.goods_id " +
            "WHERE o.buyer_id = #{userId} OR g.user_id = #{userId} " +
            "ORDER BY o.created_at DESC")
    List<Order> selectOrdersByUserId(@Param("userId") Integer userId);

    @Select("SELECT * FROM orders WHERE order_id = #{orderId}")
    Order selectByOrderId(@Param("orderId") String orderId);
}