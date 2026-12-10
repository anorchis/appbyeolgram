package org.zerock.board.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.*;

// DM 대화 한 줄 (사용자 질문 또는 캐릭터 답장)
// Spring AI ChatMemory의 저장소로 쓰여서, 탭을 닫거나 서버를 껐다 켜도 대화가 이어진다.
@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@ToString(exclude = "writer")
@Table(name = "tbl_dm_message", indexes = @Index(name = "idx_dm_conversation", columnList = "conversationId"))
public class DmMessage extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long mno;

    // 대화방 구분 = 방문자ID(브라우저 쿠키) + "|" + 캐릭터 이메일
    @Column(length = 120, nullable = false)
    private String conversationId;

    // 누구와의 대화인지 (FK → tbl_member.email)
    @ManyToOne(fetch = FetchType.LAZY)
    private Member writer;

    // USER = 사용자가 보낸 말, ASSISTANT = 캐릭터(AI) 답장
    @Column(length = 10, nullable = false)
    private String role;

    @Column(length = 2000, nullable = false)
    private String content;
}
