# Git 컨벤션

## 언제 참조하는가

- 브랜치를 만들 때
- 커밋할 때
- PR을 올리거나 병합할 때

## 빠른 참조

| 항목 | 규칙 |
|---|---|
| 브랜치 이름 | `<type>/CDY-<번호>-<영문-kebab-case>` |
| 커밋 메시지 | `<type>(<scope>): <subject> (CDY-<번호>)` |
| PR 제목 | `[Type] 작업 내용` |
| PR 본문 | 템플릿 전 항목 작성, `Closes CDY-<번호>` |
| PR 대상 브랜치 | `develop` (`hotfix`만 `main`) |
| 병합 방식 | merge commit |
| 리뷰어 | CODEOWNERS로 자동 지정 |

## 브랜치

### 종류

| 브랜치 | 역할 | 분기 | 병합 대상 |
|---|---|---|---|
| `main` | 운영 배포 | - | - |
| `develop` | 개발 통합 | `main` | `main` |
| `feat/*` | 기능 개발 | `develop` | `develop` |
| `fix/*` | 버그 수정 | `develop` | `develop` |
| `refactor/*` | 동작 변경 없는 구조 개선 | `develop` | `develop` |
| `docs/*` | 문서 | `develop` | `develop` |
| `chore/*` | 설정, 빌드, 그 밖의 잡무 | `develop` | `develop` |
| `init/*` | 초기 세팅 (구조, 빌드) | `develop` | `develop` |
| `hotfix/*` | 운영 긴급 수정 | `main` | `main`, `develop` |

`release/*`는 배포 방식이 정해진 뒤에 추가한다.

### 규칙

- MUST: 이름은 `<type>/CDY-<번호>-<영문-kebab-case>` (리니어가 이슈 ID로 브랜치와 이슈를 연결함)
- MUST: 브랜치는 실제 작업이 이루어지는 하위 이슈나 독립 이슈 기준으로 생성
- MUST: 한 브랜치에는 이슈 하나의 변경만 포함
- MUST: `hotfix/*`는 `main`에 병합한 뒤 `develop`에도 병합
- MUST NOT: `main`, `develop`에 직접 푸시
- MUST NOT: `hotfix/*`가 아닌 작업 브랜치를 `main`에 병합
- MUST NOT: 대문자, 한글, 공백, `#` 사용
- SHOULD: 병합된 브랜치는 바로 삭제

### 예시

```text
좋은 예
feat/CDY-123-card-registration
fix/CDY-140-benefit-rounding
docs/CDY-129-git-convention
hotfix/CDY-151-payment-parse-error

나쁜 예
feat/card-registration        이슈 ID 없음
Feat/CDY-123-CardRegistration 대문자
feat/#123/card-registration   리니어 ID가 아님
feat/CDY-123-카드-등록         한글
```

## 커밋

### 형식

```text
<type>(<scope>): <subject> (CDY-<번호>)

<body>
```

| 요소 | 필수 | 내용 |
|---|---|---|
| type | 필수 | 아래 표의 값 |
| scope | 선택 | 변경한 최상위 도메인 패키지 이름. 크롤러는 `crawler` |
| subject | 필수 | 변경 내용 요약 |
| 이슈 ID | 필수 | 작업 중인 리니어 이슈 |
| body | 선택 | 무엇을 왜 바꿨는지 |

### type

| type | 용도 | 예시 |
|---|---|---|
| `feat` | 새 기능 | `feat(mycard): 카드 등록 API 추가 (CDY-123)` |
| `fix` | 버그 수정 | `fix(benefit): 할인 금액 반올림 오류 수정 (CDY-140)` |
| `docs` | 문서 | `docs: Git 컨벤션 문서 추가 (CDY-129)` |
| `refactor` | 동작 변경 없는 구조 개선 | `refactor(payment): 카드사별 파서 분리 (CDY-145)` |
| `perf` | 성능 개선 | `perf(recommendation): 매장 조회 쿼리 개선 (CDY-160)` |
| `test` | 테스트 추가·수정 | `test(benefit): 혜택 계산 단위 테스트 추가 (CDY-141)` |
| `build` | 빌드, 의존성 | `build: spring-boot-starter-validation 추가 (CDY-132)` |
| `ci` | CI 설정 | `ci: PR 빌드 워크플로 추가 (CDY-170)` |
| `chore` | 그 밖의 설정 (소스 변경 없음) | `chore: .gitignore 수정 (CDY-128)` |
| `revert` | 되돌리기 | `revert: 카드 등록 API 추가 되돌림 (CDY-123)` |
| `init` | 초기 세팅 | `init: 패키지 구조와 빌드 설정 추가 (CDY-101)` |

### 규칙

- MUST: subject는 한국어, 50자 이내, 명사형 종결 ("추가함" 대신 "추가")
- MUST: type은 소문자
- MUST: 각 커밋은 `./gradlew build` 통과 상태
- MUST NOT: subject 끝에 마침표
- MUST NOT: `Co-Authored-By` 트레일러
- MUST NOT: `(#123)` 형식의 이슈 표기 (GitHub이 PR 번호로 연결함)
- MUST NOT: 시크릿, 인프라 주소·식별자가 들어간 파일 커밋
- SHOULD: body에는 무엇을 왜 바꿨는지 작성. 어떻게 바꿨는지는 코드로 확인

### 커밋 단위

- MUST: type 하나로 설명되는 변경이 커밋 하나. 두 type이 필요하면 분리
- SHOULD: scope 하나가 커밋 하나. 여러 도메인에 걸치면 scope 생략
- SHOULD: 여러 도메인에 걸친 변경은 호출당하는 쪽을 먼저 커밋
- SHOULD: `common` 변경은 독립 커밋 (영향 범위가 넓음)

### 예시

```text
좋은 예
feat(mycard): 카드 등록 API 추가 (CDY-123)
fix(member): 토큰 만료 시 재발급 반복 문제 수정 (CDY-142)
docs: 규칙 인덱스에 Git 컨벤션 추가 (CDY-129)

나쁜 예
수정함                      type, 이슈 ID 없음
feat: 작업                  내용을 알 수 없음
FIX: 버그 수정.             대문자, 마침표
feat(mycard): 카드 등록 (#12)   GitHub 번호 표기
```

## PR

### 규칙

- MUST: 제목은 `[Type] 작업 내용`. Type은 커밋 type의 첫 글자를 대문자로 (`[Feat]`, `[Fix]`, `[Docs]`)
- MUST: [PR 템플릿](../../.github/pull_request_template.md)의 모든 항목 작성. 해당 없는 항목은 "없음"
- MUST: 본문에 `Closes CDY-<번호>` (병합되면 리니어 이슈가 닫힘)
- MUST: 병합은 merge commit
- MUST: 병합 전 `./gradlew build` 통과 확인
- MUST NOT: PR 병합 버튼의 "Squash and merge", "Rebase and merge" 사용
- MUST NOT: 본문에 도구 생성 문구
- MUST NOT: 리뷰 승인 없이 병합
- SHOULD: PR 하나는 이슈 하나
- SHOULD: 병합 후 브랜치 삭제

리뷰 승인에 필요한 인원은 팀 합의 전이라 정해지지 않았다.

### merge commit을 쓰는 이유

- 커밋 메시지 형식이 `develop`에 그대로 남음. squash는 PR 제목(`[Type] 작업 내용`)이 커밋 메시지가 되어 형식이 어긋남
- squash는 작성자가 여럿이면 `Co-authored-by`를 자동으로 붙임

### 예시

```text
제목
[Docs] Git 컨벤션 문서 작성

본문의 관련 이슈
Closes CDY-129
```

## 이슈

이슈는 리니어에서만 만든다. 제목, 본문, Project, Estimate 규칙은 팀의 리니어 이슈 컨벤션을 따른다.

## 빠른 점검 체크리스트

- [ ] 브랜치 이름에 `CDY-<번호>`가 있음
- [ ] 브랜치가 `develop`에서 분기됨 (`hotfix`는 `main`)
- [ ] 커밋 메시지가 `<type>(<scope>): <subject> (CDY-<번호>)` 형식임
- [ ] 커밋에 `Co-Authored-By`가 없음
- [ ] PR 제목이 `[Type] 작업 내용` 형식임
- [ ] PR 본문에 `Closes CDY-<번호>`가 있음
- [ ] `./gradlew build`가 통과함
