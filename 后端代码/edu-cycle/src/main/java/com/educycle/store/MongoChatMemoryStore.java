package com.educycle.store;

import com.educycle.bean.ChatMessages;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageDeserializer;
import dev.langchain4j.data.message.ChatMessageSerializer;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import java.util.LinkedList;
import java.util.List;
@Component
public class MongoChatMemoryStore implements ChatMemoryStore {
    @Autowired
    private MongoTemplate mongoTemplate;
    @Override
    public List<ChatMessage> getMessages(Object memoryId) {
        // 创建查询条件，根据 _id 字段查找文档
        Criteria criteria = Criteria.where("memoryId").is(memoryId);
        // 将查询条件封装成 Query 对象
        Query query = new Query(criteria);
        ChatMessages chatMessages = mongoTemplate.findOne(query,ChatMessages.class);
        if (chatMessages == null){
            return new LinkedList<>();
        }
        String contentJson = chatMessages.getContent();
        return ChatMessageDeserializer.messagesFromJson(contentJson);
    }

    @Override
    public void updateMessages(Object memoryId, List<ChatMessage> list) {
        // 创建查询条件，根据 _id 字段查找文档
        Criteria criteria = Criteria.where("memoryId").is(memoryId);
        // 将查询条件封装成 Query 对象
        Query query = new Query(criteria);
        // 创建更新对象，用于设置要更新的字段和值
        Update update = new Update();
        // 设置更新内容：将 content 字段更新为 "更新后的内容"

        update.set("content", ChatMessageSerializer.messagesToJson(list));
        // 执行 upsert 操作（如果文档存在则更新，否则插入新文档）
        mongoTemplate.upsert(query, update, ChatMessages.class);
    }

    @Override
    public void deleteMessages(Object memoryId) {
        Criteria criteria = Criteria.where("memoryId").is(memoryId);
        Query query = new Query(criteria);
        mongoTemplate.remove(query,ChatMessages.class);
    }
}
