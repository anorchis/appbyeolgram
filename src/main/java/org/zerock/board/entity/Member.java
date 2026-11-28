package org.zerock.board.entity;


import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

// 앱별그램에서는 Member = 피드를 올리는 "캐릭터"
// (AI로 그때그때 만들지 않고, 미리 만들어 둔 캐릭터 이미지 6장을 사용)
@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@ToString
@Table(name = "tbl_member")
public class Member extends BaseEntity {

    @Id
    private String email;

    private String pwd;

    private String name;

    // 추가: 캐릭터 프로필 이미지 파일명 (static/img/character/ 아래)
    private String profileImage;

    // 추가: 캐릭터 한줄 소개
    private String intro;

}
