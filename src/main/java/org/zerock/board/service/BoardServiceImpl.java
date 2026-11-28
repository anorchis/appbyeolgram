package org.zerock.board.service;



import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.zerock.board.dto.BoardDTO;
import org.zerock.board.entity.Board;
import org.zerock.board.entity.Member;
import org.zerock.board.repository.BoardRepository;
import org.zerock.board.repository.MemberRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Log4j2
public class BoardServiceImpl implements BoardService{

    private final BoardRepository repository;

    private final MemberRepository memberRepository;

    // C : 피드 등록
    @Override
    public Long register(BoardDTO dto) {

        log.info(dto);

        Board board  = dtoToEntity(dto);

        repository.save(board);

        return board.getBno();
    }

    // R : 피드 목록 (최신순)
    @Override
    @Transactional(readOnly = true)
    public List<BoardDTO> getList() {
        return repository.findAllWithWriter().stream()
                .map(board -> entityToDTO(board, board.getWriter()))
                .toList();
    }

    // R : 캐릭터 한 명이 올린 피드 목록
    @Override
    @Transactional(readOnly = true)
    public List<BoardDTO> getListByWriter(String email) {
        return repository.findByWriterEmail(email).stream()
                .map(board -> entityToDTO(board, board.getWriter()))
                .toList();
    }

    // R : 피드 상세
    @Override
    @Transactional(readOnly = true)
    public BoardDTO get(Long bno) {
        Board board = repository.findWithWriter(bno)
                .orElseThrow(() -> new IllegalArgumentException("없는 게시물입니다. bno=" + bno));
        return entityToDTO(board, board.getWriter());
    }

    // U : 피드 수정 (서비스 이름, 글, 사진, 학교)
    @Override
    @Transactional
    public void modify(BoardDTO dto) {
        Board board = repository.findById(dto.getBno())
                .orElseThrow(() -> new IllegalArgumentException("없는 게시물입니다. bno=" + dto.getBno()));

        board.changeTitle(dto.getTitle());
        board.changeContent(dto.getContent());
        board.changeImageName(dto.getImageName());
        board.changeSchool(dto.getSchool());
        // @Transactional 안에서는 save()를 따로 부르지 않아도 변경 감지(dirty checking)로 update 됨
    }

    // D : 피드 삭제
    @Override
    @Transactional
    public void remove(Long bno) {
        repository.deleteById(bno);
    }

    @Override
    public List<Member> getCharacters() {
        return memberRepository.findByProfileImageIsNotNullOrderByEmail();
    }

};
