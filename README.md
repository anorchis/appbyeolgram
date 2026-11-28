# 앱별그램 ✦ 캐릭터가 소개하는 우리 학교 창업 서비스 피드

스프링 기말고사 과제입니다. 수업에서 배포한 chap13 소스(Board · Member)를 바탕으로,
인스타그램처럼 사진 피드를 올리고 보는 게시판을 만들었습니다.
캐릭터 6명이 고등학생 창업 서비스 8개(공못 · 급식GO · 줍줍 · 엄.um · 다담다 · 덜내기 · 잡스텝 · 교복잇)를 소개합니다.

## 기술 스택
- Spring Boot 4.1 (Java 21), Spring Web MVC
- Spring Data JPA (Hibernate), JPQL
- Thymeleaf (layout fragment)
- MariaDB
- Lombok, DevTools, Gradle

## 구현 기능 (CRUD)
| 기능 | URL | 설명 |
|---|---|---|
| C 등록 | GET/POST `/board/register` | 캐릭터 · 사진(미리 준비한 8장) · 서비스명 · 학교 · 소개글 |
| R 목록 | GET `/board/list` | 3열 사진 그리드, `?writer=` 로 캐릭터별 보기 |
| R 상세 | GET `/board/read?bno=` | 사진 + 작성 캐릭터 + 소개글 |
| U 수정 | GET/POST `/board/modify` | 사진 · 서비스명 · 학교 · 글 수정 |
| D 삭제 | POST `/board/remove` | 확인창 후 삭제 |

처음 실행하면 `DataInitializer`가 캐릭터 6명과 피드 8개를 자동으로 넣습니다.

## ERD
- `tbl_member` (email PK, pwd, name, profile_image, intro, regdate, moddate)
- `tbl_board` (bno PK, title, content, image_name, school, writer_email FK → tbl_member.email, regdate, moddate)
- 캐릭터(Member) 1 : N 피드(Board)

## 실행 방법
1. MariaDB에 `springex` 데이터베이스와 `springuser` 계정을 준비합니다 (`src/main/resources/application.properties`).
2. IntelliJ에서 프로젝트를 열고 JDK 21로 `Chap13NewApplication`을 실행합니다.
3. 브라우저에서 http://localhost:8009 에 접속합니다.

## 이미지 안내
- 서비스 기획: 영남공고 · 유성여고 · 부산컴고 학생 창업 프로젝트
- 캐릭터와 피드 사진은 미리 만들어 둔 AI 생성 이미지입니다 (실제 촬영 사진 아님). 앱 실행 중에는 AI 기능을 쓰지 않습니다.
