package org.zerock.board.controller;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.UUID;

// 로그인이 없으므로 "이 브라우저"를 구분하는 방문자 ID를 쿠키로 준다.
// (DM 대화방 = 방문자ID + 캐릭터 → 같은 브라우저면 탭을 닫아도 대화가 이어짐)
final class VisitorCookie {

    static final String NAME = "DMID";
    private static final int ONE_YEAR = 60 * 60 * 24 * 365;

    private VisitorCookie() { }

    static String getOrCreate(HttpServletRequest request, HttpServletResponse response) {
        if (request.getCookies() != null) {
            for (Cookie c : request.getCookies()) {
                if (NAME.equals(c.getName()) && c.getValue() != null && c.getValue().matches("[0-9a-f-]{36}")) {
                    return c.getValue();
                }
            }
        }
        String id = UUID.randomUUID().toString();
        Cookie cookie = new Cookie(NAME, id);
        cookie.setPath("/");
        cookie.setHttpOnly(true);      // 자바스크립트에서 읽지 못하게
        cookie.setMaxAge(ONE_YEAR);
        response.addCookie(cookie);
        return id;
    }
}
