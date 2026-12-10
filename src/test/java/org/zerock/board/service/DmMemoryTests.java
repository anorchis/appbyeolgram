package org.zerock.board.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.zerock.board.entity.DmMessage;
import org.zerock.board.repository.DmMessageRepository;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

// DM 대화 메모리 테스트 (AI 호출 없이 ChatMemory ↔ JPA ↔ MariaDB 저장만 확인)
// @Transactional → 끝나면 롤백되어 DB에 남지 않음
@SpringBootTest
@Transactional
class DmMemoryTests {

    @Autowired
    private ChatMemory chatMemory;

    @Autowired
    private DmMessageRepository dmMessageRepository;

    private final String conversationId =
            JpaChatMemoryRepository.conversationId(UUID.randomUUID().toString(), "woo@appbyeol.com");

    @Test
    @DisplayName("저장 : ChatMemory.add() → tbl_dm_message에 저장")
    void testSave() {
        chatMemory.add(conversationId, List.of(new UserMessage("급식GO가 뭐야?"), new AssistantMessage("급식 앱이야!")));

        List<DmMessage> rows = dmMessageRepository.findByConversationIdOrderByMnoAsc(conversationId);
        rows.forEach(r -> System.out.println(r.getRole() + " : " + r.getContent()));

        assertThat(rows).hasSize(2);
        assertThat(rows.get(0).getRole()).isEqualTo("USER");
        assertThat(rows.get(1).getWriter().getEmail()).isEqualTo("woo@appbyeol.com");
    }

    @Test
    @DisplayName("조회 : ChatMemory.get() → 순서대로 다시 꺼내기")
    void testGet() {
        chatMemory.add(conversationId, List.of(new UserMessage("질문1"), new AssistantMessage("답1")));
        chatMemory.add(conversationId, List.of(new UserMessage("질문2"), new AssistantMessage("답2")));

        List<Message> messages = chatMemory.get(conversationId);

        assertThat(messages).extracting(Message::getText).containsExactly("질문1", "답1", "질문2", "답2");
        assertThat(messages.get(1).getMessageType()).isEqualTo(MessageType.ASSISTANT);
    }

    @Test
    @DisplayName("창 크기 : 최근 20개만 남김 (MessageWindowChatMemory)")
    void testWindow() {
        for (int i = 1; i <= 15; i++) {
            chatMemory.add(conversationId, List.of(new UserMessage("질문" + i), new AssistantMessage("답" + i)));
        }

        List<Message> messages = chatMemory.get(conversationId);

        assertThat(messages).hasSize(20);                              // 30개 중 최근 20개
        assertThat(messages.get(0).getText()).isEqualTo("질문6");       // 1~5번 대화는 밀려남
    }

    @Test
    @DisplayName("삭제 : ChatMemory.clear() → 대화방 비우기")
    void testClear() {
        chatMemory.add(conversationId, List.of(new UserMessage("안녕"), new AssistantMessage("안녕!")));

        chatMemory.clear(conversationId);

        assertThat(chatMemory.get(conversationId)).isEmpty();
    }
}
