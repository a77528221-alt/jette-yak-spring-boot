# 제때약 (Jette-Yak)

처방전과 영양제를 등록하고, 가족의 복약 일정까지 함께 관리하는 웹 서비스입니다.

**4명이 함께 만든 팀 프로젝트**이며, 이 저장소는 완성된 프로젝트를 개인이 최신 기술로 전환한 버전입니다.
첫 커밋이 팀 프로젝트 원본이고, 그다음 커밋부터 개인 전환 작업입니다. 전환에는 AI 도구(Claude Code)를 활용했습니다.

| 메인 | 캘린더 | 가족 |
|---|---|---|
| ![메인](docs/screenshots/02-main.png) | ![캘린더](docs/screenshots/03-calendar.png) | ![가족](docs/screenshots/04-family.png) |

화면의 회원과 약은 모두 연습용 가짜 데이터입니다.

## 전환한 것

| 전 | 후 |
|---|---|
| Spring Framework 5.3 + Maven | Spring Boot 3.5 + Gradle |
| Oracle | PostgreSQL |
| MyBatis | 캘린더는 JPA, 나머지는 MyBatis |
| 컨트롤러마다 로그인 확인, SHA-256 | Spring Security, BCrypt, CSRF 방어 |
| JavaScript (React) | TypeScript (React) |

## 전환하면서 고친 버그

- 처방전 삭제 확인창에 "복약 일정이 함께 삭제됩니다" 경고가 나오지 않던 문제
- 다른 사람이 내 댓글에 답글을 달면 회원 탈퇴가 실패하던 문제

## 실행

1. PostgreSQL과 Java 21, Node.js 22.18 이상을 준비합니다.
2. 백엔드: [설정과 실행 방법](backend/SPRING_BOOT.md)
3. 프론트: `frontend` 폴더에서 `npm install` 후 `npm run dev`

## 문서

- [백엔드 전환 정리](backend/SPRING_BOOT.md)
- [프론트 전환 정리](frontend/README.md)
- [모바일 웹·PWA](docs/pwa.md)
- [웹 푸시 알림](docs/web-push.md)
- [성분 연결 점검](docs/ingredient-index.md)
