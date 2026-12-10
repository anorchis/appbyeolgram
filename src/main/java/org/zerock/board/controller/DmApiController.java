package org.zerock.board.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.zerock.board.dto.DmRequest;
import org.zerock.board.dto.DmResponse;
import org.zerock.board.dto.DmTurn;
import org.zerock.board.service.DmService;

import java.util.List;
import java.util.Map;

// RESTful API : 자원(dm 메시지)을 URI로, 행위를 HTTP Method로, 결과를 JSON + 상태코드(ResponseEntity)로 표현
//   POST   /api/dm                     메시지 보내기 → 200 {"writer","name","reply"}
//   GET    /api/dm/messages?writer=    지난 대화 불러오기 → 200 [{"role","content"}, ...]
//   DELETE /api/dm/messages?writer=    대화 지우기 → 204 No Content
@RestController
@RequestMapping("/api/dm")
@Log4j2
@RequiredArgsConstructor
public class DmApiController {

    private final DmService dmService;

    @PostMapping
    public ResponseEntity<?> send(@RequestBody DmRequest request,
                                  HttpServletRequest req, HttpServletResponse res) {

        if (request.getMessage() == null || request.getMessage().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "메시지를 입력해 주세요."));
        }
        if (dmService.getCharacter(request.getWriter()).isEmpty()) {
            return notFound();
        }

        String visitorId = VisitorCookie.getOrCreate(req, res);
        try {
            DmResponse response = dmService.reply(visitorId, request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            // API 키가 없거나 틀렸을 때, 네트워크 오류 등 → 화면이 멈추지 않도록 안내 메시지로 응답
            log.error("AI 응답 실패", e);
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("error", "지금은 답장을 못 받았어요. (AI 서버 연결 또는 UPSTAGE_API_KEY 설정을 확인해 주세요)"));
        }
    }

    @GetMapping("/messages")
    public ResponseEntity<?> history(@RequestParam("writer") String writer,
                                     HttpServletRequest req, HttpServletResponse res) {
        if (dmService.getCharacter(writer).isEmpty()) {
            return notFound();
        }
        List<DmTurn> turns = dmService.history(VisitorCookie.getOrCreate(req, res), writer);
        return ResponseEntity.ok(turns);
    }

    @DeleteMapping("/messages")
    public ResponseEntity<?> clear(@RequestParam("writer") String writer,
                                   HttpServletRequest req, HttpServletResponse res) {
        if (dmService.getCharacter(writer).isEmpty()) {
            return notFound();
        }
        dmService.clear(VisitorCookie.getOrCreate(req, res), writer);
        return ResponseEntity.noContent().build();
    }

    private ResponseEntity<?> notFound() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "대화할 캐릭터를 찾을 수 없어요."));
    }
}
