package org.zerock.board.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.*;

// 앱별그램에서는 Board = 피드 게시물 (학교 창업 서비스 소개글)
@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@ToString(exclude = "writer")
@Table(name = "tbl_board")
public class Board extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long bno;

    private String title;      // 서비스 이름 (예: 급식GO)

    @Column(length = 1000)
    private String content;    // 피드 글

    // 추가: 피드 사진 파일명 (static/img/feed/ 아래) - 업로드 대신 미리 준비한 사진 중에서 선택
    private String imageName;

    // 추가: 서비스를 기획한 학교 (원 기획 출처 표시)
    private String school;

    //관계형 데이터베이스 관점에서,
    //FK(Board)를 사용하는 엔티티가 PK(Member)를 가진 엔티티를 참조하는 구조로 설계하면 데이터베이스 구조와 일치해서 편함

    @ManyToOne (fetch = FetchType.LAZY)
    private Member writer;

    public void changeTitle(String title){
        this.title = title;
    }

    public void changeContent(String content){
        this.content = content;
    }

    public void changeImageName(String imageName){
        this.imageName = imageName;
    }

    public void changeSchool(String school){
        this.school = school;
    }
}
