# 앱별그램 ✦ 캐릭터가 소개하는 우리 학교 창업 서비스 피드

스프링 기말고사 과제입니다. 수업에서 배포한 chap13 소스(Board · Member)를 바탕으로,
인스타그램처럼 사진 피드를 올리고 보는 게시판을 만들었습니다.
캐릭터 6명이 고등학생 창업 서비스 8개(공못 · 급식GO · 줍줍 · 엄.um · 아이디넥스 · 덜내기 · 잡스텝 · 교복잇)를 소개합니다.

## 기술 스택
- Spring Boot 4.1 (Java 21), Spring Web MVC
- Spring Data JPA (Hibernate), JPQL
- Thymeleaf (layout fragment)
- MariaDB
- **Spring AI 2.0.3** (OpenAI starter) → **Upstage Solar** (`solar-pro4`, OpenAI 호환 API)
- QueryDSL, Lombok, DevTools, Gradle, JUnit 5

## 구현 기능 (CRUD)
| 기능 | URL | 설명 |
|---|---|---|
| C 등록 | GET/POST `/board/register` | 캐릭터 · 사진(미리 준비한 8장) · 서비스명 · 학교 · 소개글 |
| R 목록 | GET `/board/list` | 3열 사진 그리드, `?writer=` 로 캐릭터별 보기 |
| R 상세 | GET `/board/read?bno=` | 사진 + 작성 캐릭터 + 소개글 |
| U 수정 | GET/POST `/board/modify` | 사진 · 서비스명 · 학교 · 글 수정 |
| D 삭제 | POST `/board/remove` | 확인창 후 삭제 |

처음 실행하면 `DataInitializer`가 캐릭터 6명과 피드 8개를 자동으로 넣습니다.

## 추가 기능: 캐릭터 AI DM (Spring AI + RESTful API)
| 기능 | URL | 설명 |
|---|---|---|
| 메시지함 · 대화창 | GET `/dm`, `/dm?writer=` | 인스타그램 DM처럼 캐릭터를 골라 대화 |
| DM 보내기 | POST `/api/dm` | `@RestController` + `ResponseEntity`로 JSON 응답 |
| 지난 대화 | GET `/api/dm/messages?writer=` | DB에 저장된 대화 불러오기 |
| 대화 지우기 | DELETE `/api/dm/messages?writer=` | 204 No Content |

- 캐릭터 설정 + DB의 피드 + 서비스 기획 자료(`resources/knowledge/*.md`)를 프롬프트에 넣어 **ChatClient**로 답장을 만듭니다.
- **ChatMemory**(MessageWindowChatMemory, 최근 20개)가 대화를 기억하고, 저장소는 JPA로 직접 구현한 `JpaChatMemoryRepository` → `tbl_dm_message` 테이블입니다.
- 로그인이 없으므로 무작위 방문자 ID 쿠키(`DMID`)로 대화방을 구분합니다. 같은 브라우저면 탭을 닫거나 서버를 다시 켜도 대화가 이어집니다.
- 자료에 없는 내용은 지어내지 않도록 프롬프트에 규칙을 두었습니다.

## 테스트
- `BoardRepositoryTests` : JPA C·R·U·D + Querydsl 검색 (6개, `@Transactional` 롤백)
- `DmMemoryTests` : ChatMemory 저장 · 조회 · 20개 창 · 삭제 (4개)

## ERD
- `tbl_member` (email PK, pwd, name, profile_image, intro, regdate, moddate)
- `tbl_board` (bno PK, title, content, image_name, school, writer_email FK → tbl_member.email, regdate, moddate)
- `tbl_dm_message` (mno PK, conversation_id, writer_email FK → tbl_member.email, role, content, regdate, moddate)
- 캐릭터(Member) 1 : N 피드(Board), 캐릭터(Member) 1 : N 대화 메시지(DmMessage)

## 실행 방법
1. MariaDB에 `springex` 데이터베이스와 `springuser` 계정을 준비합니다 (`src/main/resources/application.properties`).
2. Upstage API 키를 환경변수 `UPSTAGE_API_KEY`로 등록합니다.
   - Windows 사용자 환경변수에 등록하거나, IntelliJ Run Configuration의 Environment variables에 `UPSTAGE_API_KEY=키` 입력
   - 키가 없어도 앱은 실행되고, DM만 "키 설정 확인" 안내가 나옵니다. (키는 코드에 넣지 않습니다)
3. IntelliJ에서 프로젝트를 열고 JDK 21로 `Chap13NewApplication`을 실행합니다.
4. 브라우저에서 http://localhost:8009 에 접속합니다.

## 이미지 안내
- 서비스 아이디어: 고등학생 창업 수업 팀 기획을 각색했습니다 (학교 이름은 가상).
- 캐릭터와 피드 사진은 미리 만들어 둔 AI 생성 이미지입니다 (실제 촬영 사진 아님).
