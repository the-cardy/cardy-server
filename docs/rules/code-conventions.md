# 코드 컨벤션

## 언제 참조하는가

- 클래스, 메서드, 변수 이름을 지을 때
- DTO, 엔티티, 에러 코드를 작성할 때
- 예외를 던지거나 로그를 남길 때
- 코드를 리뷰할 때

계층 구조, 패키지 위치, 의존 방향은 [architecture.md](architecture.md)에서 다룬다.

## 빠른 참조

| 항목 | 규칙 |
|---|---|
| 패키지 | 소문자, 단어 구분 없이 연결 (`cardy.mycard`) |
| 클래스 | UpperCamelCase 명사 |
| 메서드, 변수 | lowerCamelCase. 메서드는 동사로 시작 |
| 상수 | UPPER_SNAKE_CASE |
| 요청·응답 DTO | `<동작><대상>Request`, `<대상>Response`, record |
| 에러 코드 | `<도메인>ErrorCode`, 코드 문자열 `<DOMAIN>-NNN` |
| 성공 코드 | `<도메인>SuccessCode`. 도메인 의미가 없으면 `CommonSuccessCode` |
| 응답 형식 | 성공은 `SuccessResponse`, 실패는 전역 핸들러가 `ErrorResponse`로 응답 |
| API 문서화 | 문서화 인터페이스 `<대상>ApiDocs`에 작성. Controller가 구현 |
| 들여쓰기, 줄 길이 | 스페이스 4칸, 120자 |
| import | 와일드카드 금지 |
| 의존성 주입 | 생성자 주입, `private final` |
| 도메인 모델 | Rich Domain Model. setter 금지 |
| 예외 | `BusinessException` + 에러 코드 |
| Lombok | 사용. `@Data`, `@Setter` 금지 |

## 네이밍

| 대상 | 규칙 | 예시 |
|---|---|---|
| 패키지 | 모두 소문자, 단어 구분 없이 연결 | `cardy.mycard` |
| 클래스, 인터페이스 | UpperCamelCase, 명사 | `MyCardService`, `Payable` |
| 메서드 | lowerCamelCase, 동사로 시작 | `findById()`, `registerCard()` |
| 변수, 필드 | lowerCamelCase | `cardCount`, `userName` |
| 상수 (`static final`) | UPPER_SNAKE_CASE | `MAX_RETRY_COUNT` |
| 제네릭 타입 | 대문자 한 글자 | `T`, `E`, `K`, `V` |

- MUST: 약어도 일반 단어처럼 표기 (`HttpUrl`. `HTTPURL` 금지)
- MUST: boolean 메서드와 필드는 `is`, `has`, `can`으로 시작 (`isActive`, `hasPermission`)

### 역할별 이름

| 대상 | 규칙 | 예시 |
|---|---|---|
| 요청 DTO | `<동작><대상>Request` | `RegisterCardRequest` |
| 응답 DTO | `<대상>Response` | `MyCardResponse` |
| 도메인별 에러 코드 | `<도메인>ErrorCode` | `MyCardErrorCode` |
| 도메인별 성공 코드 | `<도메인>SuccessCode` | `MyCardSuccessCode` |
| 문서화 인터페이스 | `<대상>ApiDocs` | `MyCardApiDocs` |

- MUST NOT: 응답 DTO에 `~View`, `~Dto` 접미사
- Service, Command, Result, Port, Adapter의 이름은 [architecture.md](architecture.md)를 따름

## 포맷

- MUST: 들여쓰기는 스페이스 4칸. 탭 금지
- MUST: 한 줄은 120자 이내
- MUST: 여는 중괄호는 같은 줄에 작성 (K&R 스타일)
- MUST: 문장이 하나여도 중괄호 작성
- MUST: 메서드 사이, 클래스 사이에 빈 줄 1개

### import

- MUST NOT: 와일드카드 import (`import java.util.*`). 개수와 무관하게 하나씩 선언
- 예외: 테스트 코드의 static import (`Assertions.*`, `Mockito.*`)

금지하는 이유:

- PR 화면에서 클래스의 출처를 알 수 없음
- 이름 충돌 (`java.util.List`와 `java.awt.List`), 라이브러리를 올릴 때 무관한 파일의 컴파일 오류
- "N개 이상이면 와일드카드" 방식은 import 한 줄을 추가·삭제할 때 여러 줄이 바뀜

### 강제 수단

포맷과 import 규칙은 저장소 루트의 `.editorconfig`로 맞춘다. 파일은 아직 없고 별도 작업으로 추가한다. 포맷 자동 검사 도구의 도입 여부는 미정이다.

IntelliJ의 기본값은 같은 패키지의 import가 5개 이상(static은 3개 이상)이면 `*`로 바꾼다. `.editorconfig`가 추가되기 전까지 IDE 설정에서 이 기능을 끈다.

## 클래스 구성 순서

1. static 상수
2. static 필드
3. 인스턴스 필드
4. 생성자
5. public 메서드
6. protected, package-private 메서드
7. private 메서드

- SHOULD: 서로 호출하는 메서드는 호출 순서대로 가까이 배치

## 의존성 주입

- MUST: 생성자 주입
- MUST: 주입받는 필드는 `private final`
- MUST NOT: 필드 주입 (`@Autowired` 필드)
- SHOULD: 생성자가 하나면 `@Autowired` 생략
- 생성자는 직접 작성하거나 `@RequiredArgsConstructor` 사용

## API

- MUST: 모든 endpoint는 `/api/v1`로 시작
- MUST: URL은 소문자, 복수형 명사, 케밥 케이스 (`/api/v1/cards`, `/api/v1/card-items`)
- MUST: 행위는 HTTP 메서드로 표현 (`GET /api/v1/cards`, `POST /api/v1/cards`)
- MUST: 시각은 ISO-8601 문자열로 응답. 표시 형식은 클라이언트가 정함
- MUST NOT: URL에 동사
- MUST NOT: 엔티티를 응답으로 반환

### 응답 형식

- MUST: Controller는 `SuccessResponse.of(성공 코드, 응답 DTO)`를 반환
- MUST: 응답 본문이 없으면 `SuccessResponse.of(성공 코드)` 반환
- MUST: HTTP 상태가 200이 아니면 Controller 메서드에 `@ResponseStatus` 선언 (성공 코드의 상태는 응답에 자동으로 적용되지 않음)
- MUST NOT: Controller에서 `ErrorResponse` 생성

| 응답 | 필드 |
|---|---|
| 성공 | `success`, `code`, `message`, `data` |
| 실패 | `success`, `code`, `message`, `data`, `timestamp`, `path`, `errors` |

- `data`는 값이 없어도 항상 포함 (`null`)
- `errors`는 요청 검증 실패일 때만 포함. 항목은 `field`, `rejectedValue`, `reason`
- `field`는 요청 본문이면 필드 이름, 경로 변수·쿼리 파라미터면 메서드 파라미터 이름
- MUST: 경로 변수·쿼리 파라미터의 메서드 파라미터 이름은 요청에 쓰는 이름과 동일하게 작성
- 토큰, 비밀번호처럼 민감한 필드는 `rejectedValue`를 응답하지 않음

### 문서화

API 문서는 springdoc으로 생성한다. 문서 주소는 `/swagger-ui/index.html`, `/v3/api-docs`.

- MUST: 문서화 어노테이션은 문서화 인터페이스 `<대상>ApiDocs`에 작성하고 Controller가 구현
- MUST: 문서화 인터페이스는 Controller와 같은 `api` 패키지에 작성
- MUST: 메서드 파라미터의 검증 어노테이션(`@Valid`, `@Positive`, `@Min` 등)은 문서화 인터페이스에 작성
- MUST: 성공 응답은 `@ApiSuccess`, 실패 응답은 `@ApiException`으로 선언. API가 응답할 수 있는 에러 코드를 모두 나열
- MUST: API마다 `@Operation(summary = ...)` 작성, 인터페이스에 `@Tag(name = ...)` 작성
- MUST NOT: Controller에 문서화 어노테이션, 메서드 파라미터 검증 어노테이션 작성
- MUST NOT: `@ApiResponse`로 응답 예시를 직접 작성

| 두는 곳 | 어노테이션 |
|---|---|
| 문서화 인터페이스 | `@Tag`, `@Operation`, `@ApiSuccess`, `@ApiException`, 메서드 파라미터 검증 |
| Controller | 경로(`@GetMapping` 등), 바인딩(`@PathVariable`, `@RequestBody`, `@RequestParam`), `@ResponseStatus` |

- 검증 어노테이션을 Controller에만 작성하면 해당 API의 모든 요청이 500으로 응답 (구현 메서드는 인터페이스에 없는 파라미터 제약을 추가할 수 없음)
- `@ApiSuccess`, `@ApiException`의 `codes`에 없는 상수 이름을 쓰면 문서 생성 실패
- 요청 DTO 필드의 검증 어노테이션은 요청 DTO에 그대로 작성

운영(`prod`)에서는 문서를 노출하지 않는다. 차단 설정은 프로필 파일을 만드는 작업에서 추가한다.

### action 서브리소스

URL에 동사를 쓰지 않는 규칙의 예외다.

- 대상: CRUD로 표현되지 않는 상태 전이 (취소, 승인 등)
- 형태: 리소스 경로 뒤에 `/동사`, HTTP 메서드는 `POST`
- 필드 하나를 고치는 것처럼 CRUD로 표현되면 `PATCH` 사용

```text
POST /api/v1/cards/{cardId}/cancel
```

## DTO

- MUST: 요청 DTO와 응답 DTO는 record로 작성
- MUST: 입력 검증은 요청 DTO에 Bean Validation으로 선언하고 Controller에서 `@Valid`로 실행
- MUST: 응답은 `<대상>Response`로 변환해서 반환

요청 DTO, 응답 DTO, Command, Result의 위치와 변환 책임은 [architecture.md](architecture.md#service의-입력)를 따른다.

## 도메인 모델

Rich Domain Model을 적용한다. 엔티티와 값 객체가 데이터와 그 데이터를 다루는 규칙을 함께 가진다.

- MUST: 상태를 바꾸는 규칙은 그 상태를 가진 엔티티·값 객체의 메서드로 작성
- MUST: 메서드 이름에 의도 표현 (`card.deactivate(now)`)
- MUST: 객체는 생성 시점부터 유효한 상태. 검증은 생성자나 정적 팩토리에서 수행
- MUST: 엔티티에 필요한 외부 값은 메서드 인자로 전달
- MUST NOT: 엔티티에 setter (`card.setStatus(CardStatus.INACTIVE)`)
- MUST NOT: Service에서 엔티티의 필드를 꺼내 판단한 뒤 다시 넣는 코드
- MUST NOT: 엔티티에서 Repository나 다른 빈 참조

적용 범위:

- 엔티티는 규칙을 어기면 `BusinessException`을 던질 수 있음
- 여러 엔티티에 걸치거나 Repository, 외부 연동이 필요한 규칙은 Service가 담당
- 규칙이 없는 단순 조회·CRUD 도메인은 적용 대상이 아님

## 예외

- MUST: 비즈니스 규칙 위반은 `BusinessException`에 에러 코드를 담아 던짐
- MUST: 에러 코드는 도메인별 enum으로 작성하고 공통 `ErrorCode` 인터페이스를 구현
- MUST: 예외를 응답으로 바꾸는 일은 전역 핸들러(`@RestControllerAdvice`)가 담당
- MUST NOT: Controller, Service에서 에러 응답을 직접 생성
- MUST NOT: 예외를 잡고 무시한 채 정상 응답 반환

### 에러 코드

- MUST: 코드 문자열은 `<DOMAIN>-NNN` (`MYCARD-001`). 번호는 HTTP 상태와 무관한 순번
- MUST: 필드는 HTTP 상태(`int`), 코드, 메시지, 로그 레벨
- MUST: HTTP 상태 값은 `common`의 `HttpStatusCode` 상수 사용
- MUST: 로그 레벨 타입은 `org.slf4j.event.Level`
- MUST NOT: 배포한 코드 문자열 변경 (클라이언트가 코드로 분기함)
- MUST NOT: 에러 코드에서 Spring의 `HttpStatus` 타입 사용
- 공통 코드만 번호를 상태에 맞춤 (`COMMON-400`, `COMMON-404`, `COMMON-500`)

에러 코드의 패키지 위치는 [architecture.md](architecture.md#domain)를 따른다.

### 성공 코드

- MUST: 성공 코드는 enum으로 작성하고 공통 `SuccessCode` 인터페이스를 구현
- MUST: 필드는 HTTP 상태(`int`), 코드, 메시지
- MUST: 코드 문자열은 에러 코드와 같은 `<DOMAIN>-NNN` 형식. 한 도메인 안에서 에러 코드와 번호가 겹치지 않게 부여
- SHOULD: 도메인 고유의 의미가 없는 성공은 `CommonSuccessCode.OK`, `CommonSuccessCode.CREATED` 사용

성공 코드의 패키지 위치는 미정이다. 첫 도메인 성공 코드를 만들 때 정한다.

### 로그 레벨

에러 코드마다 로그 레벨을 지정한다.

| 레벨 | 대상 | 예시 |
|---|---|---|
| INFO | 사용자 입력·요청 문제 | 리소스 없음, 중복 등록 |
| WARN | 악용 의심, 주시 필요 | 로그인 반복 실패 |
| ERROR | 서버·외부 연동 장애 | 외부 API 응답 없음 |

### 동적 값

- MUST: 요청마다 달라지는 값은 `BusinessException`의 `data`에 record로 전달
- MUST: 에러 코드별 `data` 형태는 API 문서에 명시
- MUST NOT: `data`에 민감 정보 (다른 사용자의 ID, 토큰, 내부 식별자)
- 클라이언트는 코드로 분기하고 `data`는 선택 값으로 취급

### 전용 예외 클래스

아래 경우에만 전용 예외 클래스를 추가한다. 해당하지 않으면 에러 코드만 추가한다.

- 잡는 쪽에서 타입으로 분기 (재시도, 폴백)
- 트랜잭션 롤백 제외 (`noRollbackFor`)
- 서버 코드가 예외에서 값을 꺼내 사용
- 외부 연동 실패 (스토리지, 푸시, 외부 API)

비즈니스 성격의 전용 예외는 `BusinessException`을 상속한다.

## 로깅

에러 코드의 로그 레벨 기준은 위 [로그 레벨](#로그-레벨)을 따른다. 메시지 형식은 미정이다. 정해지기 전까지 로그를 추가해야 하면 사용자에게 확인하고 진행한다.

- MUST: 로거는 `@Slf4j`로 선언
- MUST NOT: 로그에 민감 정보 (토큰, 비밀번호, 카드 번호)

## Lombok

반복되는 코드를 줄이는 용도로 사용한다. 객체의 상태를 밖에서 바꿀 수 있게 만드는 어노테이션은 쓰지 않는다.

| 어노테이션 | 사용처 |
|---|---|
| `@Getter` | 엔티티, 값 객체, 에러 코드 enum |
| `@NoArgsConstructor(access = AccessLevel.PROTECTED)` | JPA 엔티티, `@Embeddable` 값 객체 |
| `@RequiredArgsConstructor` | 생성자 주입을 받는 클래스, 필드를 가진 enum |
| `@Slf4j` | 로그를 남기는 클래스 |

- MUST NOT: `@Data`
- MUST NOT: `@Setter` (도메인 모델은 setter 금지. 상태 변경은 의도가 드러나는 메서드로)
- MUST NOT: 엔티티에 `@ToString`, `@EqualsAndHashCode` (연관관계를 따라가 지연 로딩과 순환 참조를 일으킴)
- MUST NOT: 엔티티의 `@NoArgsConstructor`를 `public`으로 열어 둠
- SHOULD NOT: 표에 없는 어노테이션. 필요하면 사용자에게 확인하고 표에 추가
- DTO, Command, Result는 record로 작성하므로 Lombok을 쓰지 않음

```java
@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Card {
    ...
}

@Slf4j
@Service
@RequiredArgsConstructor
public class CardService {

    private final CardRepository cardRepository;
}
```

## 주석

- MUST: 공개 API와 복잡한 로직에 Javadoc 작성
- MUST: "무엇을"보다 "왜"를 설명
- MUST NOT: 주석 처리한 코드 커밋

## 조건문

기준은 Martin Fowler의 Refactoring에 나오는 Extract Variable과 Extract Method다.

| 상황 | 적용 |
|---|---|
| 조건이 3개 이상이거나 의도가 읽히지 않고, 그 메서드 안에서만 사용 | Extract Variable |
| 같은 조건이 클래스 여러 곳에서 반복 | Extract Method |

- `x != null && x.isActive()`처럼 그대로 읽히는 조건은 추출하지 않음

## 기타

- MUST: 컬렉션은 `null` 대신 빈 컬렉션 반환. 값이 없을 수 있으면 `Optional` 반환
- MUST: 매직 넘버는 상수로 추출
- SHOULD: 메서드는 하나의 책임만 짧게 작성
- SHOULD: 가변 상태 공유를 줄이고 불변 객체 사용

## 예시

클래스 이름은 설명용이다.

### 포맷과 의존성 주입

```java
@Service
public class MyCardService {

    private final MyCardRepository myCardRepository;

    public MyCardService(MyCardRepository myCardRepository) {
        this.myCardRepository = myCardRepository;
    }
}
```

### 요청 DTO

```java
public record RegisterCardRequest(
        @NotBlank @Size(max = 50) String nickname,
        @NotNull Long cardProductId) {}
```

### 도메인 모델

```java
// 금지: Service가 필드를 꺼내 판단하고 다시 넣음
if (card.getStatus() == CardStatus.ACTIVE) {
    card.setStatus(CardStatus.INACTIVE);
}

// 권장: 규칙은 엔티티가 가짐
card.deactivate(now);
```

```java
@Entity
public class MyCard {

    public void deactivate(LocalDateTime now) {
        if (status != CardStatus.ACTIVE) {
            throw new BusinessException(MyCardErrorCode.ALREADY_INACTIVE);
        }
        this.status = CardStatus.INACTIVE;
        this.deactivatedAt = now;
    }
}
```

### 에러 코드

```java
@Getter
@RequiredArgsConstructor
public enum MyCardErrorCode implements ErrorCode {

    NOT_FOUND(HttpStatusCode.NOT_FOUND, "MYCARD-001", "카드를 찾을 수 없습니다", Level.INFO),
    ALREADY_INACTIVE(HttpStatusCode.CONFLICT, "MYCARD-002", "이미 비활성화된 카드입니다", Level.INFO);

    private final int status;
    private final String code;
    private final String message;
    private final Level logLevel;
}
```

```java
// cardy.common.code
public final class HttpStatusCode {
    public static final int OK = 200;
    public static final int NOT_FOUND = 404;
    public static final int CONFLICT = 409;
}
```

### 성공 응답

```java
@PostMapping
@ResponseStatus(HttpStatus.CREATED)
public SuccessResponse<MyCardResponse> register(Long memberId, @Valid @RequestBody RegisterCardRequest request) {
    MyCardResult result = myCardService.register(request.toCommand(memberId));
    return SuccessResponse.of(CommonSuccessCode.CREATED, MyCardResponse.from(result));
}
```

### 문서화 인터페이스

```java
@Tag(name = "내 카드")
public interface MyCardApiDocs {

    @Operation(summary = "내 카드 조회")
    @ApiSuccess(value = CommonSuccessCode.class, codes = "OK")
    @ApiException(value = MyCardErrorCode.class, codes = "NOT_FOUND")
    @ApiException(value = CommonErrorCode.class, codes = "INVALID_INPUT")
    SuccessResponse<MyCardResponse> getCard(@Positive Long cardId);
}
```

```java
@RestController
@RequestMapping("/api/v1/cards")
@RequiredArgsConstructor
public class MyCardController implements MyCardApiDocs {

    private final MyCardService myCardService;

    @Override
    @GetMapping("/{cardId}")
    public SuccessResponse<MyCardResponse> getCard(@PathVariable Long cardId) {
        MyCardResult result = myCardService.getCard(cardId);
        return SuccessResponse.of(CommonSuccessCode.OK, MyCardResponse.from(result));
    }
}
```

### 동적 값을 담은 예외

```java
throw new BusinessException(
        PointErrorCode.INSUFFICIENT_BALANCE,
        new InsufficientBalance(balance, required));
```

### 조건문

```java
// Extract Variable
boolean isDiscountTarget = order.totalPrice() > 50_000
        && member.grade() == Grade.VIP
        && !order.isCanceled();

if (isDiscountTarget) {
    applyDiscount();
}

// Extract Method
private boolean isDiscountTarget(Order order, Member member) {
    return order.totalPrice() > 50_000
            && member.grade() == Grade.VIP
            && !order.isCanceled();
}
```

## 참고

- [Google Java Style Guide](https://google.github.io/styleguide/javaguide.html)

## 빠른 점검 체크리스트

- [ ] 이름이 네이밍 표의 규칙을 따름
- [ ] 와일드카드 import가 없음
- [ ] 의존성을 생성자로 주입받고 필드가 `private final`임
- [ ] 요청·응답 DTO가 record임
- [ ] 엔티티에 setter가 없고 상태 변경이 엔티티 메서드에 있음
- [ ] 비즈니스 규칙 위반을 `BusinessException`과 에러 코드로 던짐
- [ ] 에러 코드가 `HttpStatus` 타입을 쓰지 않음
- [ ] Controller가 `SuccessResponse`를 반환함
- [ ] 문서화 어노테이션과 메서드 파라미터 검증 어노테이션이 문서화 인터페이스에 있음
- [ ] 주석 처리한 코드가 없음
- [ ] `@Data`, `@Setter`를 쓰지 않음
- [ ] `./gradlew build`가 통과함
