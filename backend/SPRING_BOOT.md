# Spring Boot · PostgreSQL 전환 정리

4인 팀 프로젝트 제때약의 백엔드를 개인이 Spring Boot와 PostgreSQL로 전환한 버전입니다.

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

API 주소와 MyBatis는 그대로입니다.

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
