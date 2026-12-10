package org.zerock.board.service;

import org.zerock.board.dto.DmRequest;
import org.zerock.board.dto.DmResponse;
import org.zerock.board.entity.Member;

import java.util.Optional;

// 캐릭터와 나누는 AI DM 기능 (Spring AI + Upstage Solar)
public interface DmService {

    Optional<Member> getCharacter(String email);   // 대화 상대 캐릭터

    DmResponse reply(DmRequest request);           // 캐릭터의 답장 만들기
}
