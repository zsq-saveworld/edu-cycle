package com.educycle.service;

import com.educycle.DTO.OrderDTO;
import com.educycle.entity.Order;
import java.util.List;

public interface OrderService {
    Order createOrder(String username, OrderDTO orderDTO);
    List<Order> getOrdersByUser(String username);
    void completeOrder(String username, String orderId);
}