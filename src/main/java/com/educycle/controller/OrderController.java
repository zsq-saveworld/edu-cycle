package com.educycle.controller;

import com.educycle.DTO.OrderDTO;
import com.educycle.entity.Order;
import com.educycle.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired private OrderService orderService;

    @PostMapping
    public ResponseEntity<?> createOrder(
            Authentication authentication,
            @RequestBody OrderDTO orderDTO
    ) {
        String username = authentication.getName();
        Order order = orderService.createOrder(username, orderDTO);
        return ResponseEntity.ok(Map.of(
                "code", 200,
                "message", "订单创建成功",
                "data", order
        ));
    }

    @GetMapping("/my")
    public ResponseEntity<List<Order>> getMyOrders(Authentication authentication) {
        String username = authentication.getName();
        return ResponseEntity.ok(orderService.getOrdersByUser(username));
    }

    @PutMapping("/complete/{orderId}")
    public ResponseEntity<?> completeOrder(
            Authentication authentication,
            @PathVariable String orderId
    ) {
        String username = authentication.getName();
        orderService.completeOrder(username, orderId);
        return ResponseEntity.ok(Map.of(
                "code", 200,
                "message", "订单已完成"
        ));
    }
}