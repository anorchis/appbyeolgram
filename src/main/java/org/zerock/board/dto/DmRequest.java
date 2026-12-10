package org.zerock.board.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

// DM 보내기 요청 (브라우저 → POST /api/dm, JSON)
// 서버는 대화 내용을 저장하지 않으므로(Stateless) 지금까지의 대화(history)를 브라우저가 같이 보낸다.
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DmRequest {

    private String writer;     // 대화 상대 캐릭터 이메일 (예: woo@appbyeol.com)

    private String message;    // 이번에 보낸 메시지

    @Builder.Default
    private List<Turn> history = new ArrayList<>();   // 이전 대화 (최근 몇 개만)

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Turn {
        private String role;      // "me" = 사용자, "them" = 캐릭터
        private String content;
    }
}
