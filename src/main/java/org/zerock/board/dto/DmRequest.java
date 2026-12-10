package org.zerock.board.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// DM 보내기 요청 (브라우저 → POST /api/dm, JSON)
// 이전 대화는 서버의 ChatMemory(DB)가 기억하므로 이번 메시지만 보낸다.
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DmRequest {

    private String writer;     // 대화 상대 캐릭터 이메일 (예: woo@appbyeol.com)

    private String message;    // 이번에 보낸 메시지
}
