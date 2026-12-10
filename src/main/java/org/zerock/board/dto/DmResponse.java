package org.zerock.board.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// DM 답장 (서버 → 브라우저, JSON)  예) {"writer":"woo@appbyeol.com","name":"우","reply":"안녕! ..."}
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DmResponse {

    private String writer;

    private String name;

    private String reply;
}
