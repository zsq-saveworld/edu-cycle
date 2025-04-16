package com.educycle.service.impl;

import com.educycle.DTO.OrderDTO;
import com.educycle.entity.*;
import com.educycle.mapper.GoodsMapper;
import com.educycle.mapper.OrderMapper;
import com.educycle.mapper.UserMapper;
import com.educycle.service.GoodsService;
import com.educycle.service.OrderService;
import com.educycle.service.UserService;
import com.educycle.utils.OrderIdGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired private OrderMapper orderMapper;
    @Autowired private GoodsMapper goodsMapper;
    @Autowired private UserService userService;
    @Autowired private GoodsService goodsService;
    @Autowired private UserMapper userMapper;

    @Override
    @Transactional
    public Order createOrder(String username, OrderDTO orderDTO) {
        User buyer = userService.findByUsername(username);
        Goods goods = goodsService.findById(orderDTO.getGoodsId());

        if (!"ON_SALE".equals(goods.getStatus())) {
            throw new RuntimeException("商品当前不可购买");
        }
        // 校验不能购买自己的商品
        if (goods.getUserId().equals(buyer.getUserId())) {
            throw new RuntimeException("不能购买自己发布的商品");
        }
        Order order = new Order();
        order.setOrderId(OrderIdGenerator.generate());
        order.setBuyerId(buyer.getUserId());
        order.setGoodsId(goods.getGoodsId());
        order.setAmount(orderDTO.getAmount());
        order.setDorm(orderDTO.getDorm());
        order.setPhone(orderDTO.getPhone());
        order.setRemark(orderDTO.getRemark());
        order.setStatus("TRADING");

        orderMapper.insert(order);

        // 更新商品状态为交易中
        goodsService.updateStatus(goods.getUserId().toString(), goods.getGoodsId(), "TRADING");

        return order;
    }

    @Override
    public List<Order> getOrdersByUser(String username) {
        User user = userService.findByUsername(username);
        List<Order> orders = orderMapper.selectOrdersByUserId(user.getUserId());

        orders.forEach(order -> {
            order.setGoods(goodsMapper.selectById(order.getGoodsId()));
            order.setSeller(userMapper.selectById(order.getGoods().getUserId()));
            order.setBuyer(userMapper.selectById(order.getBuyerId()));
        });

        return orders;
    }

    @Override
    @Transactional
    public void completeOrder(String username, String orderId) {
        Order order = orderMapper.selectById(orderId);
        User user = userService.findByUsername(username);

        if (!order.getBuyerId().equals(user.getUserId())) {
            throw new RuntimeException("无权操作此订单");
        }

        order.setStatus("COMPLETED");
        orderMapper.updateById(order);

        // 更新商品状态为已售出
        goodsService.updateStatus(
                order.getGoods().getUserId().toString(),
                order.getGoodsId(),
                "SOLD"
        );
    }
}