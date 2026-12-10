package org.zerock.board.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.zerock.board.entity.Board;
import org.zerock.board.entity.Member;
import org.zerock.board.repository.BoardRepository;
import org.zerock.board.repository.MemberRepository;

import java.util.List;

// 처음 실행할 때 DB가 비어 있으면 캐릭터 6명 + 기본 피드 8개를 넣어 둔다.
// (피드가 텅 빈 채로 시작하지 않도록 "미리 올려놓은 게시물" 역할)
@Component
@RequiredArgsConstructor
@Log4j2
public class DataInitializer implements CommandLineRunner {

    private final MemberRepository memberRepository;
    private final BoardRepository boardRepository;

    @Override
    public void run(String... args) {

        // 수업 때 쓰던 springex DB에 다른 회원/게시글이 있어도, 앱별그램 캐릭터가 없으면 넣는다
        if (memberRepository.existsById("ian@appbyeol.com")) {
            log.info("앱별그램 캐릭터가 이미 있어서 초기 데이터는 넣지 않습니다.");
            return;
        }

        Member ian  = character("ian",  "이안", "character-01-ian.jpg",  "바다 보이는 카페에서 아이디어 메모하는 기획러");
        Member moa  = character("moa",  "모아", "character-02-moa.jpg",  "그림 그리는 게 좋아서 디자인 담당");
        Member jun  = character("jun",  "준",   "character-03-jun.jpg",  "도서관이 제일 편한 꼼꼼한 개발자");
        Member sora = character("sora", "소라", "character-04-sora.jpg", "작은 불편을 그냥 못 지나치는 사람");
        Member woo  = character("woo",  "우",   "character-05-woo.jpg",  "웃으면서 발표하는 우리 팀 마이크");
        Member nari = character("nari", "나리", "character-06-nari.jpg", "돈 아끼는 법이라면 자신 있는 살림꾼");

        memberRepository.saveAll(List.of(ian, moa, jun, sora, woo, nari));

        // 오래된 글부터 넣어서, 목록(최신순)에서는 교복잇이 맨 위에 보임
        boardRepository.saveAll(List.of(
                post(ian,  "공못", "별빛고", "cover-01-gongmot.jpg",
                        "공지는 단톡방, 과제는 클래스룸, 마감은 칠판에… 다 흩어져 있어서 못 봤던 적 있죠?\n"
                      + "공못은 흩어진 공지와 과제 마감을 한곳에 모아 주는 서비스예요.\n#공못 #공지모아 #과제마감 #별빛고"),
                post(woo,  "급식GO", "별빛고", "cover-02-mealgo.jpg",
                        "오늘 메뉴 뭐야? 줄 얼마나 길어?\n급식GO에서 메뉴랑 급식실 대기 상황을 미리 확인하고 가요.\n#급식GO #오늘의급식 #줄서기끝 #별빛고"),
                post(jun,  "줍줍", "별빛고", "cover-03-zubzub.jpg",
                        "텀블러, 필통, 이어폰 케이스… 학교에서 잃어버린 물건 어디 갔을까?\n줍줍에 올리면 주운 사람과 잃어버린 사람이 바로 연결돼요.\n#줍줍 #분실물 #교내분실물센터 #별빛고"),
                post(sora, "엄.um", "달빛여고", "cover-04-um.jpg",
                        "갑자기 비 올 때 빌려 쓰는 공유 우산!\n버려진 현수막을 다시 살려 만든 업사이클링 우산이라 더 의미 있어요.\n#엄um #공유우산 #업사이클링 #달빛여고"),
                post(nari, "아이디넥스", "달빛여고", "cover-05-idnex.jpg",
                        "편의점 카운터, 신분증 진짜인지 눈으로는 모르잖아요.\n아이디넥스는 신분증 진위와 나이를 5초 안에 확인하고 기록까지 남겨 줘요.\n#아이디넥스 #신분증확인 #청소년보호 #달빛여고"),
                post(nari, "덜내기", "햇빛컴고", "cover-06-deolnaegi.jpg",
                        "OTT, 음악, 클라우드… 이번 달 구독료 다 합치면 얼마일까?\n덜내기가 구독 지출을 한눈에 보여 주고 안 쓰는 구독을 알려 줘요.\n#덜내기 #구독관리 #용돈관리 #햇빛컴고"),
                post(moa,  "잡스텝", "햇빛컴고", "cover-07-jobstep.jpg",
                        "내 포트폴리오로 갈 수 있는 진로는 뭐가 있을까?\n잡스텝은 지금까지 만든 작품을 바탕으로 다음 진로 단계를 같이 찾아 줘요.\n#잡스텝 #포트폴리오 #진로탐색 #햇빛컴고"),
                post(ian,  "교복잇", "햇빛컴고", "cover-08-uniformit.jpg",
                        "졸업하면 옷장에만 있는 교복과 체육복, 후배에게 물려주세요.\n교복잇에서 사이즈별로 나누고 받을 수 있어요.\n#교복잇 #교복나눔 #자원순환 #햇빛컴고")
        ));

        log.info("초기 데이터: 캐릭터 6명, 피드 8개를 넣었습니다.");
    }

    private Member character(String id, String name, String profileImage, String intro) {
        return Member.builder()
                .email(id + "@appbyeol.com")
                .pwd("1111")
                .name(name)
                .profileImage(profileImage)
                .intro(intro)
                .build();
    }

    private Board post(Member writer, String title, String school, String imageName, String content) {
        return Board.builder()
                .title(title)
                .school(school)
                .imageName(imageName)
                .content(content)
                .writer(writer)
                .build();
    }
}
