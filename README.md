# Asset OAuth2 JWT

Spring Boot 기반 OAuth2 소셜 로그인 및 JWT 인증 시스템

## 아키텍처

![Architecture](./image/image.png)

## 기술 스택

- Java 17, Spring Boot 3.5.9, Spring Security 6.x
- MySQL, Spring Data JPA, QueryDSL 5.0
- Redis (Lettuce), Redisson 3.27.2
- JJWT 0.12.3

## 빠른 시작

### 1. Docker 실행

```bash
cd docker && docker-compose up -d
```

| 서비스 | 포트 | 사용자 | 비밀번호 |
|--------|------|--------|----------|
| MySQL  | 3306 | root   | root1234! |
| Redis  | 6379 | root   | root1234! |

### 2. 환경 변수

```bash
# OAuth2 (필수 - 각 Provider Console에서 발급)
export GITHUB_CLIENT_ID=xxx
export GITHUB_CLIENT_SECRET=xxx
export GOOGLE_CLIENT_ID=xxx
export GOOGLE_CLIENT_SECRET=xxx
export KAKAO_CLIENT_ID=xxx
export KAKAO_CLIENT_SECRET=xxx
export NAVER_CLIENT_ID=xxx
export NAVER_CLIENT_SECRET=xxx

# JWT (선택 - 기본값 있음)
export JWT_SECRET=your-secret-key-min-32-characters  # 기본값 있음
export JWT_ACCESS_EXPIRE=900000                       # 15분
export JWT_REFRESH_EXPIRE=86400000                    # 24시간
```

### 3. 빌드 및 실행

```bash
./gradlew compileJava   # QueryDSL Q-Class 생성
./gradlew build
./gradlew bootRun --args='--spring.profiles.active=dev'
```

## API 엔드포인트

### 인증

| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | `/oauth2/authorization/{provider}` | OAuth2 로그인 (github, google, kakao, naver) |
| POST | `/api/auth/exchange-token` | 코드 → Access Token 교환 |
| POST | `/api/auth/reissue-token` | Access Token 재발급 (Refresh Cookie 필요) |
| POST | `/api/auth/logout` | 로그아웃 |

**exchange-token:**
```
Request:  { "code": "임시코드" }
Response: { "access": "Bearer eyJ..." }
```

**reissue-token:**
```
Response Header: Authorization: Bearer eyJ...
Response Cookie: refresh={새 UUID}
```

### 사용자 관리 (ADMIN 전용)

| Method | Endpoint | 설명 |
|--------|----------|------|
| POST | `/api/users/roles/add` | 역할 추가 |
| POST | `/api/users/roles/remove` | 역할 제거 |
| POST | `/api/users/delete` | 사용자 삭제 |
| POST | `/api/users/cache/evict` | 사용자 캐시 삭제 |
| POST | `/api/users/cache/evict-all` | 전체 캐시 삭제 |

**역할 요청 Body:**
```json
{ "eno": "a1B2c3D4e5F6", "roleType": "ROLE_OPERATOR" }
```

**역할 종류:** `ROLE_USER`, `ROLE_OPERATOR`, `ROLE_ADMIN`

## 프로젝트 구조

```
src/main/java/com/hello/asset/
├── domain/           # 순수 비즈니스 로직 (외부 의존성 없음)
│   ├── auth/         # Token 값 객체
│   └── user/         # User 엔티티, Repository 인터페이스, 도메인 이벤트
├── application/      # 유스케이스 (AuthService, UserCacheService)
├── infrastructure/   # 기술 구현체 (JPA, Security, Redis, Cache)
└── interfaces/       # REST 컨트롤러
```

**의존성 방향:** `Interfaces → Application → Domain ← Infrastructure`

## 핵심 설계

### 사용자 식별자 (eno)

```
"{provider}::{providerId}" → SHA-256 해시 → 62진수 문자 매핑 → 12자리
예: "github::12345678" → "a1B2c3D4e5F6"
```

### 토큰 흐름

1. **OAuth 콜백**: Access Token을 Redis에 60초 저장, 프론트엔드로 `code` 전달
2. **토큰 교환**: `/api/auth/exchange-token`으로 `code` → Access Token 교환
3. **Refresh Token**: UUID를 HTTP-Only Cookie에 저장, 실제 JWT는 Redis에 저장

### 신규 가입 기본 역할

`ROLE_USER`, `ROLE_ADMIN` (User.java:190-194)

## OAuth2 Provider 설정

각 Provider에서 Redirect URI 등록:

```
http://localhost:8090/login/oauth2/code/{provider}
```

| Provider | Developer Console |
|----------|-------------------|
| GitHub | https://github.com/settings/developers |
| Google | https://console.cloud.google.com/apis/credentials |
| Kakao | https://developers.kakao.com/console/app |
| Naver | https://developers.naver.com/apps |
