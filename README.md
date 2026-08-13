# Habit Tracker Backend

## 프로젝트 소개

사용자가 습관을 만들고 습관별 수행 내용과 상태를 기록할 수 있도록 REST API를 제공하는 Habit Tracker 백엔드 서버입니다. Spring Boot와 Spring Data JPA로 회원·습관·수행 기록을 계층화하고, JWT 인증 정보와 리소스 소유권 검증을 결합해 사용자별 데이터를 분리합니다.

- Frontend Repository: https://github.com/lms3140/habit_tracker
- Backend Repository: 현재 저장소

## 주요 기능

- 회원가입, 로그인 및 내 정보 조회
- BCrypt 비밀번호 해시와 JWT 기반 인증
- 습관 생성·단건/목록 조회·수정·soft delete
- 습관별 수행 기록 생성·조회·수정·soft delete
- 인증된 회원을 기준으로 한 Habit/HabitDay 소유권 검증
- 사용자별 활성 습관과 습관별 활성 수행 기록 수 조회
- 공통 형식의 API 예외 응답
- 서버 상태 확인용 공개 health check

## 기술 스택

| 기술                           | 프로젝트 내 역할                                  |
| ------------------------------ | ------------------------------------------------- |
| Java 21                        | Gradle Toolchain 기반 애플리케이션 실행 환경      |
| Spring Boot 4.0.1 / Spring MVC | REST Controller 구성과 요청·응답 처리             |
| Spring Security                | 공개/보호 API 분리, stateless 보안 필터 체인 구성 |
| Spring Data JPA / Hibernate    | 엔티티 영속화, 파생 쿼리와 JPQL 집계 쿼리 실행    |
| JJWT 0.11.5                    | HS256 JWT 발급, 서명·만료 검증, 인증 객체 생성    |
| SQLite                         | 개발 및 배포 프로필의 관계형 데이터 저장소        |
| Lombok                         | 생성자, getter, DTO 보일러플레이트 축소           |
| Gradle                         | 의존성·빌드 관리                                  |

## 시스템 구조

Controller는 HTTP 요청과 DTO 변환을 담당하고, Service는 인증 회원 확인·소유권 검사·상태 변경·조회 조합을 수행합니다. Repository는 JPA 파생 쿼리와 JPQL을 통해 SQLite에 접근합니다.

```mermaid
flowchart LR
    Client --> Filter[JWT Authentication Filter]
    Filter --> Context[SecurityContext]
    Context --> Controller
    Controller --> Service
    Service --> Repository[Spring Data JPA Repository]
    Repository --> DB[(SQLite)]
```

`/user/sign-up`, `/user/login`, `/health`와 OPTIONS 요청은 공개하고, 그 외 요청은 인증을 요구합니다. 서버는 세션을 생성하지 않으며 JWT 필터를 `UsernamePasswordAuthenticationFilter` 앞에 배치합니다.

## 데이터 모델

```mermaid
erDiagram
    MEMBER ||--o{ HABIT : "memberId로 연결"
    HABIT ||--o{ HABIT_DAY : "habitId로 연결"

    MEMBER {
        Long id PK
        String userId UK
        String password
        String nickname
        String role
        String status
    }
    HABIT {
        Long habitId PK
        Long memberId
        String habitTitle
        HabitStatus status
        LocalDateTime deletedAt
    }
    HABIT_DAY {
        Long habitDayId PK
        Long habitId
        int habitIndex
        String completed
        HabitStatus status
        LocalDateTime deletedAt
    }
```

- `Member`: 로그인 ID, 해시된 비밀번호, 닉네임과 회원 상태를 관리합니다.
- `Habit`: `memberId`로 소유 회원을 식별하며 제목과 `ACTIVE | INACTIVE | DELETED` 상태를 관리합니다.
- `HabitDay`: `habitId`로 소속 습관을 식별하며 순서, 수행 여부, 메모, 장소·난이도·컨디션을 저장합니다.
- 엔티티 사이에 `@ManyToOne` 같은 JPA 연관관계나 외래 키 제약 애너테이션을 두지 않고 ID 컬럼으로 연결합니다. 따라서 위 다이어그램은 코드상 ID 참조를 나타냅니다.

## 주요 구현 내용

### 1. 계층 분리와 JPA 기반 REST API

**요구사항 →** 회원, 습관, 수행 기록의 HTTP 처리와 비즈니스 규칙, 데이터 접근 책임을 분리해야 했습니다.

**구현 방식 →** `Controller → Service → JpaRepository` 흐름으로 각 도메인을 나누고, 외부 응답에는 엔티티 대신 DTO를 사용했습니다. Service가 엔티티 조회, 소유권 확인, 상태 변경과 응답 데이터 조합을 담당합니다.

**코드상 핵심 포인트 →** 습관과 수행 기록 수정·삭제 메서드에 `@Transactional`을 적용해 조회한 엔티티의 변경을 하나의 트랜잭션에서 반영합니다. 생성은 `save`, 조회는 파생 쿼리와 JPQL을 용도에 맞게 사용합니다.

### 2. JWT 인증과 Spring Security

**요구사항 →** 서버 세션 없이 보호 API에서 요청 사용자를 식별해야 했습니다.

**구현 방식 →** 로그인 시 `userId`로 회원을 조회한 뒤 BCrypt로 비밀번호를 비교합니다. 성공하면 회원 PK를 subject로 담아 HS256 방식의 1시간 유효 JWT를 발급합니다.

**코드상 핵심 포인트 →** `JwtAuthenticationFilter`가 `Authorization: Bearer {token}` 헤더를 읽고 서명과 만료를 검증합니다. 검증된 회원 ID를 `UserPrincipal`에 담은 `UsernamePasswordAuthenticationToken`을 `SecurityContext`에 저장하며, Controller는 `@AuthenticationPrincipal`로 ID를 전달받습니다. JWT 비밀키는 코드에 포함하지 않고 `jwt.secret` 설정으로 주입합니다.

### 3. 인증을 넘어선 사용자 데이터 소유권 검증과 soft delete

**요구사항 →** 인증된 사용자라도 다른 회원의 습관이나 수행 기록을 조회·변경하지 못하게 해야 했습니다.

**구현 방식 →** Habit 작업은 `Habit.isOwner(memberId)`로 소유자를 확인합니다. HabitDay 작업도 먼저 상위 Habit을 조회해 같은 검사를 통과한 경우에만 목록 조회, 생성, 수정 또는 삭제를 진행합니다. 수정 시에는 `habitDayId + habitId` 복합 조건으로 수행 기록이 해당 습관에 속하는지도 확인합니다.

**코드상 핵심 포인트 →** 소유권이 다르면 `AccessDeniedException`으로 차단합니다. 삭제 시 행을 물리적으로 제거하지 않고 `status`를 `DELETED`로, `deletedAt`을 현재 시각으로 변경합니다. 활성 습관 목록, 수행 기록 목록과 집계 쿼리는 `ACTIVE` 상태만 조회합니다.

### 4. 목록 집계와 공통 예외 응답

**요구사항 →** 습관 목록마다 수행 기록 수를 제공하면서 반복 조회를 피하고, API 오류 형식을 한곳에서 관리해야 했습니다.

**구현 방식 →** 먼저 회원의 활성 습관을 조회하고, 습관 ID 목록을 JPQL `GROUP BY`·`COUNT` 쿼리에 전달해 습관별 `ACTIVE` HabitDay 수를 한 번에 가져옵니다. Service에서 결과를 Map으로 변환해 `HabitDto.doneCount`에 결합합니다.

**코드상 핵심 포인트 →** `@RestControllerAdvice`가 리소스 없음은 404, 소유권 위반은 403, 파라미터 타입 불일치는 400, 처리되지 않은 예외는 500으로 변환합니다. MVC 예외 응답은 `timestamp`, `status`, `error`, `message`, `path` 구조로 통일하며, Security 필터 단계의 미인증/접근 거부는 각각 401/403으로 응답합니다.

## 인증 흐름

```mermaid
sequenceDiagram
    actor Client
    participant MemberController
    participant MemberService
    participant MemberRepository
    participant JwtTokenProvider
    participant JwtFilter as JwtAuthenticationFilter
    participant SecurityContext
    participant ProtectedController

    Client->>MemberController: POST /user/login
    MemberController->>MemberService: userId, password
    MemberService->>MemberRepository: findByUserId(userId)
    MemberService->>MemberService: BCrypt 비밀번호 비교
    MemberService->>JwtTokenProvider: createToken(memberId)
    JwtTokenProvider-->>MemberService: JWT
    MemberService-->>MemberController: token, status
    MemberController-->>Client: 로그인 응답
    Client->>JwtFilter: Authorization: Bearer JWT
    JwtFilter->>JwtTokenProvider: 서명·만료 검증
    JwtTokenProvider-->>JwtFilter: UserPrincipal(memberId)
    JwtFilter->>SecurityContext: Authentication 저장
    SecurityContext->>ProtectedController: 인증된 요청 전달
```

토큰의 클라이언트 저장 방식은 이 백엔드 저장소의 범위에 포함하지 않습니다.

## 사용자 데이터 접근 흐름

```mermaid
flowchart LR
    Principal[인증된 memberId] --> Resource[Habit 또는 HabitDay 요청]
    Resource --> HabitLookup[상위 Habit 조회]
    HabitLookup --> Owner{Habit.memberId 일치?}
    Owner -- 예 --> Process[조회·생성·수정·삭제 처리]
    Owner -- 아니요 --> Deny[접근 차단]
```

Habit 단건 조회는 소유자가 아니면 리소스를 찾을 수 없는 것처럼 404로 처리하고, Habit 수정·삭제 및 HabitDay 작업의 소유권 위반은 403으로 처리합니다.

## API

| Method | Endpoint                           | 설명                                              |  인증  |
| ------ | ---------------------------------- | ------------------------------------------------- | :----: |
| GET    | `/health`                          | 서버 상태 확인                                    | 불필요 |
| POST   | `/user/sign-up`                    | 회원가입                                          | 불필요 |
| POST   | `/user/login`                      | 로그인 및 JWT 발급                                | 불필요 |
| GET    | `/user/me`                         | 인증된 회원 정보 조회                             |  필요  |
| GET    | `/habit/get-one?habitId={habitId}` | 소유한 습관 단건 조회                             |  필요  |
| GET    | `/habit/list`                      | 활성 습관 및 습관별 활성 수행 기록 수 조회        |  필요  |
| POST   | `/habit/add`                       | 습관 생성                                         |  필요  |
| POST   | `/habit/update`                    | 습관 제목 수정                                    |  필요  |
| POST   | `/habit/remove`                    | 습관 soft delete                                  |  필요  |
| GET    | `/habit-day/{habitId}`             | 습관의 활성 수행 기록 목록 조회                   |  필요  |
| POST   | `/habit-day/save`                  | `habitDayId` 유무에 따라 수행 기록 생성 또는 수정 |  필요  |
| POST   | `/habit-day/remove`                | 수행 기록 soft delete                             |  필요  |

## 프로젝트 구조

```text
src/main
├─ java/com/me/habit
│  ├─ config/       # Spring Security와 CORS 설정
│  ├─ controller/   # 회원·습관·수행 기록 REST API와 전역 예외 처리
│  ├─ dto/          # 요청·응답 전용 객체
│  ├─ entity/       # Member, Habit, HabitDay JPA 엔티티
│  ├─ exception/    # 도메인 예외 클래스
│  ├─ repository/   # Spring Data JPA Repository와 JPQL 집계
│  ├─ security/     # JWT 발급·검증, 인증 필터, 비밀번호 인코더
│  └─ service/      # 비즈니스 로직과 소유권 검증
└─ resources/       # 공통 및 프로필별 애플리케이션 설정
```

## 실행 방법

### 1. 사전 요구사항

- JDK 21
- 별도 SQLite 설치는 필요하지 않으며 JDBC 드라이버를 사용합니다.

### 2. JWT 비밀키 설정

`JwtTokenProvider`가 읽는 `jwt.secret` 값을 환경변수로 전달합니다. HS256 키로 사용할 충분히 긴 임의 문자열을 사용하고 저장소에 커밋하지 않습니다.

```powershell
$env:JWT_SECRET = "32바이트-이상의-임의-비밀키로-교체"
```

```bash
export JWT_SECRET="32바이트-이상의-임의-비밀키로-교체"
```

### 3. 빌드 및 실행

Windows:

```powershell
.\gradlew.bat build
.\gradlew.bat bootRun
```

macOS/Linux:

```bash
./gradlew build
./gradlew bootRun
```

기본 활성 프로필은 `dev`이며 SQLite 데이터베이스는 프로젝트의 `data` 디렉터리를 사용합니다. Hibernate 설정은 현재 `ddl-auto=update`입니다. 배포 시에는 `prod` 프로필의 데이터베이스 경로를 실행 환경에 맞게 관리해야 합니다.

## 보안 관련 처리

- 회원 비밀번호 BCrypt 해시 저장 및 로그인 시 해시 비교
- 외부 설정으로 주입한 비밀키를 이용한 HS256 JWT 서명
- JWT 서명·만료 검증과 Bearer Token 인증
- `STATELESS` 세션 정책, form login·HTTP Basic 비활성화
- 회원가입·로그인·health check 외 API 인증 필수
- Habit 및 HabitDay 처리 전 인증 회원과 Habit 소유자 비교
- 허용 origin을 지정한 CORS 설정

## 관련 저장소

- Frontend Repository: https://github.com/lms3140/habit_tracker
- Backend Repository: 현재 저장소

## 개선할 점

- JWT 인증, 소유권 위반, soft delete와 집계 결과를 검증하는 통합 테스트 보강
- `ddl-auto=update` 대신 Flyway 또는 Liquibase를 도입해 스키마 변경 이력 관리
- OpenAPI 기반 API 명세와 요청 DTO validation을 추가해 입력·오류 계약 명확화
