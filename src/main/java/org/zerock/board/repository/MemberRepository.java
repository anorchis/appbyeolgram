package org.zerock.board.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.zerock.board.entity.Member;

//Window - show view - other - gradle
//Spring Data JPA와 Querydsl을 사용하여 동적인 검색 조건을 처리
//Repository에 선언된 메서드들을 통해 동적인 쿼리를 작성하고 실행
public interface MemberRepository
extends JpaRepository<Member, String>, QuerydslPredicateExecutor<Member>{

    // 쿼리 메서드: 프로필 이미지가 있는 회원 = 앱별그램 캐릭터만 가져오기
    // (수업 때 넣어 둔 다른 회원 데이터는 캐릭터 목록에서 빠짐)
    List<Member> findByProfileImageIsNotNullOrderByEmail();

}
