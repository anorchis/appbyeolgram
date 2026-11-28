package org.zerock.board.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// localhost:8009/ 로 들어오면 피드 목록으로 보내기
@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "redirect:/board/list";
    }
}
