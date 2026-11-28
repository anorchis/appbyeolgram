package org.zerock.board.controller;


import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.zerock.board.dto.BoardDTO;
import org.zerock.board.service.BoardService;

import java.util.List;

@Controller
@RequestMapping("/board")
@Log4j2
@RequiredArgsConstructor
public class BoardController {

    private final BoardService boardService;

    // 피드 사진은 업로드 대신, 미리 준비한 사진(static/img/feed) 중에서 고르게 함 → AI 생성 기능 없이 동작
    private static final List<String> FEED_IMAGES = List.of(
            "cover-01-gongmot.jpg", "cover-02-mealgo.jpg", "cover-03-zubzub.jpg", "cover-04-um.jpg",
            "cover-05-dadamda.jpg", "cover-06-deolnaegi.jpg", "cover-07-jobstep.jpg", "cover-08-uniformit.jpg");

    private static final List<String> SCHOOLS = List.of("영남공고", "유성여고", "부산컴고");

    // 글쓰기/수정 화면에서 공통으로 쓰는 선택지(캐릭터, 사진, 학교)
    private void addChoices(Model model) {
        model.addAttribute("characters", boardService.getCharacters());
        model.addAttribute("feedImages", FEED_IMAGES);
        model.addAttribute("schools", SCHOOLS);
    }

    // R : 피드 목록 (writer 파라미터가 있으면 그 캐릭터의 피드만)
    @GetMapping("/list")
    public void list(@RequestParam(value = "writer", required = false) String writer, Model model){
        log.info("list... writer=" + writer);

        List<BoardDTO> list = (writer == null || writer.isBlank())
                ? boardService.getList()
                : boardService.getListByWriter(writer);

        model.addAttribute("result", list);
        model.addAttribute("characters", boardService.getCharacters());
        model.addAttribute("selectedWriter", writer);
    }

    // C : 등록 화면
    @GetMapping("/register")
    public void register(Model model){
        log.info("regiser get...");
        addChoices(model);
    }

    // C : 등록 처리
    @PostMapping("/register")
    public String registerPost(BoardDTO dto, RedirectAttributes redirectAttributes){

        log.info("dto..." + dto);
        //새로 추가된 엔티티의 번호
        Long bno = boardService.register(dto);

        log.info("BNO: " + bno);

        redirectAttributes.addFlashAttribute("msg", "새 피드가 올라갔어요! (" + bno + "번)");

        return "redirect:/board/list";
    }

    // R : 상세 화면
    @GetMapping("/read")
    public void read(@RequestParam("bno") Long bno, Model model){
        log.info("read... bno=" + bno);
        model.addAttribute("dto", boardService.get(bno));
    }

    // U : 수정 화면
    @GetMapping("/modify")
    public void modify(@RequestParam("bno") Long bno, Model model){
        log.info("modify get... bno=" + bno);
        model.addAttribute("dto", boardService.get(bno));
        addChoices(model);
    }

    // U : 수정 처리
    @PostMapping("/modify")
    public String modifyPost(@ModelAttribute BoardDTO dto, RedirectAttributes redirectAttributes){
        log.info("modify post... " + dto);
        boardService.modify(dto);
        redirectAttributes.addFlashAttribute("msg", dto.getBno() + "번 피드를 수정했어요.");
        return "redirect:/board/read?bno=" + dto.getBno();
    }

    // D : 삭제 처리
    @PostMapping("/remove")
    public String remove(@RequestParam("bno") Long bno, RedirectAttributes redirectAttributes){
        log.info("remove... bno=" + bno);
        boardService.remove(bno);
        redirectAttributes.addFlashAttribute("msg", bno + "번 피드를 삭제했어요.");
        return "redirect:/board/list";
    }

}
