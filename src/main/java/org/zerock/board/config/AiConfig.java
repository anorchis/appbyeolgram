package org.zerock.board.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.zerock.board.service.JpaChatMemoryRepository;

// Spring AI 설정
// - ChatClient : ChatModel(Upstage Solar)을 감싼 대화용 클라이언트
// - ChatMemory : 대화방마다 최근 20개 메시지를 기억 (저장소 = JPA → MariaDB)
@Configuration
public class AiConfig {

    public static final int MEMORY_SIZE = 20;

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder.build();
    }

    @Bean
    public ChatMemory chatMemory(JpaChatMemoryRepository jpaChatMemoryRepository) {
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(jpaChatMemoryRepository)
                .maxMessages(MEMORY_SIZE)
                .build();
    }
}
