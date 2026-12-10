package org.zerock.board.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.zerock.board.service.BoardService;
import org.zerock.board.service.DmService;

// DM 화면 (Thymeleaf) : 왼쪽 = 캐릭터 목록(받은 메시지함), 오른쪽 = 선택한 캐릭터와의 대화창
// 실제 메시지 주고받기는 DmApiController(@RestController)가 JSON으로 처리
@Controller
@Log4j2
@RequiredArgsConstructor
public class DmController {

    private final DmService dmService;
    private final BoardService boardService;

    @GetMapping("/dm")
    public String dm(@RequestParam(value = "writer", required = false) String writer, Model model,
                     HttpServletRequest request, HttpServletResponse response) {
        log.info("dm... writer=" + writer);

        // 이 브라우저의 방문자 ID 쿠키 준비 (대화방 구분용)
        VisitorCookie.getOrCreate(request, response);

        model.addAttribute("characters", boardService.getCharacters());
        dmService.getCharacter(writer).ifPresent(c -> {
            model.addAttribute("partner", c);
            // 대화창 위 "이런 걸 물어봐" 버튼에 쓸, 이 캐릭터가 올린 피드
            model.addAttribute("posts", boardService.getListByWriter(c.getEmail()));
        });

        return "dm/chat";
    }
}
