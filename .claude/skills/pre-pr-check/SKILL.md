---
name: pre-pr-check
description: cardy-server에서 PR을 올리거나 고치기 전에 현재 브랜치의 변경을 develop과 비교해 점검할 때 사용한다. 변경 범위, 시크릿 노출, 커밋 형식, 규칙 문서 동반 수정, 빌드, 이슈 완료 기준을 확인하고 결과를 보고한다. 사용자가 "PR 올려줘", "PR 전에 점검해줘", "올려도 되는지 봐줘"라고 하면 PR을 만들기 전에 먼저 사용한다.
---

# pre-pr-check

PR을 올리기 전에 현재 브랜치의 변경을 점검하고 결과를 보고한다. 이 스킬은 점검만 한다. 커밋, 푸시, PR 생성은 하지 않는다.

규칙의 내용은 이 스킬에 적지 않는다. 형식과 기준은 `docs/rules/` 문서가 기준이다. 이 스킬과 문서가 다르면 문서를 따른다.

기준 브랜치는 `origin/develop`이다. `hotfix` 브랜치만 `origin/main`과 비교한다.

## 순서

1. 읽기
   - `AGENTS.md`
   - `docs/rules/git.md`
   - 변경한 영역에 해당하는 규칙 문서 (`docs/rules/README.md`에서 찾음)
2. 변경 내용 확인

   ```bash
   git fetch origin
   git status --short
   git log --oneline origin/develop..HEAD
   git rev-list --left-right --count origin/develop...HEAD
   git diff --stat "$(git merge-base origin/develop HEAD)"
   git diff "$(git merge-base origin/develop HEAD)"
   ```

   - 커밋되지 않은 변경과 추적되지 않는 파일은 `git status --short`에서 따로 확인
   - `origin/develop`에만 있는 커밋이 있으면 보고
3. 리니어 이슈 조회
   - 브랜치 이름의 이슈 ID로 조회해 작업 내용과 완료 기준 확인
4. 아래 점검 항목을 하나씩 확인
5. 결과 보고

## 점검 항목

### 범위

- 변경 파일이 이슈의 작업 내용에 해당하는가
- 다른 이슈의 변경, 요청받지 않은 리팩터링, 의존성 추가, 파일 이동이 섞이지 않았는가
- 커밋되지 않은 변경 중 이 PR에 들어가야 하는 것이 빠지지 않았는가

### 시크릿

- diff에 민감한 값이 없는가. 범위는 `docs/rules/configuration.md`의 "민감한 값"을 따름
- 커밋 금지 파일이 커밋에 없는가. 목록은 `docs/rules/configuration.md`의 "커밋 대상"을 따름
- 개인 PC 경로가 들어가지 않았는가

민감한 값이 이미 커밋에 들어 있으면 점검을 멈추고 바로 사용자에게 알린다.

### 브랜치와 커밋

- 브랜치 이름과 분기 지점이 `docs/rules/git.md`를 따르는가
- 모든 커밋 메시지가 `docs/rules/git.md`의 형식과 규칙을 따르는가
- 커밋 단위가 `docs/rules/git.md`의 "커밋 단위"를 따르는가

### 규칙 문서

- 규칙을 바꾸는 변경이면 같은 브랜치에서 규칙 문서도 고쳤는가
- 규칙 문서를 추가했으면 `docs/rules/README.md`에 연결했는가
- 되돌리기 어려운 설계 결정이 있으면 ADR이 있는가
- 문서 안의 링크가 실제 파일과 제목을 가리키는가

### 코드

코드 변경이 있을 때만 확인한다.

- 변경한 코드가 `docs/rules/architecture.md`, `docs/rules/code-conventions.md`를 따르는가
- 변경한 동작에 테스트가 있는가
- 실패하는 테스트를 지우거나 끄지 않았는가

### 빌드

```bash
./gradlew build
```

- 실행 결과를 그대로 보고
- 실행하지 못했으면 이유와 함께 "실행하지 못함"으로 보고. 통과로 적지 않음

### 완료 기준

- 이슈의 완료 기준을 하나씩 대조
- 리뷰 완료처럼 PR을 올린 뒤에 충족되는 항목은 "PR 이후"로 표시

## 하지 않는 것

- 커밋, 푸시, PR 생성과 수정
- 리니어 이슈 상태 변경
- 점검 중 발견한 문제를 말없이 수정. 발견한 문제는 보고하고, 고칠지는 사용자가 정함
- `git stash`, `git rebase`, 변경 폐기

## 결과 보고

항목마다 통과, 실패, 실행하지 못함 중 하나로 적는다.

1. 실패한 항목. 파일과 줄, 어긴 규칙의 위치와 함께
2. 실행하지 못한 항목과 이유
3. 통과한 항목
4. PR에 적어야 할 주의 사항 (팀 합의 없이 정한 것, 미정으로 둔 것)

실패한 항목이 있으면 PR을 올리지 말라고 분명히 적는다. 실패가 없으면 올려도 된다고 적는다.

PR을 만들 때는 `docs/rules/git.md`의 PR 절과 `.github/pull_request_template.md`를 따른다.
