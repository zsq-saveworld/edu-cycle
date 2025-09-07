package com.educycle.tools;

import com.educycle.DTO.OrderDTO;
import com.educycle.entity.Goods;
import com.educycle.entity.Order;
import com.educycle.entity.User;
import com.educycle.service.GoodsService;
import com.educycle.service.OrderService;
import com.educycle.service.UserService;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ShopTools {
    @Autowired
    private GoodsService goodsService;
    @Autowired
    private OrderService orderService;
    @Autowired
    private UserService userService;

    @Tool(name = "查询用户信息", value = "根据用户名查询用户的详细信息")
    public User getCurrentUserInfo(@P("用户名") String username) {
        return userService.findByUsername(username);
    }

    @Tool(name = "查询用户订单", value = "根据用户名查询用户的所有订单")
    public List<Order> getCurrentUserOrders(@P("用户名") String username) {
        return orderService.getOrdersByUser(username);
    }

    @Tool(name = "查询商品信息", value = "根据商品ID查询商品详细信息")
    public Goods getGoodsInfo(@P("商品ID") Integer goodsId) {
        return goodsService.findById(goodsId);
    }

    @Tool(name = "查询随机商品", value = "随机获取指定数量的商品")
    public List<Goods> getRandomGoods(@P("数量") int count) {
        return goodsService.findRandomGoods(count);
    }

    @Tool(name = "搜索商品", value = "根据关键词和分类搜索商品")
    public List<Goods> searchGoods(
            @P(value = "关键词", required = false) String keyword,
            @P(value = "分类", required = false) String category) {
        return goodsService.findAllGoods(category, keyword, 1, 10);
    }

    @Tool(name = "查询用户商品", value = "查询指定用户发布的商品")
    public List<Goods> getCurrentUserGoods(@P("用户名") String username) {
        return goodsService.findByUsername(username);
    }

    @Tool(name = "查询用户商品按状态", value = "查询指定用户指定状态的商品")
    public List<Goods> getCurrentUserGoodsByStatus(@P("用户名") String username, @P("状态") String status) {
        return goodsService.findByUsernameAndStatus(username, status);
    }
}