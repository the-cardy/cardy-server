# 설정·시크릿

## 언제 참조하는가

- 설정 값이나 환경변수를 추가할 때
- 프로필 파일을 만들거나 고칠 때
- 외부 연동의 키, 주소를 다룰 때
- 커밋해도 되는 파일인지 판단할 때

## 빠른 참조

| 항목 | 규칙 |
|---|---|
| 설정 파일 | `application.yaml`(공통) + `application-<profile>.yaml` |
| 프로필 | `local`, `dev`, `test`, `prod`. 프로필 파일은 모두 커밋 |
| 프로젝트 고유 설정 | `cardy.*` 아래에 작성 |
| 바인딩 | `@ConfigurationProperties` record + `@Validated` |
| 민감한 값, 인프라 주소·식별자 | 커밋 금지. 설정 파일에는 `${ENV_NAME}`만 작성 |
| 환경변수 이름 | UPPER_SNAKE_CASE, `<대상>_<속성>` (`DB_PASSWORD`) |
| 기본값 | 민감한 값과 인프라 주소·식별자는 금지. 그 밖의 값은 `local`에서만 허용 |
| 로컬 실행 | `.env`(커밋 금지), `.env.example`(커밋) |
| 운영 시크릿 | GCP Secret Manager에서 주입 |

## 설정 파일

- MUST: 공통 설정은 `application.yaml`, 환경별 설정은 `application-<profile>.yaml`에 작성
- MUST: 확장자는 `.yaml`
- MUST: 프로필은 `local`, `dev`, `test`, `prod` 네 가지
- MUST: 프로필 파일은 모두 커밋
- MUST NOT: 네 프로필 외의 프로필 파일 추가
- MUST NOT: 커밋하지 않는 설정 파일을 서버에 따로 두는 방식

| 프로필 | 용도 |
|---|---|
| `local` | 개인 PC 실행 |
| `dev` | 개발 서버 |
| `test` | 자동화 테스트 |
| `prod` | 운영 서버 |

프로필은 환경변수 `SPRING_PROFILES_ACTIVE`로 지정한다.

- MUST: `test` 프로필은 실제 시크릿 없이 실행 가능. `./gradlew build`가 환경변수 없이 통과해야 함

## 네임스페이스

- MUST: 프로젝트 고유 설정은 `cardy.*` 아래에 작성 (`cardy.kakao.*`, `cardy.jwt.*`)
- MUST: 프레임워크·라이브러리 설정은 표준 키 사용 (`spring.*`, `management.*`)
- MUST: 키는 소문자 케밥 케이스 (`cardy.kakao.rest-api-key`)

## 바인딩

- MUST: 설정은 `@ConfigurationProperties`로 묶어서 받음
- MUST: `@ConfigurationProperties` 클래스는 record로 작성하고 `@Validated`로 검증
- MUST: 필수 값에는 `@NotBlank`, `@NotNull` 선언. 값이 빠지면 서버가 뜨지 않아야 함
- SHOULD NOT: `@Value`. 값 하나만 받는 단순한 경우에만 사용
- MUST NOT: 코드에서 `System.getenv()`로 환경변수를 직접 읽음

`@ConfigurationProperties` 클래스는 그 설정을 쓰는 코드와 같은 패키지에 둔다. 여러 도메인이 쓰면 `common`에 둔다.

## 민감한 값

아래 값은 커밋하지 않고 환경변수로 주입받는다.

| 종류 | 예시 |
|---|---|
| 인증 정보 | DB 비밀번호, 외부 API 키, OAuth client secret |
| 서명·암호화 키 | JWT 서명 키, 암호화 키, 푸시 인증 키 |
| 인프라 주소·식별자 | DB 접속 주소, 서버 주소, 버킷 이름, GCP 프로젝트 ID |

- MUST: 위 값은 설정 파일에 `${ENV_NAME}` placeholder로만 작성
- MUST NOT: 위 값을 설정 파일, 코드, 테스트, 문서, 커밋 메시지에 작성
- MUST NOT: 위 값을 로그에 출력
- MUST NOT: 위 값에 기본값 지정 (`${DB_PASSWORD:1234}`)

민감한지 판단하기 어려운 값은 민감한 값으로 다룬다.

## 환경변수

- MUST: 이름은 UPPER_SNAKE_CASE, `<대상>_<속성>` 형식 (`DB_PASSWORD`, `KAKAO_REST_API_KEY`)
- MUST: 설정 파일의 placeholder에 환경변수 이름을 직접 작성 (`${DB_PASSWORD}`)
- MUST: 환경변수를 추가하면 같은 PR에서 `.env.example`에 이름 추가
- MUST NOT: 프로필마다 다른 환경변수 이름 (`DEV_DB_PASSWORD`, `PROD_DB_PASSWORD`). 이름은 같게 두고 환경마다 값만 다르게 주입

### 기본값

| 값의 종류 | 기본값 |
|---|---|
| 민감한 값, 인프라 주소·식별자 | 모든 프로필에서 금지 |
| 그 밖의 값 | `application-local.yaml`에서만 허용 (`${SERVER_PORT:8080}`) |

- SHOULD: 민감하지 않고 환경마다 같은 값은 환경변수로 받지 않고 설정 파일에 직접 작성

기본값을 금지하는 이유: 기본값이 있으면 운영에서 환경변수가 빠져도 서버가 뜨고, 잘못된 값으로 동작하는 것을 늦게 알게 된다.

## 로컬 실행

- MUST: 로컬에서 쓰는 환경변수 값은 저장소 루트의 `.env`에 작성
- MUST: `.env.example`에는 환경변수 이름만 작성하고 값은 비워 둠
- MUST NOT: `.env` 커밋
- MUST NOT: `.env.example`에 실제 값 작성

`.env`를 Spring이 읽게 하는 방식은 미정이다. 프로필 파일을 만드는 작업에서 정한다.

## 시크릿 주입

| 환경 | 주입 방식 |
|---|---|
| 로컬 | `.env` |
| 테스트 | 필요 없음 (`test` 프로필은 시크릿 없이 실행) |
| CI | 미정 |
| 개발·운영 서버 | GCP Secret Manager |

미정인 항목:

- 배포 대상 (서버 종류)
- `dev`·`prod`의 GCP 프로젝트 분리 여부와 Secret Manager의 시크릿 이름
- GCP Secret Manager의 값을 서버 프로세스에 전달하는 방식
- CI에서 시크릿이 필요한 경우의 주입 방식
- 팀원 사이에 시크릿을 전달하는 방법

미정인 항목에 해당하는 작업은 사용자에게 확인하고 진행한다.

## 커밋 대상

| 구분 | 파일 |
|---|---|
| 커밋 가능 | `application.yaml`, `application-{local,dev,test,prod}.yaml`, `.env.example` |
| 커밋 금지 | `.env`, `.env.*`, `application-secret.*`, `application-*-secret.*` |

커밋 금지 파일은 `.gitignore`에 등록되어 있다.

- MUST: 민감한 값을 커밋했으면 즉시 사용자에게 알림. 커밋을 지우는 것으로 끝내지 않고 값을 교체해야 함

## 예시

클래스와 키 이름은 설명용이다.

### 설정 파일

```yaml
# application.yaml
spring:
  datasource:
    url: ${DB_URL}
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}

cardy:
  kakao:
    base-url: https://dapi.kakao.com
    rest-api-key: ${KAKAO_REST_API_KEY}
    timeout: 3s
```

- `base-url`, `timeout`은 민감하지 않으므로 값을 직접 작성
- `rest-api-key`와 DB 접속 정보는 placeholder로 작성

### 바인딩

```java
@Validated
@ConfigurationProperties(prefix = "cardy.kakao")
public record KakaoProperties(
        @NotBlank String baseUrl,
        @NotBlank String restApiKey,
        @NotNull Duration timeout) {}
```

### .env.example

```text
DB_URL=
DB_USERNAME=
DB_PASSWORD=
KAKAO_REST_API_KEY=
```

### 금지 예

```yaml
# 민감한 값을 직접 작성
password: cardy1234

# 민감한 값에 기본값 지정
password: ${DB_PASSWORD:cardy1234}

# 프로필마다 다른 환경변수 이름
password: ${PROD_DB_PASSWORD}
```

## 빠른 점검 체크리스트

- [ ] 프로젝트 고유 설정이 `cardy.*` 아래에 있음
- [ ] 설정을 `@ConfigurationProperties` record로 받고 `@Validated`가 붙어 있음
- [ ] 민감한 값과 인프라 주소·식별자가 placeholder로만 적혀 있음
- [ ] placeholder에 기본값이 없음
- [ ] 추가한 환경변수 이름이 `.env.example`에 있음
- [ ] `.env`와 시크릿 파일이 커밋에 포함되지 않음
- [ ] 환경변수 없이 `./gradlew build`가 통과함
