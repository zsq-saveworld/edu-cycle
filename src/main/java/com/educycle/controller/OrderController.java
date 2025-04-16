package com.educycle.controller;

import com.educycle.DTO.OrderDTO;
import com.educycle.entity.Order;
import com.educycle.exception.BusinessException;
import com.educycle.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    // 新增POST请求映射
    @PostMapping
    public ResponseEntity<Map<String, Object>> createOrder(
            Authentication authentication,
            @RequestBody OrderDTO orderDTO) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            String username = authentication.getName();
            Order order = orderService.createOrder(username, orderDTO);

            // 构建标准化响应数据
            Map<String, Object> orderData = new LinkedHashMap<>();
            orderData.put("orderId", order.getOrderId());
            orderData.put("amount", order.getAmount().setScale(2, RoundingMode.HALF_UP));
            orderData.put("status", order.getStatus());
            // 安全处理日期
            String createTime = order.getCreatedAt() != null
                    ? new SimpleDateFormat("yyyy-MM-dd HH:mm").format(order.getCreatedAt())
                    : "N/A";
            orderData.put("createTime", createTime);

            response.put("code", 200);
            response.put("message", "订单创建成功");
            response.put("data", orderData);
            return ResponseEntity.ok(response);

        } catch (BusinessException e) {
            response.put("code", e.getCode());
            response.put("message", e.getMessage());
            response.put("data", null);
            return ResponseEntity.badRequest().body(response);

        } catch (Exception e) {
            log.error("订单创建失败: ", e);
            response.put("code", 500);
            response.put("message", "系统繁忙，请稍后重试");
            response.put("data", null);
            return ResponseEntity.internalServerError().body(response);
        }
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
        try {
            String username = authentication.getName();
            orderService.completeOrder(username, orderId);
            return ResponseEntity.ok(Map.of(
                    "code", 200,
                    "message", "订单已完成"
            ));
        } catch (Exception e) {
            return ResponseEntity.status(400).body(Map.of(
                    "code", 400,
                    "message", e.getMessage()
            ));
        }
    }
}