package org.zerock.board.service;


import org.zerock.board.dto.BoardDTO;
import org.zerock.board.entity.Board;
import org.zerock.board.entity.Member;

import java.util.List;

public interface BoardService {

    Long register(BoardDTO dto);        // C

    List<BoardDTO> getList();           // R (목록)

    List<BoardDTO> getListByWriter(String email); // R (캐릭터별 목록)

    BoardDTO get(Long bno);             // R (상세)

    void modify(BoardDTO dto);          // U

    void remove(Long bno);              // D

    List<Member> getCharacters();       // 글쓰기 화면에서 고를 캐릭터 목록

    default Board dtoToEntity(BoardDTO dto){

        Member member = Member.builder().email(dto.getWriterEmail()).build();

        Board board = Board.builder()
                .bno(dto.getBno())
                .title(dto.getTitle())
                .content(dto.getContent())
                .imageName(dto.getImageName())
                .school(dto.getSchool())
                .writer(member)
                .build();
        return board;
    }

    default BoardDTO entityToDTO(Board board, Member member) {

        BoardDTO boardDTO = BoardDTO.builder()
                .bno(board.getBno())
                .title(board.getTitle())
                .content(board.getContent())
                .imageName(board.getImageName())
                .school(board.getSchool())
                .regDate(board.getRegDate())
                .modDate(board.getModDate())
                .writerEmail(member.getEmail())
                .writerName(member.getName())
                .writerProfile(member.getProfileImage())
                .build();

        return boardDTO;

    }
}
