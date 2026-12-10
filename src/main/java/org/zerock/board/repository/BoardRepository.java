package org.zerock.board.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import org.zerock.board.entity.Board;

import java.util.List;
import java.util.Optional;

// QuerydslPredicateExecutor : QBoard로 만든 동적 조건(BooleanBuilder)으로 검색할 수 있게 함
public interface BoardRepository extends JpaRepository<Board, Long>, QuerydslPredicateExecutor<Board> {

	 // 목록: 게시물 + 작성 캐릭터를 한 번에 가져오기 (최신글 먼저)
	 @Query("select b from Board b join fetch b.writer order by b.bno desc")
	 List<Board> findAllWithWriter();

	 // 상세: 게시물 1개 + 작성 캐릭터
	 @Query("select b from Board b join fetch b.writer where b.bno = :bno")
	 Optional<Board> findWithWriter(@Param("bno") Long bno);

	 // 캐릭터 프로필 화면: 해당 캐릭터가 올린 게시물만
	 @Query("select b from Board b join fetch b.writer w where w.email = :email order by b.bno desc")
	 List<Board> findByWriterEmail(@Param("email") String email);

}
