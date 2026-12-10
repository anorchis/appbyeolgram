package org.zerock.board.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.zerock.board.dto.DmRequest;
import org.zerock.board.dto.DmResponse;
import org.zerock.board.entity.Board;
import org.zerock.board.entity.Member;
import org.zerock.board.repository.BoardRepository;
import org.zerock.board.repository.MemberRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Log4j2
public class DmServiceImpl implements DmService {

    // 수업 소스(chapter02 ChatService)처럼 ChatModel을 주입받아 사용
    // → application.properties의 spring.ai.openai.* 설정으로 Upstage Solar 모델에 연결됨
    private final ChatModel chatModel;

    private final MemberRepository memberRepository;
    private final BoardRepository boardRepository;
    private final ServiceKnowledge knowledge;      // 서비스별 기획 자료 (resources/knowledge)

    private static final int MAX_HISTORY = 10;    // 이전 대화는 최근 10개만 보냄
    private static final int MAX_MESSAGE = 500;   // 한 번에 보낼 수 있는 글자 수

    @Override
    public Optional<Member> getCharacter(String email) {
        if (email == null || email.isBlank()) return Optional.empty();
        return memberRepository.findById(email).filter(m -> m.getProfileImage() != null);
    }

    @Override
    @Transactional(readOnly = true)
    public DmResponse reply(DmRequest request) {

        Member character = getCharacter(request.getWriter())
                .orElseThrow(() -> new IllegalArgumentException("없는 캐릭터입니다: " + request.getWriter()));

        // DB에서 이 캐릭터가 올린 피드 + 앱 전체 피드를 꺼내 → 기획 자료와 함께 프롬프트에 넣는다
        // (AI가 지어내지 않고, DB와 기획 자료를 근거로 답하게 하기)
        List<Board> posts = boardRepository.findByWriterEmail(character.getEmail());
        List<Board> allPosts = boardRepository.findAllWithWriter().stream()
                .filter(b -> b.getWriter().getProfileImage() != null)   // 앱별그램 캐릭터의 피드만
                .toList();

        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(buildPersona(character, posts, allPosts)));

        // 이전 대화 (브라우저가 보내 준 것, 최근 것만)
        List<DmRequest.Turn> history = request.getHistory() == null ? List.of() : request.getHistory();
        int from = Math.max(0, history.size() - MAX_HISTORY);
        for (DmRequest.Turn turn : history.subList(from, history.size())) {
            if (turn.getContent() == null || turn.getContent().isBlank()) continue;
            if ("them".equals(turn.getRole())) {
                messages.add(new AssistantMessage(cut(turn.getContent())));
            } else {
                messages.add(new UserMessage(cut(turn.getContent())));
            }
        }

        messages.add(new UserMessage(cut(request.getMessage())));

        log.info("DM → " + character.getName() + " : " + request.getMessage());

        String reply = chatModel.call(new Prompt(messages))
                .getResult().getOutput().getText();

        log.info("DM ← " + character.getName() + " : " + reply);

        return DmResponse.builder()
                .writer(character.getEmail())
                .name(character.getName())
                .reply(reply == null ? "" : reply.trim())
                .build();
    }

    // 캐릭터 설정(시스템 프롬프트) = 캐릭터 정보 + 내가 소개한 서비스의 기획 자료 + 앱 전체 서비스 목록
    private String buildPersona(Member character, List<Board> posts, List<Board> allPosts) {

        String name = character.getName();
        StringBuilder sb = new StringBuilder();
        sb.append("너는 '앱별그램'이라는 앱의 캐릭터 '").append(name).append("'(이)야.\n")
          .append("한줄 소개: ").append(character.getIntro()).append("\n\n")
          .append("[앱별그램과 너의 역할]\n")
          .append("- 앱별그램은 고등학생들이 창업 수업에서 기획한 서비스를 캐릭터들이 인스타그램처럼 피드로 소개하는 앱이야.\n")
          .append("- 너는 그 서비스를 직접 만든 사람이 아니야. 실제 기획은 각 학교 학생 팀이 했고, 너는 그 서비스를 피드에 올려 소개하는 캐릭터야.\n")
          .append("- 그래서 '내가 만들었어'라고 하지 말고 '○○고 ○팀이 기획한 서비스야'처럼 말해. 네가 소개하는 서비스가 여러 개면 서로 다른 팀의 서비스야.\n")
          .append("- 지금은 인스타그램 DM처럼 사용자와 1:1로 대화하고 있어.\n\n")
          .append("[규칙]\n")
          .append("- 친근한 반말로, 고등학생 친구처럼 DM답게 짧게 2~4문장으로 답해. 핵심만 먼저 말하고, 더 물어보면 그때 자세히 알려 줘. 이모지는 가끔만.\n")
          .append("- 아래 [기획 자료]에 있는 내용을 근거로 구체적으로 답해. 숫자·요금·기능은 자료에 있는 그대로 말해.\n")
          .append("- 자료에 없는 내용(출시일, 자료에 없는 가격·기능, 팀원 이름 등)은 지어내지 말고 '그건 자료에 없어서 모르겠어'라고 솔직하게 말해.\n")
          .append("- 다른 캐릭터가 소개한 서비스를 물어보면 [앱별그램 전체 서비스]를 보고 짧게 알려 주고, 자세한 건 그 캐릭터에게 DM해 보라고 해.\n")
          .append("- 개인정보(전화번호, 주소, 비밀번호)는 묻지도 말고 알려 주지도 마.\n")
          .append("- 네가 AI가 연기하는 캐릭터냐고 물어보면 솔직하게 그렇다고 말해.\n\n");

        sb.append("[").append(name).append("이(가) 피드로 소개한 서비스의 기획 자료]\n");
        if (posts.isEmpty()) {
            sb.append("(아직 소개한 서비스 없음)\n");
        }
        for (Board b : posts) {
            String doc = knowledge.find(b.getTitle());
            sb.append("\n### ").append(b.getTitle()).append("\n");
            sb.append("피드 글: ").append(oneLine(b.getContent(), false)).append("\n");
            if (doc != null) {
                sb.append(doc).append("\n");
            } else if (b.getSchool() != null) {
                // 사용자가 새로 등록한 피드처럼 기획 자료가 없는 경우 → 피드 글만 근거로
                sb.append("기획: ").append(b.getSchool()).append(" (상세 기획 자료 없음 — 피드 글만 근거로 답할 것)\n");
            }
        }

        sb.append("\n[앱별그램 전체 서비스 (누가 소개했는지)]\n");
        for (Board b : allPosts) {
            String doc = knowledge.find(b.getTitle());
            String team = doc != null ? knowledge.field(doc, "기획") : b.getSchool();
            String oneLine = doc != null ? knowledge.field(doc, "한줄 소개") : oneLine(b.getContent(), true);
            sb.append("- ").append(b.getTitle())
              .append(" | 소개 캐릭터: ").append(b.getWriter().getName())
              .append(" | 기획: ").append(team == null ? "모름" : team)
              .append(" | ").append(oneLine).append("\n");
        }

        // 형식 규칙은 맨 끝에 한 번 더 (긴 자료 뒤에 두면 모델이 더 잘 지킴)
        sb.append("\n[답변 형식 — 꼭 지키기]\n")
          .append("- DM 한 말풍선처럼 3문장 이내, 줄바꿈 없이 한 문단으로. 150자 안팎.\n")
          .append("- 기능을 전부 나열하지 말고 질문에 딱 맞는 핵심 1~2가지만. 더 궁금하면 물어보라고 해도 돼.\n");
        return sb.toString();
    }

    // 피드 글을 한 줄로 (firstLineOnly = 첫 줄만)
    private String oneLine(String content, boolean firstLineOnly) {
        if (content == null) return "";
        return firstLineOnly ? content.split("\\R")[0] : content.replace("\n", " ");
    }

    private String cut(String s) {
        if (s == null) return "";
        return s.length() > MAX_MESSAGE ? s.substring(0, MAX_MESSAGE) : s;
    }
}
