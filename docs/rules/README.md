# 규칙 인덱스

작업 종류에 따라 읽을 규칙 문서를 찾는 곳.

## 문서 목록

| 문서 | 내용 | 언제 참조하는가 |
|---|---|---|
| [documentation.md](documentation.md) | 문서·주석 작성 규칙 | 문서를 새로 쓰거나 고칠 때, 주석·Javadoc을 쓸 때, ADR을 쓸 때 |
| git.md (작성 예정) | 브랜치, 커밋 메시지, PR | 브랜치를 만들 때, 커밋할 때, PR을 올릴 때 |
| architecture.md (작성 예정) | 계층 구조, 패키지, 의존 방향 | 클래스·패키지를 새로 만들 때, 계층 사이 호출을 추가할 때 |
| code-conventions.md (작성 예정) | 네이밍, 코드 스타일 | 코드를 쓰거나 리뷰할 때 |
| configuration.md (작성 예정) | 설정 값, 프로필, 시크릿 | 설정 값·환경변수를 추가할 때, 프로필 파일을 고칠 때 |

작성 예정 문서가 다루는 작업은 해당 문서가 생기기 전까지 사용자에게 확인하고 진행한다.

## 작업 종류별로 읽을 문서

| 작업 | 읽을 문서 |
|---|---|
| 새 기능 구현 | architecture, code-conventions, git |
| 버그 수정 | code-conventions, git |
| 리팩터링 | architecture, code-conventions, git |
| 외부 API·인프라 연동 추가 | architecture, configuration, git |
| 설정 값·환경변수 추가 | configuration, git |
| 문서 작성·수정 | documentation, git |
| 설계 결정 기록 | documentation, [ADR 템플릿](../adr/0000-template.md) |
| 코드 리뷰 | 변경된 영역에 해당하는 문서 전부 |

## 규칙 문서의 공통 형식

모든 규칙 문서는 아래 순서를 따른다. 상세는 [documentation.md](documentation.md).

1. 언제 참조하는가
2. 빠른 참조 (표)
3. 규칙 본문 (MUST / MUST NOT / SHOULD)
4. 예시
5. 빠른 점검 체크리스트

## 규칙 문서를 추가할 때

- 이 파일의 두 표에 행 추가
- [AGENTS.md](../../AGENTS.md)는 수정하지 않음 (이 인덱스를 가리키고 있음)
