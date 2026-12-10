package org.zerock.board.service;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.zerock.board.entity.DmMessage;
import org.zerock.board.entity.Member;
import org.zerock.board.repository.DmMessageRepository;
import org.zerock.board.repository.MemberRepository;

import java.util.List;

// Spring AI의 ChatMemoryRepository(대화 저장소)를 JPA로 직접 구현
// → ChatMemory가 대화를 읽고 쓸 때 MariaDB의 tbl_dm_message 테이블을 사용한다.
@Component
@RequiredArgsConstructor
public class JpaChatMemoryRepository implements ChatMemoryRepository {

    private final DmMessageRepository dmMessageRepository;
    private final MemberRepository memberRepository;

    @Override
    @Transactional(readOnly = true)
    public List<String> findConversationIds() {
        return dmMessageRepository.findConversationIds();
    }

    // DB의 대화 → Spring AI 메시지(UserMessage / AssistantMessage)
    @Override
    @Transactional(readOnly = true)
    public List<Message> findByConversationId(String conversationId) {
        return dmMessageRepository.findByConversationIdOrderByMnoAsc(conversationId).stream()
                .map(m -> "ASSISTANT".equals(m.getRole())
                        ? (Message) new AssistantMessage(m.getContent())
                        : new UserMessage(m.getContent()))
                .toList();
    }

    // ChatMemory는 "최근 20개 창"을 통째로 넘겨준다 → 지우고 다시 저장
    @Override
    @Transactional
    public void saveAll(String conversationId, List<Message> messages) {
        dmMessageRepository.deleteConversation(conversationId);

        Member writer = memberRepository.getReferenceById(writerOf(conversationId));
        List<DmMessage> rows = messages.stream()
                .filter(m -> m.getMessageType() == MessageType.USER || m.getMessageType() == MessageType.ASSISTANT)
                .map(m -> DmMessage.builder()
                        .conversationId(conversationId)
                        .writer(writer)
                        .role(m.getMessageType() == MessageType.USER ? "USER" : "ASSISTANT")
                        .content(m.getText() == null ? "" : m.getText())
                        .build())
                .toList();
        dmMessageRepository.saveAll(rows);
    }

    @Override
    @Transactional
    public void deleteByConversationId(String conversationId) {
        dmMessageRepository.deleteConversation(conversationId);
    }

    // 대화방 ID = 방문자ID + "|" + 캐릭터 이메일
    public static String conversationId(String visitorId, String writerEmail) {
        return visitorId + "|" + writerEmail;
    }

    private static String writerOf(String conversationId) {
        return conversationId.substring(conversationId.indexOf('|') + 1);
    }
}
