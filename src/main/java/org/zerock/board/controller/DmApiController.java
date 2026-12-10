package org.zerock.board.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.zerock.board.dto.DmRequest;
import org.zerock.board.dto.DmResponse;
import org.zerock.board.service.DmService;

import java.util.Map;

// RESTful API : 자원(dm)을 URI로, 행위를 HTTP Method(POST)로, 결과를 JSON + 상태코드(ResponseEntity)로 표현
//   POST /api/dm   {"writer":"woo@appbyeol.com","message":"급식GO가 뭐야?","history":[...]}
//   → 200 OK       {"writer":"woo@appbyeol.com","name":"우","reply":"..."}
@RestController
@RequestMapping("/api")
@Log4j2
@RequiredArgsConstructor
public class DmApiController {

    private final DmService dmService;

    @PostMapping("/dm")
    public ResponseEntity<?> send(@RequestBody DmRequest request) {

        if (request.getMessage() == null || request.getMessage().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "메시지를 입력해 주세요."));
        }
        if (dmService.getCharacter(request.getWriter()).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "대화할 캐릭터를 찾을 수 없어요."));
        }

        try {
            DmResponse response = dmService.reply(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            // API 키가 없거나 틀렸을 때, 네트워크 오류 등 → 화면이 멈추지 않도록 안내 메시지로 응답
            log.error("AI 응답 실패", e);
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("error", "지금은 답장을 못 받았어요. (AI 서버 연결 또는 UPSTAGE_API_KEY 설정을 확인해 주세요)"));
        }
    }
}
