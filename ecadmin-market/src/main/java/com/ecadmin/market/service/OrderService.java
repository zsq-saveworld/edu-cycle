package com.ecadmin.market.service;

import com.ecadmin.market.DTO.OrderDTO;
import com.ecadmin.market.entity.Order;
import java.util.List;

public interface OrderService {
    Order createOrder(String username, OrderDTO orderDTO);
    List<Order> getOrdersByUser(String username);
    void completeOrder(String username, String orderId);
}