# Phase 0 — 뼈대 구축 해설

> **대상:** 백엔드를 처음 시작하는 전공생  
> **목표:** "코드를 짜기 전에 집을 먼저 짓는다" — 빌드, 구조, 인프라, CI가 모두 갖춰진 상태를 만든다

---

## 왜 Phase 0가 필요한가

실제 프로젝트는 코드보다 **환경**이 먼저다.  
환경이 없으면 팀원이 합류해도 실행조차 못 한다.

Phase 0에서 달성한 것:

| 체크리스트 | 결과 |
|---|---|
| 기술 스택·버전 고정 | Java 21, Spring Boot 4.1.0, Gradle Kotlin DSL |
| 레포 + 멀티모듈 골격 | `./gradlew build` 성공 |
| 헥사고날 패키지 구조 + `/health` 응답 | 서비스 3개 각자 동작 |
| DB·Kafka·Redis 컨테이너 | `docker compose up -d` 한 줄로 기동 |
| 빌드+테스트 자동화 | git push → GitHub Actions 자동 실행 |

---

## 1. 멀티모듈 구조 — 왜 파일을 여러 폴더로 나눴는가

### 비유: 아파트 vs 단독주택

하나의 `src/` 폴더에 회원·게시물·소셜그래프 코드를 전부 넣으면 **단독주택**이다.  
나중에 "회원 서비스만 따로 배포"하거나 "게시물 서버를 2배로 늘리는" 게 불가능해진다.

멀티모듈은 **아파트 단지**다. 동(모듈)이 분리돼 있지만 같은 단지(레포) 안에 있다.

```
sns-backend/           ← 아파트 단지 (루트 프로젝트)
├── common/            ← 관리실 (공통 코드)
├── member-service/    ← 101동 (회원/인증)
├── post-service/      ← 102동 (게시물/피드)
└── graph-service/     ← 103동 (소셜그래프)
```

### settings.gradle.kts — 단지 입주자 명단

```kotlin
// settings.gradle.kts
rootProject.name = "sns-backend"  // 단지 이름

include("common", "member-service", "post-service", "graph-service")
//  ↑ "이 4개 폴더가 독립적인 모듈입니다" 라고 Gradle에 선언
```

이 파일이 없으면 Gradle은 폴더가 있어도 하나의 프로젝트로만 인식한다.

---

## 2. Gradle Kotlin DSL — 빌드 설정 파일

### 루트 build.gradle.kts — 단지 공용 규칙

```kotlin
// build.gradle.kts (루트)
plugins {
    id("org.springframework.boot") version "4.1.0" apply false
    //                                              ↑ 여기서 버전만 선언, 아직 적용은 안 함
    id("io.spring.dependency-management") version "1.1.7" apply false
}

allprojects {           // 루트 포함 모든 모듈에 적용
    group = "com.example"
    version = "0.0.1-SNAPSHOT"

    repositories {
        mavenCentral()  // 라이브러리를 여기서 다운받음 (npm registry 같은 것)
    }
}
```

**`apply false`의 의미:**  
Spring Boot 플러그인을 "버전 목록에 등록"만 하고 실제 적용은 각 서비스 모듈에 맡긴다.  
덕분에 `member-service/build.gradle.kts`에서 버전을 다시 쓰지 않아도 된다.

### 서비스 모듈 build.gradle.kts — 동별 설정

`member-service`, `post-service`, `graph-service` 모두 같은 구조다.

```kotlin
// member-service/build.gradle.kts
plugins {
    java                            // Java 컴파일 기능 활성화
    id("org.springframework.boot")  // 버전은 루트에서 가져옴 (여기서 안 씀)
    id("io.spring.dependency-management")  // Spring 라이브러리 버전 자동 관리
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)  // "Java 21로 컴파일해"
    }
}

dependencies {
    implementation(project(":common"))  // 같은 레포의 common 모듈 참조
    //                     ↑ ":"는 루트 기준 경로

    implementation("org.springframework.boot:spring-boot-starter-web")
    // ↑ HTTP 서버(Tomcat) + Spring MVC 포함 묶음

    implementation("org.springframework.boot:spring-boot-starter-actuator")
    // ↑ /actuator/health 같은 운영 모니터링 엔드포인트 제공

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    // ↑ JUnit 5, Mockito, AssertJ 등 테스트 도구 묶음

    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    // ↑ Gradle이 JUnit 테스트를 실행하는 데 필요한 런처
}

tasks.named<Test>("test") {
    useJUnitPlatform()
    // ↑ "테스트 엔진으로 JUnit 5를 써라" — 이게 없으면 테스트를 못 찾음
}
```

### common 모듈 — Spring Boot가 없다

```kotlin
// common/build.gradle.kts
plugins {
    java  // Spring Boot 플러그인 없음 — 순수 Java 라이브러리
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}
```

`common`은 서비스가 아니라 **공유 코드 창고**다.  
Spring 없이 Java만으로 충분하기 때문에 Spring Boot 플러그인을 붙이지 않는다.

---

## 3. 헥사고날 아키텍처 — 폴더를 왜 이렇게 나눴는가

### 전통적 계층 구조의 문제

보통 입문 강의에서 배우는 구조:

```
controller/ → service/ → repository/
```

이 구조의 약점: `controller`가 `service`를 직접 알고, `service`가 `JPA Repository`를 직접 알아서  
**HTTP나 DB를 바꾸면 비즈니스 로직도 같이 바꿔야 한다.**

### 헥사고날(포트-어댑터) 구조

```
member-service/src/main/java/com/example/member/
│
├── adapter/              ← 외부 세계와 연결하는 어댑터 (교체 가능)
│   ├── in/
│   │   └── web/          ← HTTP 요청을 받는 어댑터 (Controller가 여기)
│   └── out/
│       └── persistence/  ← DB에 쓰는 어댑터 (JPA Repository가 여기) — Phase 1에서 채움
│
├── application/          ← 비즈니스 규칙 (순수 Java, 외부 의존 없음)
│   ├── port/
│   │   ├── in/           ← "외부가 나를 부를 때 쓰는 인터페이스"
│   │   └── out/          ← "내가 외부를 부를 때 쓰는 인터페이스"
│   └── service/          ← 실제 비즈니스 로직 구현체
│
└── domain/               ← 핵심 도메인 객체 (Member, Post 같은 것) — Phase 1에서 채움
```

**핵심 아이디어:** 비즈니스 로직(`application/`)은 HTTP나 DB를 **직접 알지 못한다.**  
대신 인터페이스(포트)를 통해서만 소통한다.  
덕분에 "DB를 MySQL에서 PostgreSQL로 바꾸는 것"이 비즈니스 로직에 영향을 주지 않는다.

### Phase 0에서 만든 실제 어댑터

```java
// member-service/src/main/java/com/example/member/adapter/in/web/HealthController.java
package com.example.member.adapter.in.web;
//                                   ↑ 이 패키지 위치가 "HTTP 인바운드 어댑터"임을 표현

import com.example.common.response.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController  // "나는 HTTP 요청을 처리하는 클래스" 선언
public class HealthController {

    @GetMapping("/health")       // GET /health 요청을 이 메서드가 처리
    public ApiResponse<String> health() {
        return ApiResponse.ok("member-service is running");
    }
}
```

Phase 0에서는 비즈니스 로직이 없으니 Service, Repository 없이 Controller만 만들었다.  
Phase 1부터 `application/`, `domain/` 폴더가 채워진다.

---

## 4. common 모듈 — ApiResponse

모든 서비스가 HTTP 응답을 같은 형태로 반환하도록 공통 포맷을 정의했다.

```java
// common/src/main/java/com/example/common/response/ApiResponse.java
package com.example.common.response;

// Java 21의 record: 불변 데이터 클래스 (getter, equals, hashCode 자동 생성)
public record ApiResponse<T>(boolean success, T data, String message) {

    // 성공 응답: { "success": true, "data": ..., "message": null }
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data, null);
    }

    // 실패 응답: { "success": false, "data": null, "message": "..." }
    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, null, message);
    }
}
```

`/health` 호출 결과:
```json
{
    "success": true,
    "data": "member-service is running",
    "message": null
}
```

---

## 5. application.yml — 서비스별 설정

세 서비스가 같은 컴퓨터에서 동시에 뜰 수 있도록 **포트를 다르게** 설정했다.

```yaml
# member-service/src/main/resources/application.yml
server:
  port: 8081          # member-service는 8081 포트

spring:
  application:
    name: member-service   # 로그·모니터링에서 이 이름으로 식별

management:
  endpoints:
    web:
      exposure:
        include: health, info  # /actuator/health 엔드포인트 공개
```

| 서비스 | 포트 | 확인 URL |
|---|---|---|
| member-service | 8081 | `GET localhost:8081/health` |
| post-service | 8082 | `GET localhost:8082/health` |
| graph-service | 8083 | `GET localhost:8083/health` |

---

## 6. docker-compose.yml — 인프라를 코드로 관리

**왜 Docker Compose인가?**  
PostgreSQL, Redis, Kafka를 각자 PC에 직접 설치하면 버전이 달라지고 설정이 달라진다.  
`docker-compose.yml`은 "인프라 명세서"다. 파일 하나로 모든 팀원이 동일한 환경을 가진다.

```yaml
# docker-compose.yml (핵심 부분 설명)
services:

  postgres:
    image: postgres:16          # PostgreSQL 16 버전 컨테이너
    container_name: sns-postgres
    ports:
      - "5432:5432"             # 내 PC의 5432 → 컨테이너의 5432로 연결
    environment:
      POSTGRES_USER: sns
      POSTGRES_PASSWORD: sns1234
      POSTGRES_DB: postgres     # 기본 DB (init.sql로 서비스별 DB 추가 생성)
    volumes:
      - postgres-data:/var/lib/postgresql/data
      # ↑ 컨테이너를 재시작해도 데이터가 사라지지 않도록 볼륨에 저장
      - ./infra/postgres/init.sql:/docker-entrypoint-initdb.d/init.sql
      # ↑ 최초 실행 시 이 SQL을 자동으로 실행 (DB 3개 생성)

  redis:
    image: redis:7
    ports:
      - "6379:6379"

  kafka:
    image: bitnami/kafka:3.7    # Zookeeper 없는 KRaft 모드 (Kafka 3.3+ 표준)
    ports:
      - "9092:9092"
    environment:
      KAFKA_CFG_PROCESS_ROLES: controller,broker
      # ↑ 과거엔 Zookeeper + Kafka 두 컨테이너가 필요했음
      #   KRaft 모드는 Kafka 하나로 해결

volumes:              # 데이터 영속성을 위한 볼륨 선언
  postgres-data:
  redis-data:
  kafka-data:
```

### init.sql — MSA의 DB per Service 원칙

```sql
-- infra/postgres/init.sql
-- MSA 원칙: 서비스마다 독립된 DB (다른 서비스가 직접 조회 불가)
CREATE DATABASE member_db;   -- 회원 서비스 전용
CREATE DATABASE post_db;     -- 게시물 서비스 전용
CREATE DATABASE graph_db;    -- 소셜그래프 서비스 전용
```

하나의 PostgreSQL 컨테이너 안에 DB 3개를 분리했다.  
진짜 MSA라면 PostgreSQL 컨테이너 자체를 3개 띄우지만, 학습 환경에서는 이렇게 해도 충분하다.

**실행 방법:**
```bash
docker compose up -d      # 백그라운드로 컨테이너 실행
docker compose ps         # 상태 확인
docker compose down       # 중지 및 컨테이너 삭제 (볼륨은 유지)
docker compose down -v    # 중지 + 볼륨까지 삭제 (데이터 초기화)
```

---

## 7. GitHub Actions CI — 자동화된 품질 게이트

```yaml
# .github/workflows/ci.yml
name: CI

on:
  push:
    branches: [ main, develop ]   # main, develop 브랜치에 push할 때
  pull_request:
    branches: [ main ]            # main으로 PR을 올릴 때

jobs:
  build:
    runs-on: ubuntu-latest        # GitHub 서버(Ubuntu)에서 실행

    steps:
      - name: Checkout
        uses: actions/checkout@v4           # 코드를 서버에 내려받기

      - name: Set up JDK 21
        uses: actions/setup-java@v4
        with:
          java-version: '21'
          distribution: 'temurin'           # Eclipse Temurin (OpenJDK 배포판)

      - name: Setup Gradle
        uses: gradle/actions/setup-gradle@v3  # Gradle 캐시 최적화

      - name: Build and test all modules
        run: ./gradlew build
        # ↑ 로컬에서 실행하는 것과 완전히 동일한 명령어
        #   common, member-service, post-service, graph-service 전부 빌드+테스트
```

**CI가 하는 일:**  
팀원이 코드를 push하면 GitHub 서버에서 자동으로 `./gradlew build`를 돌린다.  
빌드가 깨지거나 테스트가 실패하면 PR을 merge할 수 없다.  
"내 PC에선 됐는데요"를 방지하는 안전망이다.

**활성화 방법 (처음 한 번만):**
```bash
git init
git add .
git commit -m "chore: Phase 0 - multi-module skeleton"
# GitHub에서 새 레포를 만들고:
git remote add origin https://github.com/<username>/<repo>.git
git push -u origin main
# → push 직후 GitHub Actions 탭에서 CI가 돌아가는 것을 볼 수 있다
```

---

## 8. 테스트 클래스 — contextLoads

```java
// member-service/src/test/java/com/example/member/MemberApplicationTests.java
package com.example.member;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest   // Spring 전체 컨텍스트를 실제로 띄워서 테스트
class MemberApplicationTests {

    @Test
    void contextLoads() {
        // 이 메서드가 실행된다 = Spring이 에러 없이 정상적으로 뜬다
        // Phase 0에서는 이것만으로 충분
        // Phase 1부터 여기에 실제 기능 테스트가 추가된다
    }
}
```

`@SpringBootTest`가 하는 일: `MemberApplication.main()`을 테스트 환경에서 실행해  
모든 `@Bean`, `@Controller`, `@Service` 등이 정상적으로 등록되는지 검증한다.

---

## 전체 흐름 요약

```
./gradlew build 실행
       │
       ├─ settings.gradle.kts 읽어서 모듈 4개 인식
       │
       ├─ root build.gradle.kts에서 Spring Boot 플러그인 버전 확인
       │
       ├─ common/ 빌드 → common.jar 생성
       │
       ├─ member-service/ 빌드
       │    ├─ common.jar 참조
       │    ├─ Spring Boot 라이브러리 다운로드 (mavenCentral)
       │    ├─ Java 소스 컴파일
       │    ├─ contextLoads 테스트 실행 → PASS
       │    └─ member-service.jar (실행 가능한 fat jar) 생성
       │
       ├─ post-service/ 빌드 (동일)
       └─ graph-service/ 빌드 (동일)

BUILD SUCCESSFUL
```

---

## Phase 1에서 추가될 것

| 항목 | 위치 |
|---|---|
| 회원 도메인 엔티티 | `member-service/domain/Member.java` |
| DB 연결 (JPA + PostgreSQL) | 각 서비스 `build.gradle.kts` + `application.yml` |
| 회원가입 API | `application/port/in/` → `application/service/` → `adapter/in/web/` |
| 비밀번호 암호화 | `application/service/MemberService.java` |
| JWT 발급 | `member-service` |

---

## Phase 0 총정리 — 무엇을 위해 무엇을 했나

| 한 일 | 목적 | 없었다면 |
|---|---|---|
| `settings.gradle.kts`에 모듈 4개 선언 | Gradle이 멀티모듈을 인식하게 | 폴더만 있고 Gradle은 루트 하나만 봄 |
| 루트 `build.gradle.kts`에 `apply false` | 플러그인 버전을 한 곳에서만 관리 | 서비스 3개마다 버전을 각자 써야 함 |
| 서비스 `build.gradle.kts`에 `useJUnitPlatform()` | Gradle이 JUnit 5 테스트를 찾을 수 있게 | 테스트가 존재해도 "테스트 없음" 오류 |
| 헥사고날 패키지 구조(`adapter/in/web/`) | 나중에 HTTP를 gRPC로 바꿔도 비즈니스 로직 무변경 | 기술 교체 시 로직까지 전부 수정해야 함 |
| `common` 모듈에 `ApiResponse` | 3개 서비스가 응답 포맷을 공유 | 서비스마다 동일한 클래스를 3번 복붙 |
| `application.yml` 포트 분리 (8081·8082·8083) | 3개 서비스를 같은 PC에서 동시 실행 | 포트 충돌로 하나만 켤 수 있음 |
| `docker-compose.yml` + `init.sql` | 명령어 하나로 DB·Kafka·Redis를 동일 버전으로 기동 | 팀원마다 설치 버전·설정이 달라 충돌 |
| DB 3개 분리 (`member_db`·`post_db`·`graph_db`) | MSA 원칙: 서비스가 남의 DB를 직접 못 봄 | 서비스 간 결합이 생겨 독립 배포 불가 |
| `.github/workflows/ci.yml` | push마다 빌드+테스트 자동 실행 | "내 PC에선 됐는데요" 상황 반복 |

**한 줄 요약:**  
Phase 0는 기능 코드가 한 줄도 없지만, **"혼자 짜도, 팀으로 짜도, 어느 PC에서도 동일하게 빌드·실행·테스트되는 환경"** 을 만드는 단계다.

---

## 지금 당장 확인해볼 것

### ① 빌드가 실제로 되는지 확인

```bash
./gradlew build
```

마지막 줄이 `BUILD SUCCESSFUL`이면 완료.  
각 서비스의 실행 가능한 jar 파일이 생성된 것도 확인할 수 있다.

```bash
ls member-service/build/libs/
# member-service-0.0.1-SNAPSHOT.jar  ← 이 jar 하나로 서버를 실행할 수 있음
```

---

### ② 서비스를 직접 실행하고 /health 응답 확인

터미널 3개를 열어 각각 실행한다.

```bash
# 터미널 1
./gradlew :member-service:bootRun

# 터미널 2
./gradlew :post-service:bootRun

# 터미널 3
./gradlew :graph-service:bootRun
```

서버가 뜨면 (`Started MemberApplication`) 새 터미널에서:

```bash
curl localhost:8081/health
# {"success":true,"data":"member-service is running","message":null}

curl localhost:8082/health
# {"success":true,"data":"post-service is running","message":null}

curl localhost:8083/health
# {"success":true,"data":"graph-service is running","message":null}
```

브라우저에서 `localhost:8081/health`를 열어도 동일한 JSON이 보인다.

---

### ③ Docker 컨테이너 실행 및 상태 확인

Docker Desktop이 켜져 있는 상태에서:

```bash
docker compose up -d
```

```bash
docker compose ps
```

정상이면 아래처럼 3개 컨테이너가 모두 `healthy` 상태로 뜬다.

```
NAME           IMAGE              STATUS
sns-postgres   postgres:16        Up (healthy)
sns-redis      redis:7            Up (healthy)
sns-kafka      bitnami/kafka:3.7  Up (healthy)
```

PostgreSQL에 실제로 접속해서 DB가 3개 만들어졌는지 확인:

```bash
docker exec -it sns-postgres psql -U sns -d postgres -c "\l"
```

```
   Name    | Owner
-----------+-------
 graph_db  | sns
 member_db | sns
 post_db   | sns
 postgres  | sns
```

---

### ④ Git 초기화 및 첫 커밋 (CI 활성화 전 필수)

```bash
git init
git add .
git commit -m "chore: Phase 0 - multi-module skeleton"
```

GitHub에서 빈 레포를 새로 만든 뒤:

```bash
git remote add origin https://github.com/<username>/<repo-name>.git
git branch -M main
git push -u origin main
```

push 후 GitHub → **Actions 탭**에서 CI가 자동으로 돌아가는 것을 볼 수 있다.  
초록 체크(✓)가 뜨면 Phase 0 완료.

---

### 확인 체크리스트

- [ ] `./gradlew build` → `BUILD SUCCESSFUL`
- [ ] `curl localhost:8081/health` → JSON 응답
- [ ] `curl localhost:8082/health` → JSON 응답
- [ ] `curl localhost:8083/health` → JSON 응답
- [ ] `docker compose ps` → 3개 컨테이너 `healthy`
- [ ] `docker exec`로 DB 3개 생성 확인
- [ ] GitHub push → Actions 탭에서 CI 통과
