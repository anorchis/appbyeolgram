package org.zerock.board.service;

import jakarta.annotation.PostConstruct;
import lombok.extern.log4j.Log4j2;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

// 서비스별 "기획 자료"(resources/knowledge/*.md)를 읽어 두었다가 AI 프롬프트에 넣어 준다.
// 자료 출처: 각 학교 팀의 문제정의서·기능명세서를 요약 (학생 개인 이름은 넣지 않음)
// 파일 첫 줄 "서비스: 급식GO" 의 이름으로 피드(Board.title)와 연결한다.
@Component
@Log4j2
public class ServiceKnowledge {

    private final Map<String, String> docs = new LinkedHashMap<>();

    @PostConstruct
    public void load() throws Exception {
        Resource[] files = new PathMatchingResourcePatternResolver().getResources("classpath:knowledge/*.md");
        for (Resource file : files) {
            String text = StreamUtils.copyToString(file.getInputStream(), StandardCharsets.UTF_8).trim();
            String name = field(text, "서비스");
            if (name == null) continue;
            int paren = name.indexOf(" (");
            docs.put(paren > 0 ? name.substring(0, paren) : name, text);
        }
        log.info("서비스 기획 자료 " + docs.size() + "개를 읽었습니다: " + docs.keySet());
    }

    /** 서비스 이름(피드 제목)으로 기획 자료 전체 찾기, 없으면 null */
    public String find(String title) {
        return title == null ? null : docs.get(title.trim());
    }

    /** "기획: 별빛고 4팀" 같은 한 줄 항목 값 꺼내기 */
    public String field(String doc, String key) {
        if (doc == null) return null;
        for (String line : doc.split("\\R")) {
            if (line.startsWith(key + ":")) return line.substring(key.length() + 1).trim();
        }
        return null;
    }
}
