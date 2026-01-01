# Asset OAuth2 JWT

Spring Boot 3.5.9 기반 다중 소셜 로그인 및 JWT 인증 시스템

## 아키텍처

![Architecture](./image/image.png)

## 기술 스택

- **Java 17** + **Spring Boot 3.5.9**
- **Spring Security** (OAuth2 Client, JWT)
- **MariaDB** + **Redis** (Lettuce, Redisson)
- **QueryDSL 5.0.0**, JPA, P6Spy
- **JJWT 0.12.3**

## 빠른 시작

### 1. 필수 요구사항

- Java 17+
- MariaDB 10.6+
- Redis 6.0+

### 2. 서비스 실행 (Docker)

```bash
# MariaDB
docker run -d --name mariadb \
  -e MYSQL_ROOT_PASSWORD=your_password \
  -e MYSQL_DATABASE=your_db \
  -p 3306:3306 mariadb:10.6

# Redis
docker run -d --name redis \
  -p 6379:6379 \
  redis:7-alpine redis-server --requirepass your_password
```

### 3. 환경 변수 설정

```bash
# Database
export DB_URL=jdbc:mariadb://localhost:3306/your_db?serverTimezone=Asia/Seoul&rewriteBatchedStatements=true
export DB_USERNAME=root
export DB_PASSWORD=your_password

# Redis
export REDIS_HOST=localhost
export REDIS_PORT=6379
export REDIS_PASSWORD=your_password

# OAuth2 Provider (GitHub, Google, Kakao, Naver)
export GITHUB_CLIENT_ID=your_client_id
export GITHUB_CLIENT_SECRET=your_client_secret
# ... 나머지 provider도 동일

# JWT
export JWT_SECRET=your-secret-key-min-32-characters-long
export JWT_ACCESS_EXPIRE=900000    # 15분
export JWT_REFRESH_EXPIRE=86400000 # 1일
```

### 4. 애플리케이션 실행

```bash
./gradlew clean build
./gradlew bootRun --args='--spring.profiles.active=dev'
```

## 주요 기능

### OAuth2 소셜 로그인
- GitHub, Google, Kakao, Naver 지원
- 최초 로그인 시 자동 회원가입
- SHA-256 기반 12자리 고유 ID(eno) 생성

### JWT 인증
- Access Token: Redis 임시 저장 (60초) → 코드 교환 방식
- Refresh Token: UUID 키로 Redis 저장, 쿠키에는 키만 전달
- 토큰 블랙리스트: 로그아웃/재발급 시 기존 토큰 무효화
- Redisson 분산 락: 동시 토큰 재발급 방지

### 역할 기반 접근 제어
- 3단계 권한: `ROLE_USER`, `ROLE_OPERATOR`, `ROLE_ADMIN`
- 동적 역할 추가/제거 (ADMIN만 가능)

### 캐싱 & 모니터링
- Redis 사용자 캐시
- P6Spy SQL 로깅 (쿼리 실행 시간 추적)
- MDC 요청 추적 (traceId, userEno, roles)

## API 엔드포인트

### 인증 (Public)

```bash
# OAuth2 로그인 시작
GET /oauth2/authorization/{provider}  # provider: github, google, kakao, naver

# 인증 코드 → Access Token 교환
POST /api/auth/exchange-token
Body: { "code": "temporary_code" }

# Access Token 재발급
POST /api/auth/reissue-token
Cookie: refresh=uuid-key

# 로그아웃
POST /api/auth/logout
Cookie: refresh=uuid-key
```

### 사용자 관리 (ADMIN Only)

```bash
# 역할 추가
POST /api/users/roles/add
Body: { "eno": "user_id", "roleType": "ROLE_OPERATOR" }

# 역할 제거
POST /api/users/roles/remove
Body: { "eno": "user_id", "roleType": "ROLE_OPERATOR" }

# 사용자 삭제
POST /api/users/delete
Body: { "eno": "user_id" }

# 특정 사용자 캐시 무효화
POST /api/users/cache/evict
Body: { "eno": "user_id" }

# 모든 사용자 캐시 무효화
POST /api/users/cache/evict-all
```

**인증 필요 API**: `Authorization: Bearer <access_token>` 헤더 필수

## 개발 가이드

### 빌드 & 테스트

```bash
# QueryDSL Q-Class 생성
./gradlew compileJava

# 빌드
./gradlew build

# 테스트
./gradlew test

# 클린 빌드 (generated 폴더 삭제)
./gradlew clean
```

### 프로젝트 구조

**Clean Architecture** 기반 4계층 구조:

```
src/main/java/com/hello/asset/
├── domain/                  # 도메인 모델 & 비즈니스 로직
│   ├── auth/                # 인증 도메인 (토큰, 역할)
│   │   ├── model/           # 엔티티, VO
│   │   └── ...
│   └── user/                # 사용자 도메인
│       ├── model/           # User 엔티티, VO
│       ├── repository/      # Repository 인터페이스
│       ├── event/           # 도메인 이벤트
│       └── exception/       # 도메인 예외
│
├── application/             # 애플리케이션 서비스 (Use Cases)
│   ├── auth/                # 인증 유스케이스
│   │   └── AuthService      # 로그인, 로그아웃, 토큰 재발급
│   └── user/                # 사용자 유스케이스
│       ├── UserCacheService # 사용자 CRUD, 역할 관리
│       └── dto/             # 서비스 레벨 DTO
│
├── infrastructure/          # 외부 의존성 & 기술 구현체
│   ├── persistence/         # JPA 엔티티, 구현체
│   │   ├── common/          # Audit 엔티티, Auditor
│   │   └── user/            # UserEntity, RepositoryImpl
│   ├── security/            # Spring Security & JWT
│   │   ├── oauth/           # OAuth2 설정, 핸들러
│   │   ├── jwt/             # JWT Provider, Filter
│   │   └── filter/          # 인증 필터
│   ├── redis/               # Redis 토큰 저장소
│   ├── cache/               # 캐시 설정, 리스너
│   └── common/              # P6Spy, Clock, Utils
│
└── interfaces/              # 외부 인터페이스 (API)
    └── rest/                # REST API 컨트롤러
        ├── auth/            # AuthController
        └── user/            # UserController
```

**계층 의존성**: `Interfaces` → `Application` → `Domain` ← `Infrastructure`
- Domain은 외부 의존성 없음 (순수 비즈니스 로직)
- Infrastructure는 Domain 인터페이스 구현

## 핵심 설계

### 1. 사용자 식별 (eno)

```java
subjectId = "{provider}::{providerId}"  // 예: "github::12345"
eno = SHA256(subjectId).substring(0, 12)  // 12자리 해시 ID
```

- URL 안전, 비순차적 ID
- 충돌 시 최대 5회 재시도 (exponential backoff)

### 2. 토큰 보안

**Refresh Token은 쿠키에 직접 저장하지 않음**
```
Cookie: refresh=550e8400e29b41d4a716446655440000 (UUID 키)
Redis: {UUID} → JWT Refresh Token (실제 토큰)
```

**이유**:
- 서버측 즉시 무효화 가능
- 쿠키 크기 감소
- 토큰 탈취 시 UUID만으로는 무용지물

### 3. OAuth 콜백 처리

```
OAuth Provider → Backend → Access Token을 Redis에 60초 저장
→ Frontend로 리다이렉트 (code 파라미터)
→ Frontend가 /api/auth/exchange-token 호출
→ Access Token 반환 후 Redis에서 삭제
```

**이유**: URL에 토큰 노출 방지 (브라우저 히스토리)

### 4. 동시성 제어

토큰 재발급 시 Redisson 분산 락 사용
```java
RLock lock = redissonClient.getLock("lock:refresh:" + redisKey)
lock.tryLock(10, 5, TimeUnit.SECONDS)
```

## OAuth2 Provider 설정

각 Provider 설정 시 Redirect URI:

- GitHub: `http://localhost:8090/login/oauth2/code/github`
- Google: `http://localhost:8090/login/oauth2/code/google`
- Kakao: `http://localhost:8090/login/oauth2/code/kakao`
- Naver: `http://localhost:8090/login/oauth2/code/naver`

## CORS 설정

- **허용 Origin**: `http://localhost:3000`
- **Credentials**: true (쿠키 포함)
- **Exposed Headers**: `Authorization`, `Set-Cookie`, `X-Trace-Id`

## 주의사항

### QueryDSL Q-Class 미생성 시

```bash
./gradlew clean compileJava
ls -la src/main/generated/  # 확인
```

### 토큰 재발급 401 오류

```bash
# Redis에 refresh token 존재 확인
redis-cli
> GET {uuid-from-cookie}

# 블랙리스트 확인
> GET blacklist:{token}
```

### 역할 변경 후 캐시 미반영

```bash
# 수동 캐시 무효화 필요
POST /api/users/cache/evict
```


## 프로파일

- **dev**: 개발 환경 (상세 로깅, SQL 출력)
- **prod**: 운영 환경 (경고 레벨, 성능 최적화)

```bash
./gradlew bootRun --args='--spring.profiles.active=prod'
```
