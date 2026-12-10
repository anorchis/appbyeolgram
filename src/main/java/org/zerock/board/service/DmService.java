package org.zerock.board.service;

import org.zerock.board.dto.DmRequest;
import org.zerock.board.dto.DmResponse;
import org.zerock.board.dto.DmTurn;
import org.zerock.board.entity.Member;

import java.util.List;
import java.util.Optional;

// 캐릭터와 나누는 AI DM 기능 (Spring AI ChatClient + ChatMemory + Upstage Solar)
public interface DmService {

    Optional<Member> getCharacter(String email);                  // 대화 상대 캐릭터

    DmResponse reply(String visitorId, DmRequest request);        // 캐릭터의 답장 만들기 (대화는 DB에 기억)

    List<DmTurn> history(String visitorId, String writerEmail);   // 지난 대화 불러오기

    void clear(String visitorId, String writerEmail);             // 대화 지우기
}
