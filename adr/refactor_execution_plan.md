# Refactor Execution Plan

## GitHub Issues (change units)
1. #1 `[P0] Fix SuccessWrapper null-body regression`
2. #2 `[P0] Handle DomainException with original HTTP status`
3. #3 `[P0] Enable Bean Validation provider and block invalid signup persistence`
4. #4 `[P1] Fix SignUpRequest phone regex escaping`

## Branch Strategy
1. `refactor/success-wrapper-payload` -> Issue #1
2. `refactor/domain-exception-mapping` -> Issue #2
3. `refactor/validation-provider` -> Issue #3
4. `refactor/signup-regex-escape` -> Issue #4
5. Integration branch: `refactor/p0-contract-integrity`

## Agent Role Split
1. DeepSeek (documentation)
- ADR 서술 보강, 회고/보고 문서 정리
- 산출물: `adr/*.md`, `README.md`, handoff/package 문서
2. Claude Code CLI (refactoring)
- ADR 기반 코드 수정 및 테스트 코드 추가
- 제약: CLI 로그인 세션만 사용, API 사용 금지
- 토큰 소진 시 즉시 중단
3. Codex (verification)
- regression test 실행
- measure before/after 실행 및 결과 diff 검증
- 최종 품질 게이트 판정

## Execution Order
1. Issue #1 구현/검증/커밋
2. Issue #2 구현/검증/커밋
3. Issue #3 구현/검증/커밋
4. Issue #4 구현/검증/커밋
5. 통합 회귀 테스트 + measure-after
6. ADR before/after/diff 업데이트
7. 최종 README, report/handoff/package 정리

## Context Budget Rule
1. LLM 컨텍스트 사용량이 70%를 넘기면 즉시 compact + handoff 문서 생성
2. 새 세션에서 handoff를 기준으로 작업 재개

## Validation Gate
1. `./gradlew test`
2. `./perf/measure-before.sh` (before)
3. `./perf/measure-after.sh` 또는 동일 시나리오 after 실행
4. ADR별 before/after 수치와 개선폭(절대값, %) 기입
