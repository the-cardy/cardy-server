# 아키텍처

## 언제 참조하는가

- 클래스·패키지를 새로 만들 때
- 계층 사이 호출을 추가할 때
- Controller와 Service가 주고받는 타입을 정할 때
- 외부 시스템 연동을 추가할 때

## 빠른 참조

| 항목 | 규칙 |
|---|---|
| 루트 패키지 | `cardy` (`src/main/java/cardy/`) |
| 최상위 패키지 | `common` + 도메인별 패키지 |
| 도메인 패키지 내부 | `api` / `application` / `domain` / `infra` |
| 의존 방향 | `api → application → domain`, `infra`는 안쪽만 참조 |
| DB 접근 | `application`에서 JpaRepository 인터페이스 직접 사용 |
| Port·Adapter | 외부 시스템 연동에만 사용. `~Port`(application), `~Adapter`(infra) |
| Service 개수 | 도메인 패키지마다 하나 |
| Service 입력 | 요청 DTO 금지. 파라미터 4개 이상이면 Command |
| Service 출력 | 엔티티·응답 DTO 금지. ID, 값 객체, Result |
| 비즈니스 로직 | 엔티티 자신의 규칙은 엔티티, 여러 대상을 묶는 흐름은 Service |
| 검증 | ArchUnit 테스트 (`./gradlew build`에 포함) |

## 패키지 구조

```text
src/main/java/cardy/
├── CardyServerApplication.java
├── common/              도메인을 모르는 공통 코드
└── <도메인>/
    ├── api/             Presentation
    ├── application/     Business
    ├── domain/          엔티티, 값 객체
    └── infra/           외부 시스템 연동
```

- MUST: 최상위는 `common`과 도메인별 패키지로만 구성
- MUST: 도메인 패키지 내부는 `api`, `application`, `domain`, `infra` 네 계층
- MUST NOT: `controller`, `service`, `repository`처럼 기술 계층을 최상위 패키지로 사용
- SHOULD: 계층 안의 파일이 많아지면 종류별 서브 패키지로 한꺼번에 분리 (일부 종류만 분리하지 않음)

필요 없는 계층은 만들지 않는다. 외부 연동이 없는 도메인에는 `infra`가 없다.

## 의존 방향

```text
api ──▶ application ──▶ domain
            ▲
            │ Port 구현
          infra ──▶ 외부 시스템
```

| 계층 | 참조할 수 있는 대상 |
|---|---|
| `api` | `application`, `domain`의 enum·값 객체, `common` |
| `application` | `domain`, `common` |
| `domain` | `common` |
| `infra` | `application`, `domain`, `common` |

- MUST: 참조는 바깥에서 안쪽으로만 (`api → application → domain`)
- MUST: `infra`는 안쪽(`application`, `domain`)만 참조
- MUST NOT: `application`에서 `api` 참조
- MUST NOT: `domain`에서 `api`, `application`, `infra` 참조
- MUST NOT: `api`, `application`에서 `infra` 참조
- MUST NOT: `api`에서 엔티티(`@Entity`) 참조

방향만 맞으면 계층을 건너뛸 수 있다. `api`가 `domain`의 enum과 값 객체를 직접 쓰는 것은 허용한다.

## 계층별 책임

### api

| 두는 것 | Controller, 문서화 인터페이스(`~ApiDocs`), 요청 DTO(`~Request`), 응답 DTO(`~Response`) |
|---|---|

- MUST: HTTP 입출력만 담당 (요청 검증, 타입 변환, Service 호출, 응답 생성)
- MUST: 요청 → Service 입력 변환은 요청 DTO가 수행 (`toCommand(...)`)
- MUST: Service 결과 → 응답 변환은 응답 DTO가 수행 (`from(...)`)
- MUST NOT: 비즈니스 로직 작성
- MUST NOT: Repository, Port 직접 호출

### application

| 두는 것 | Service, Port(인터페이스), Repository(인터페이스), Command, Result |
|---|---|

- MUST: 유스케이스의 흐름 조율 (조회, 엔티티 메서드 호출, 저장, Port 호출)
- MUST: 트랜잭션 경계는 Service
- MUST: Service는 도메인 패키지마다 하나 (`<도메인>Service`)
- MUST NOT: 한 도메인에 Service를 여러 개 작성 (`~QueryService`, `~CommandService`, 기능별 Service)
- MUST NOT: HTTP 관련 타입(요청·응답 DTO, 서블릿 API) 참조

Service가 너무 커지면 Service를 나누지 않고, Service 아래에 구현 계층(Reader, Appender 같은 협력 객체)을 두는 방식을 검토한다. 도입은 ADR로 결정한다.

### domain

| 두는 것 | 엔티티, 값 객체, enum, 도메인별 에러 코드 |
|---|---|

- MUST: 엔티티 자신의 상태를 바꾸는 규칙과 검증은 엔티티 메서드로 작성
- MUST: 여러 엔티티, Repository, Port를 묶는 흐름은 Service에 작성
- MUST: 도메인별 에러 코드는 `domain`에 작성 (엔티티가 참조)
- MUST: 에러 코드의 HTTP 상태는 `int`로 보유, 값은 `common`의 상수 사용
- MUST NOT: 엔티티에서 Repository, Port, Service 참조
- MUST NOT: `domain`에서 Spring 웹 타입 참조 (`org.springframework.http`, `org.springframework.web`)

엔티티는 규칙을 어기면 `common`의 예외에 에러 코드를 담아 던진다. 예외를 응답으로 바꾸는 일은 `common`의 전역 핸들러가 맡는다.

엔티티는 JPA 엔티티를 그대로 쓴다. 도메인 객체와 JPA 엔티티를 따로 두지 않는다.

### infra

| 두는 것 | Adapter, 외부 연동용 DTO, 외부 SDK·클라이언트 사용 코드 |
|---|---|

- MUST: 외부 시스템의 형식을 Port가 정한 형식으로 변환
- MUST NOT: 비즈니스 로직 작성

## 데이터 접근

- MUST: DB 접근은 `application`에서 JpaRepository 인터페이스로 직접 수행
- MUST NOT: DB 접근에 Port·Adapter 사용

JPA에 종속되는 것을 받아들이고 계층 수를 줄인 결정이다.

## Port와 Adapter

- MUST: Port는 외부 시스템 연동에만 사용
- MUST: Port는 `application`에 인터페이스로, Adapter는 `infra`에 구현 클래스로 작성
- MUST: 이름은 `~Port`, `~Adapter`
- MUST: Port의 파라미터와 반환 타입은 `domain`·`application`의 타입과 자바 기본 타입만 사용
- MUST NOT: `api`, `application`에서 Adapter, 외부 SDK, 외부 연동용 DTO 참조

## Service의 입력

- MUST NOT: Service가 요청 DTO를 파라미터로 받기
- MUST: Controller가 호출하는 Service의 public 메서드는 파라미터가 4개 이상이면 Command로 묶음 (사용자 ID, 경로의 ID 포함)
- MUST: Command는 `application`에 Service와 같은 패키지에 record로 작성
- MUST: Command 이름은 `<동작><대상>Command`
- MUST: 요청 DTO → Command 변환은 요청 DTO의 `toCommand(...)`에서 수행
- SHOULD: 3개 이하라도 같은 타입의 값이 나란히 오면 Command로 묶음

## Service의 출력

- MUST NOT: Service가 응답 DTO를 반환
- MUST NOT: Service가 엔티티를 반환
- MUST: Service는 `void`, ID, 값 객체, Result 중 하나를 반환 (목록 포함)
- MUST: Result는 `application`에 record로 작성. 이름은 `<대상>Result`
- MUST: Result의 필드는 도메인 타입(enum, 값 객체)과 자바 기본 타입으로 작성
- MUST NOT: Result에 표시용 문자열, 포맷된 값 담기 (응답 DTO의 책임)
- SHOULD: Result는 대상마다 하나를 두고 여러 API가 공유. API별 차이는 응답 DTO에서 처리
- SHOULD: 로직 없이 조회만 하는 경우 Repository가 Result를 직접 조회 (프로젝션)
- SHOULD: 그 외에는 트랜잭션 안에서 엔티티를 Result로 변환

엔티티를 `application` 밖으로 내보내지 않는 이유

- 트랜잭션 밖에서 지연 로딩이 일어나지 않음
- `api`에서 엔티티의 상태를 바꿀 수 없음
- `api`가 테이블 구조와 연관 관계에 묶이지 않음

## common

- MUST: `common`은 도메인 패키지를 참조하지 않음
- MUST: 두 개 이상의 도메인이 쓰고 특정 도메인의 지식이 없는 것만 `common`에 추가. 한 도메인만 쓰면 그 도메인에 둠
- MUST: 하위 패키지는 기능 이름으로 작성 (`config`, `security`, `error`)
- MUST NOT: `util`, `helper` 같은 모음 패키지
- MUST NOT: `common` 하위 패키지 사이의 순환 참조
- SHOULD: 기본은 package-private. 다른 패키지가 쓰는 타입만 public

도메인별 에러 코드는 해당 도메인의 `domain`에 둔다. 공통 응답 형식, 예외 클래스, HTTP 상태 상수, 전역 예외 핸들러는 `common`에 둔다.

### 하위 패키지

| 패키지 | 두는 것 | 참조 가능 |
|---|---|---|
| `common.code` | 응답 코드 계약(`BaseCode`, `ErrorCode`, `SuccessCode`), 공통 코드, HTTP 상태 상수 | 없음 |
| `common.response` | 응답 형식 (`SuccessResponse`, `ErrorResponse`) | `common.code` |
| `common.exception` | `BusinessException`, 전역 예외 핸들러 | `common.code`, `common.response` |
| `common.swagger` | API 문서화 어노테이션(`@ApiSuccess`, `@ApiException`)과 문서 커스터마이저 | `common.code`, `common.response` |
| `common.config` | 설정 클래스 (`SwaggerConfig`) | `common`의 다른 하위 패키지 |

- MUST: `domain`은 `common.code`와 `common.exception.BusinessException`만 참조
- MUST NOT: `common.code`에서 Spring 웹 타입 참조

## 도메인 간 참조

도메인 사이의 호출 방식(공개 API, 이벤트)과 공개 범위는 도메인 설계 이후에 정한다. 그 전까지 다른 도메인의 클래스를 참조해야 하면 사용자에게 확인하고 진행한다.

## 검증

ArchUnit 테스트(`src/test/java/cardy/ArchitectureTest.java`)로 아래 세 가지를 검사한다. 나머지 규칙은 리뷰로 확인한다.

| 검사 | 내용 |
|---|---|
| 참조 방향 | `api → application → domain`, `infra`는 안쪽만 참조 |
| 외부 연동 격리 | `api`와 `application`이 `infra`(Adapter, 외부 연동용 DTO)와 외부 SDK를 참조하지 않음 |
| 도메인 순수성 | `domain`이 Spring 웹 타입(`org.springframework.http`, `org.springframework.web`)을 참조하지 않음 |

- MUST: 외부 SDK 의존성을 추가하면 그 패키지를 `ArchitectureTest`의 `EXTERNAL_SDK_PACKAGES`에 추가
- MUST: ArchUnit 테스트는 `./gradlew build`에 포함
- MUST NOT: 규칙을 통과시키려고 ArchUnit 테스트를 삭제하거나 예외 추가

ArchUnit이 검출하지 못해 리뷰로 확인하는 경우:

- 네 계층 패키지(`cardy.<도메인>.{api,application,domain,infra}`) 밖에 둔 클래스
- 다른 계층의 상수(`static final` 기본 타입·문자열)만 참조하는 코드 (컴파일 시 값이 복사되어 참조가 남지 않음)
- 타입 변환(캐스트)에만 쓰는 참조
- `EXTERNAL_SDK_PACKAGES`에 등록하지 않은 외부 SDK

## 예시

### 입력: 요청 DTO → Command → Service

```java
// api
public record RegisterCardRequest(
        @NotNull Long cardProductId,
        @NotBlank String nickname,
        @NotNull LocalDate issuedDate
) {
    public RegisterCardCommand toCommand(Long memberId) {
        return new RegisterCardCommand(memberId, cardProductId, nickname, issuedDate);
    }
}

// application
public record RegisterCardCommand(Long memberId, Long cardProductId, String nickname, LocalDate issuedDate) {
}
```

파라미터가 3개 이하면 Command 없이 값을 그대로 넘긴다.

```java
myCardService.rename(memberId, cardId, request.nickname());
```

### 출력: Service → Result → 응답 DTO

```java
// application
@Transactional(readOnly = true)
public MyCardResult getCard(Long memberId, Long cardId) {
    MyCard card = myCardRepository.findByIdAndMemberId(cardId, memberId).orElseThrow(...);
    return MyCardResult.from(card);
}

public record MyCardResult(Long id, String nickname, CardCompany company, LocalDate issuedDate) {
    public static MyCardResult from(MyCard card) { ... }
}

// api
@GetMapping("/{cardId}")
public MyCardResponse getCard(@PathVariable Long cardId) {
    return MyCardResponse.from(myCardService.getCard(memberId, cardId));
}
```

조회만 하는 경우 Repository가 Result를 직접 반환한다.

```java
// application
List<MyCardResult> findByMemberId(Long memberId);
```

### 로직의 위치

```java
// domain: 엔티티 자신의 규칙
public void rename(String nickname) {
    if (nickname.isBlank()) { throw ...; }
    this.nickname = nickname;
}

// application: 흐름 조율
@Transactional
public void rename(Long memberId, Long cardId, String nickname) {
    MyCard card = myCardRepository.findByIdAndMemberId(cardId, memberId).orElseThrow(...);
    card.rename(nickname);
}
```

### Port와 Adapter

```java
// application
public interface StoreSearchPort {
    List<Store> searchNearby(Location location);
}

// infra
class KakaoLocalAdapter implements StoreSearchPort {
    // 카카오 API 호출, 응답 DTO를 Store로 변환
}
```

### 나쁜 예

```text
Service가 요청 DTO를 받음            myCardService.register(request)
Service가 엔티티를 반환              public MyCard getCard(...)
Service가 응답 DTO를 반환            public MyCardResponse getCard(...)
Controller가 Repository를 호출       myCardRepository.findById(...)
Service가 Adapter를 직접 참조        private final KakaoLocalAdapter adapter;
DB 접근에 Port 사용                  interface MyCardPersistencePort
엔티티가 Repository를 참조           card.save(myCardRepository)
한 도메인에 Service가 여러 개        MyCardQueryService, MyCardCommandService
```

## 빠른 점검 체크리스트

- [ ] 새 클래스가 `api` / `application` / `domain` / `infra` 중 맞는 계층에 있음
- [ ] 참조 방향이 `api → application → domain`을 거스르지 않음
- [ ] `api`가 엔티티를 참조하지 않음
- [ ] Service가 요청·응답 DTO와 엔티티를 주고받지 않음
- [ ] 도메인 패키지에 Service가 하나임
- [ ] 파라미터 4개 이상인 Service 메서드가 Command를 받음
- [ ] 외부 연동이 Port(application)와 Adapter(infra)로 나뉘어 있음
- [ ] DB 접근에 Port를 쓰지 않음
- [ ] 엔티티 자신의 규칙이 Service가 아니라 엔티티에 있음
- [ ] `common`에 특정 도메인의 지식이 들어가지 않음
- [ ] `./gradlew build`가 통과함 (ArchUnit 포함)
