package org.zerock.board.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.zerock.board.entity.DmMessage;

import java.util.List;

public interface DmMessageRepository extends JpaRepository<DmMessage, Long> {

    // 쿼리 메서드: 한 대화방의 메시지를 오래된 순서대로
    List<DmMessage> findByConversationIdOrderByMnoAsc(String conversationId);

    // JPQL: 저장된 대화방 ID 목록
    @Query("select distinct m.conversationId from DmMessage m")
    List<String> findConversationIds();

    // JPQL 벌크 삭제: 한 대화방 전체 지우기
    @Modifying
    @Query("delete from DmMessage m where m.conversationId = :conversationId")
    int deleteConversation(@Param("conversationId") String conversationId);
}
