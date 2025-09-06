package com.educycle.controller;

import com.educycle.assistant.AiAgent;
import com.educycle.bean.ChatForm;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@Tag(name="AI")
@RestController
@RequestMapping("/ai")
public class AiController {
    @Autowired
    private AiAgent aiAgent;
    @Operation(summary = "对话")
    @PostMapping( value = "/chat", produces = "text/stream;charset=utf-8")
    /*public String chat(@RequestBody ChatForm chatForm){*/
    public Flux<String> chat(@RequestBody ChatForm chatForm){
        return aiAgent.chat(chatForm.getMemoryId(),chatForm.getMessage());
    }
}
