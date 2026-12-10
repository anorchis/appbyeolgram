package org.zerock.board.repository;

import com.querydsl.core.BooleanBuilder;
import jakarta.persistence.EntityManager;
import com.querydsl.core.types.dsl.BooleanExpression;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;
import org.zerock.board.entity.Board;
import org.zerock.board.entity.Member;
import org.zerock.board.entity.QBoard;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

// JPA 단위 테스트 : 실제 MariaDB(springex)에 연결해서 CRUD와 검색을 확인
// @Transactional → 테스트가 끝나면 자동 롤백되어 DB 데이터는 그대로 남는다
@SpringBootTest
@Transactional
class BoardRepositoryTests {

    @Autowired
    private BoardRepository boardRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private EntityManager entityManager;          // 1차 캐시를 비우는 데 사용 (testUpdate)

    @Test
    @DisplayName("C : 피드 등록 (save)")
    void testInsert() {
        Member woo = memberRepository.findById("woo@appbyeol.com").orElseThrow();

        Board board = Board.builder()
                .title("테스트 서비스")
                .content("JPA save() 테스트 #테스트")
                .imageName("cover-02-mealgo.jpg")
                .school("별빛고")
                .writer(woo)
                .build();

        Board saved = boardRepository.save(board);
        System.out.println("등록된 번호 : " + saved.getBno());

        assertThat(saved.getBno()).isNotNull();
    }

    @Test
    @DisplayName("R : 목록 조회 (JPQL join fetch)")
    void testListWithWriter() {
        List<Board> list = boardRepository.findAllWithWriter();

        list.forEach(b -> System.out.println(b.getBno() + " " + b.getTitle() + " - " + b.getWriter().getName()));

        assertThat(list).isNotEmpty();
        assertThat(list.get(0).getWriter().getName()).isNotNull();   // 작성자까지 한 번에 가져옴
    }

    @Test
    @DisplayName("R : 캐릭터별 피드 조회")
    void testFindByWriter() {
        List<Board> list = boardRepository.findByWriterEmail("ian@appbyeol.com");

        list.forEach(b -> System.out.println("이안의 피드 : " + b.getTitle()));

        assertThat(list).allMatch(b -> b.getWriter().getEmail().equals("ian@appbyeol.com"));
    }

    @Test
    @DisplayName("U : 수정 (변경 감지 dirty checking)")
    void testUpdate() {
        Board board = boardRepository.findAllWithWriter().get(0);
        Long bno = board.getBno();

        board.changeTitle("수정된 제목");
        boardRepository.flush();                 // save() 없이 UPDATE SQL 실행
        entityManager.clear();                   // 1차 캐시 비우기 → 아래 조회는 진짜 DB에서 다시 읽음

        assertThat(boardRepository.findById(bno).orElseThrow().getTitle()).isEqualTo("수정된 제목");
    }

    @Test
    @DisplayName("D : 삭제 (deleteById)")
    void testDelete() {
        Member nari = memberRepository.findById("nari@appbyeol.com").orElseThrow();
        Board temp = boardRepository.save(Board.builder().title("지울 글").content("삭제 테스트").writer(nari).build());

        boardRepository.deleteById(temp.getBno());

        assertThat(boardRepository.findById(temp.getBno())).isEmpty();
    }

    @Test
    @DisplayName("검색 : Querydsl 동적 조건 (학교 + 키워드)")
    void testQuery1() {
        // 1. 페이지 처리 : 0페이지, 10개, 번호 내림차순
        Pageable pageable = PageRequest.of(0, 10, Sort.by("bno").descending());

        // 2. Q도메인 클래스로 엔티티 필드를 변수처럼 사용
        QBoard qBoard = QBoard.board;

        // 3. BooleanBuilder = where 조건을 담는 그릇
        String school = "햇빛컴고";
        String keyword = "구독";
        BooleanBuilder builder = new BooleanBuilder();

        // 4. 조건 만들기 : 학교가 같고 AND (제목 또는 내용에 키워드)
        BooleanExpression schoolEq = qBoard.school.eq(school);
        BooleanExpression hasKeyword = qBoard.title.contains(keyword).or(qBoard.content.contains(keyword));
        builder.and(schoolEq).and(hasKeyword);

        // 5. QuerydslPredicateExecutor 의 findAll(조건, 페이지)
        Page<Board> result = boardRepository.findAll(builder, pageable);

        result.forEach(b -> System.out.println("검색 결과 : " + b.getTitle() + " (" + b.getSchool() + ")"));

        assertThat(result.getContent()).isNotEmpty();
        assertThat(result.getContent()).allMatch(b -> b.getSchool().equals(school));
    }
}
