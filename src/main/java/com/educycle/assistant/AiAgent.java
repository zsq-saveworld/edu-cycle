package com.educycle.assistant;

import com.educycle.entity.Goods;
import com.educycle.entity.Order;
import com.educycle.entity.User;
import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;
import reactor.core.publisher.Flux;

import java.util.List;

import static dev.langchain4j.service.spring.AiServiceWiringMode.EXPLICIT;

    @AiService(wiringMode = EXPLICIT,
                /*chatModel = "qwenChatModel",*/
                streamingChatModel = "qwenStreamingChatModel",
                chatMemoryProvider = "chatMemoryProviderAi",
                tools="shopTools",
                contentRetriever = "contentRetrieverAiPincone"
    )
    public interface AiAgent {
        @SystemMessage(fromResource = "cc-prompt-template.txt")
        /*String chat(@MemoryId Long memoryId, @UserMessage String userMessage);*/
        Flux<String> chat(@MemoryId Long memoryId, @UserMessage String userMessage);

        @SystemMessage("""
            你是一个购物助手，根据用户信息和历史订单，推荐合适的商品。
            回答时请简洁明了，直接给出推荐理由和商品信息。
            """)
        List<Goods> recommendGoods(User user, List<Order> historyOrders);
    }
