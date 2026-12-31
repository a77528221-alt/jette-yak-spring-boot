# Spring Boot · PostgreSQL · JPA · Spring Security 전환 정리

4인 팀 프로젝트 제때약의 백엔드를 개인이 Spring Boot, PostgreSQL, JPA(캘린더), Spring Security로 전환한 버전입니다.

## 실행

1. Java 21을 준비합니다. Tomcat과 Gradle은 따로 설치하지 않아도 됩니다.
2. `src/main/resources/config/db.properties`를 만듭니다. 내용은 같은 폴더의 `db_properties_readme.txt`를 참고합니다.
3. 처음 한 번은 테이블과 연습용 데이터를 만들면서 실행합니다.
   `./gradlew bootRun --args='--spring.sql.init.mode=always'`
4. 다음부터는 `backend` 폴더에서 `./gradlew bootRun`만 실행합니다. (Windows는 `gradlew.bat bootRun`)

빌드는 `./gradlew bootJar`이고, 결과는 `build/libs/`에 생깁니다.
로그 위치는 기본 `c:/logs`이며 JAR 실행 시 `-DLOG_DIR=폴더`로 바꿀 수 있습니다.

## 바뀐 것

| 전 | 후 |
|---|---|
| Spring Framework 5.3 | Spring Boot 3.5 (Spring 6.2) |
| Maven `pom.xml` | Gradle `build.gradle` |
| 외부 Tomcat 9에 WAR 배포 | Tomcat이 들어 있는 JAR 실행 |
| `web.xml` | `JetteYakApplication.java` |
| `root-context.xml` | `application.properties` |
| `servlet-context.xml` | `application.properties`, `WebConfig.java` |
| `javax.servlet`, `javax.mail` | `jakarta.servlet`, `jakarta.mail` |
| DB 연결 관리 DBCP2 | HikariCP (Boot 기본) |
| `WEB-INF/mybatis` | `src/main/resources/mybatis` |
| `main.jsp` | `static/main.html` |

API 주소는 그대로이고, 캘린더 밖의 DB 작업은 계속 MyBatis를 씁니다.

## Oracle에서 PostgreSQL로

- 테이블: `src/main/resources/db/postgres/schema.sql`
- 연습용 데이터: `src/main/resources/db/postgres/data.sql` (가짜 회원과 가짜 약. 비밀번호는 `practice1234`)
- 회원, 처방전, 일정 같은 기본 테이블 14개는 원본 생성 파일이 없어 코드의 SQL을 보고 다시 만들었습니다. 원본 Oracle 테이블과 자료형이나 길이가 다를 수 있습니다.

| Oracle | PostgreSQL |
|---|---|
| `NVL` | `COALESCE` |
| `SYSDATE` | `utc_now()` (직접 만든 함수) |
| `SYSDATE + 9/24` | `kst_now()` (직접 만든 함수) |
| `ROWNUM` | `LIMIT` |
| `시퀀스.NEXTVAL` | `NEXTVAL('시퀀스')` |
| `INSTR` | `STRPOS` |
| `CONNECT BY LEVEL` | `GENERATE_SERIES` |
| `CLOB`, `VARCHAR2`, `NUMBER` | `TEXT`, `VARCHAR`, `BIGINT` 등 |

PostgreSQL은 트랜잭션 안에서 SQL 하나가 실패하면 나머지도 모두 취소됩니다. 그래서 중복 저장은 오류를 잡는 대신 `ON CONFLICT DO NOTHING`으로 건너뜁니다.

전환 중 원본에도 있던 오류를 하나 고쳤습니다. 다른 사람이 내 댓글에 답글을 달면 회원 탈퇴가 실패하던 문제입니다.

`src/main/resources/db/*.sql`, `tools/push/ApplyPushMigration.java`, `tools/qa/IngredientIndexDatabaseCheck.java`는 원본 Oracle용이며 PostgreSQL에서는 쓰지 않습니다.

## 캘린더를 MyBatis에서 JPA로

코드는 `com.app.schedule`에 있고, 캘린더의 DB 작업은 `ScheduleDAO`가 모아서 처리합니다.

| 전 (MyBatis) | 후 (JPA) |
|---|---|
| 테이블 한 줄을 `Map`이나 DTO로 다룸 | 엔티티 `Schedule`, `CabinetMedication`, `RoutineMedication`, `Medication` |
| `INSERT` 문 작성 | `save` |
| `UPDATE` 문 작성 | 조회한 엔티티의 값을 바꾸면 JPA가 `UPDATE` 실행 (변경 감지) |
| `JOIN`으로 약 이름 조회 | `JOIN FETCH` (일정이 여러 개여도 SQL 1번) |

- SQL 3개는 MyBatis에 남겼습니다. 달력 월별 요약, 처방약 일시 중지, 중지한 처방약 조회입니다. 처방전과 복용 상태 테이블을 함께 계산해서 SQL이 더 알맞습니다.
- JPA와 MyBatis는 같은 트랜잭션을 씁니다. JPA가 저장을 미루면 MyBatis가 못 볼 수 있어 저장 직후 `flush`합니다.
- 약 정보 동기화는 저장점(`NESTED`)이 필요한데 JPA 트랜잭션이 지원하지 않아 `jdbcTransactionManager`를 따로 씁니다.
- 테이블은 `schema.sql`로 만듭니다. JPA는 서버를 켤 때 테이블과 엔티티가 맞는지만 검사하므로, DB가 꺼져 있거나 테이블이 없으면 서버가 켜지지 않습니다.
- 달라진 점: `99:99`나 빈칸 같은 잘못된 시간은 저장하지 않고 400 오류로 알려 줍니다.

## 로그인·권한을 Spring Security로

코드는 `com.app.security`에 있습니다.

| 전 | 후 |
|---|---|
| 컨트롤러마다 세션에서 로그인 여부 확인 | `SecurityConfig` 한곳에서 주소별로 확인 |
| 컨트롤러마다 관리자인지 확인 | `hasRole("ADMIN")` |
| 세션에 `userId`, `isAdmin`을 직접 저장 | `LoginUser`를 Spring Security가 보관 |
| 비밀번호 SHA-256 | BCrypt |
| CSRF 방어는 푸시 알림에만 있음 | 모든 저장·수정·삭제 요청에 적용 |

- 따로 허용하지 않은 주소는 모두 로그인이 필요합니다. 새 API를 만들고 권한 설정을 잊어도 공개되지 않습니다.
- 같은 가족인지, 보호자인지는 DB를 봐야 해서 `UserAccess`가 계속 확인합니다.
- 예전 SHA-256 비밀번호도 로그인할 수 있고, 로그인에 성공하면 BCrypt로 바꿔 저장합니다.
- 화면은 `XSRF-TOKEN` 쿠키 값을 `X-XSRF-TOKEN` 헤더로 보냅니다. (`frontend/src/utils/csrf.ts`) Postman 같은 도구로 저장 요청을 보낼 때도 필요하며, 쿠키는 `GET /api/auth/csrf`로 받습니다.
- 달라진 점: 로그인하지 않은 요청은 모두 401입니다. 전에는 커뮤니티와 관리자 API가 403이었습니다. 새 비밀번호는 72바이트(영문 72자, 한글 24자)까지입니다.
- 전에 만든 DB를 계속 쓴다면 비밀번호 칸을 먼저 늘려야 합니다. `ALTER TABLE users ALTER COLUMN password_hash TYPE VARCHAR(100);`
