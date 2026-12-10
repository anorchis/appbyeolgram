package org.zerock.board.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// 대화 기록 한 줄 (GET /api/dm/messages 응답)  예) {"role":"me","content":"급식GO가 뭐야?"}
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DmTurn {

    private String role;      // "me" = 사용자, "them" = 캐릭터

    private String content;
}
