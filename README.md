# SNS Backend

회원·게시물·소셜 그래프를 분리한 Spring Boot 멀티모듈 백엔드입니다. 헥사고날 아키텍처를 적용해 HTTP, 비즈니스 로직, 영속성 계층의 결합을 낮추고 서비스별 독립 확장을 목표로 구성했습니다.

| 항목 | 내용 |
|---|---|
| 프로젝트 기간 | 2026년 6월부터 진행 |
| README 정리일 | 2026-10-13 |
| 역할 | 백엔드 구조 설계 및 회원·게시물·소셜 그래프 API 구현 |
| 기술 | Java 21, Spring Boot, Spring Security, JPA, PostgreSQL, Gradle, Docker |

## 본인 기여

- 멀티모듈 및 헥사고날 아키텍처 설계
- 회원, 차단, 알림 설정 도메인과 서비스 구현
- 게시물, 댓글, 좋아요, 북마크 도메인과 서비스 구현
- 팔로우 관계 저장·조회 및 REST API 구현
- JWT 인증 계층과 예외 처리 구성
- 서비스 단위 테스트와 OpenAPI 명세 작성

## 핵심 기능

- 회원가입·로그인·프로필 수정·비밀번호 변경·회원 탈퇴
- 사용자 차단과 알림 설정
- 게시물 CRUD, 댓글, 좋아요, 북마크
- 팔로우·언팔로우와 팔로워/팔로잉 수 조회
- JWT 기반 인증과 서비스별 보안 설정
- OpenAPI 명세 및 서비스 단위 테스트

## 구조

| 모듈 | 역할 |
|---|---|
| `member-service` | 회원, 인증, 차단, 알림 설정 |
| `post-service` | 게시물, 댓글, 좋아요, 북마크 |
| `graph-service` | 팔로우 관계와 소셜 그래프 |
| `common` | 서비스 간 공통 코드 |
| `docs/api-spec.yaml` | API 명세 |

각 서비스는 `adapter/in`, `application/port`, `application/service`, `adapter/out`, `domain`으로 나뉩니다.

```text
.
├── common/                 # 공통 코드
├── member-service/         # 회원·인증·차단·알림
├── post-service/           # 게시물·댓글·좋아요·북마크
├── graph-service/          # 팔로우 관계
├── docs/                   # API 및 설계 문서
├── docker-compose.yml      # PostgreSQL 등 로컬 인프라
└── build.gradle.kts        # 공통 빌드 설정
```

## 실행 준비

Java 21과 Docker가 필요합니다. 비밀값은 저장소에 포함하지 않으며 다음 환경변수로 주입합니다.

```bash
export SNS_DB_USERNAME=sns
export SNS_DB_PASSWORD='<local-password>'
export SNS_JWT_SECRET='<at-least-256-bit-secret>'
docker compose up -d
./gradlew test
```

서비스 포트는 회원 `8081`, 게시물 `8082`, 그래프 `8083`입니다.

## 검증 상태

핵심 서비스 테스트(`MemberServiceTest`, `PostServiceTest`, `FollowServiceTest`)를 통과했습니다. 전체 컨텍스트 테스트는 로컬 PostgreSQL이 실행 중이어야 합니다.

## 참고 문서

- [API 명세](docs/api-spec.yaml)
- [초기 구조 및 설계 해설](docs/phase0.md)

## 라이선스

별도 라이선스가 명시되지 않았습니다. 재사용 전에 저장소 소유자의 허가가 필요합니다.
