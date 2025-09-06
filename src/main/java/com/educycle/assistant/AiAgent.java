package com.educycle.assistant;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;
import reactor.core.publisher.Flux;

import static dev.langchain4j.service.spring.AiServiceWiringMode.EXPLICIT;

    @AiService(wiringMode = EXPLICIT,
                /*chatModel = "qwenChatModel",*/
                streamingChatModel = "qwenStreamingChatModel",
                chatMemoryProvider = "chatMemoryProviderAi",
                tools="appointmentTools",
                contentRetriever = "contentRetrieverAiPincone"
    )
    public interface AiAgent {
        @SystemMessage(fromResource = "xiaozhi-prompt-template.txt")
        /*String chat(@MemoryId Long memoryId, @UserMessage String userMessage);*/
        Flux<String> chat(@MemoryId Long memoryId, @UserMessage String userMessage);
    }
