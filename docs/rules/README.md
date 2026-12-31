# 규칙 인덱스

작업 종류에 따라 읽을 규칙 문서를 찾는 곳.

## 문서 목록

| 문서 | 내용 | 언제 참조하는가 |
|---|---|---|
| [git.md](git.md) | 브랜치, 커밋 메시지, PR | 브랜치를 만들 때, 커밋할 때, PR을 올릴 때 |
| [architecture.md](architecture.md) | 계층 구조, 패키지, 의존 방향, Port·Adapter | 클래스·패키지를 새로 만들 때, 계층 사이 호출을 추가할 때 |
| [code-conventions.md](code-conventions.md) | 네이밍, 포맷, DTO, 도메인 모델, 예외, 주석 | 코드를 쓰거나 리뷰할 때 |
| [configuration.md](configuration.md) | 설정 값, 프로필, 환경변수, 시크릿 | 설정 값·환경변수를 추가할 때, 프로필 파일을 고칠 때 |

## 빠른 참조

- "브랜치 이름 어떻게 짓지" → [git.md](git.md#브랜치)
- "커밋 메시지 어떻게 쓰지" → [git.md](git.md#커밋)
- "PR 제목·본문 어떻게 쓰지", "병합은 어떻게 하지" → [git.md](git.md#pr)
- "이 클래스 어느 패키지에 두지" → [architecture.md](architecture.md#계층별-책임)
- "이 계층에서 저 계층을 참조해도 되나" → [architecture.md](architecture.md#의존-방향)
- "Service가 무엇을 받고 무엇을 반환하지" → [architecture.md](architecture.md#service의-입력)
- "외부 API 연동은 어디에 두지" → [architecture.md](architecture.md#port와-adapter)
- "이름 어떻게 짓지" → [code-conventions.md](code-conventions.md#네이밍)
- "엔티티에 로직을 어떻게 넣지" → [code-conventions.md](code-conventions.md#도메인-모델)
- "예외는 어떻게 던지지", "에러 코드 어떻게 만들지" → [code-conventions.md](code-conventions.md#예외)
- "Swagger 문서는 어디에 쓰지", "검증 어노테이션은 어디에 붙이지" → [code-conventions.md](code-conventions.md#문서화)
- "이 값 커밋해도 되나" → [configuration.md](configuration.md#민감한-값)
- "환경변수 이름 어떻게 짓지" → [configuration.md](configuration.md#환경변수)
- "설정 값은 어떻게 받지" → [configuration.md](configuration.md#바인딩)

## 작업 종류별로 읽을 문서

| 작업 | 읽을 문서 |
|---|---|
| 새 기능 구현 | architecture, code-conventions, git |
| 버그 수정 | code-conventions, git |
| 리팩터링 | architecture, code-conventions, git |
| 외부 API·인프라 연동 추가 | architecture, configuration, git |
| 설정 값·환경변수 추가 | configuration, git |
| 문서 작성·수정 | [문서 구조](../README.md), 이 문서의 공통 형식, git |
| 설계 결정 기록 | [ADR 템플릿](../adr/0000-template.md) |
| 코드 리뷰 | 변경된 영역에 해당하는 문서 전부 |

## 규칙 문서의 공통 형식

모든 규칙 문서는 아래 순서를 따른다.

1. 언제 참조하는가
2. 빠른 참조 (표)
3. 규칙 본문 (MUST / MUST NOT / SHOULD)
4. 예시
5. 빠른 점검 체크리스트

규칙에는 강도를 표기한다.

| 표기 | 뜻 |
|---|---|
| MUST | 예외 없이 지킴 |
| MUST NOT | 예외 없이 금지 |
| SHOULD | 기본으로 지킴. 따르지 않으면 PR에 이유 작성 |

## 규칙 문서를 추가할 때

- 이 파일의 두 표에 행 추가
- [AGENTS.md](../../AGENTS.md)는 수정하지 않음 (이 인덱스를 가리키고 있음)
