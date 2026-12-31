# Spring Boot 전환 정리

4인 팀 프로젝트 제때약의 백엔드를 개인이 Spring Boot로 전환한 버전입니다.

## 실행

1. Java 21을 준비합니다. Tomcat과 Gradle은 따로 설치하지 않아도 됩니다.
2. `src/main/resources/config/db.properties`를 만듭니다. 내용은 같은 폴더의 `db_properties_readme.txt`를 참고합니다.
3. `backend` 폴더에서 `./gradlew bootRun`을 실행합니다. (Windows는 `gradlew.bat bootRun`)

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

SQL, API 주소, Oracle, MyBatis는 그대로입니다.
