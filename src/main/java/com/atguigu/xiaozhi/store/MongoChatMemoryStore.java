package com.atguigu.xiaozhi.store;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageDeserializer;
import dev.langchain4j.data.message.ChatMessageSerializer;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
@RequiredArgsConstructor
public class MongoChatMemoryStore implements ChatMemoryStore {

    private static final String COLLECTION = "xiaozhi_chat_memory";
    private final MongoTemplate mongoTemplate;

    @Override
    public List<ChatMessage> getMessages(Object memoryId) {
        Document stored = mongoTemplate.findById(String.valueOf(memoryId), Document.class, COLLECTION);
        if (stored == null || stored.getString("messages") == null) {
            return Collections.emptyList();
        }
        return ChatMessageDeserializer.messagesFromJson(stored.getString("messages"));
    }

    @Override
    public void updateMessages(Object memoryId, List<ChatMessage> messages) {
        Query query = Query.query(Criteria.where("_id").is(String.valueOf(memoryId)));
        Update update = new Update().set("messages", ChatMessageSerializer.messagesToJson(messages));
        mongoTemplate.upsert(query, update, COLLECTION);
    }

    @Override
    public void deleteMessages(Object memoryId) {
        Query query = Query.query(Criteria.where("_id").is(String.valueOf(memoryId)));
        mongoTemplate.remove(query, COLLECTION);
    }
}
