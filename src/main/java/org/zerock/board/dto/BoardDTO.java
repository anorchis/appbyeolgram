package org.zerock.board.dto;


import lombok.*;

import java.time.LocalDateTime;

@Data
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BoardDTO {

    private Long bno;

    private String title;       // 서비스 이름

    private String content;     // 피드 글

    private String imageName;   // 피드 사진 파일명

    private String school;      // 기획한 학교

    private String writerEmail; //작성자(캐릭터)의 이메일(id)

    private String writerName; //작성자(캐릭터)의 이름

    private String writerProfile; //작성자(캐릭터)의 프로필 이미지

    private LocalDateTime regDate;

    private LocalDateTime modDate;

}
