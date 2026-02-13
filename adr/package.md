# Reuse Package

## 목적
P0 서버 안정화 작업을 다른 브랜치/프로젝트에서 재사용할 수 있도록 최소 단위 패키지로 정리한다.

## 포함 자산
1. 계측 스크립트
- `perf/measure-before.sh`
- `perf/measure-after.sh`
2. 회귀 테스트
- `src/test/kotlin/org/itm/ontime/presentation/ApiContractRegressionTest.kt`
3. ADR 문서
- `adr/ADR-0011-success-wrapper-null-body.md`
- `adr/ADR-0012-domain-exception-500-fallback.md`
- `adr/ADR-0013-validation-provider-missing.md`
4. 실행 계획/보고
- `adr/implementation_phases.md`
- `adr/refactor_execution_plan.md`
- `adr/report.md`
- `adr/handoff.md`
5. 트러블슈팅
- `trouble-shooting/*.md`

## 적용 순서
1. 코드 패치 적용 (`SuccessWrapper`, `GlobalExceptionHandler`, `build.gradle.kts`, `SignUpRequest`)
2. 테스트 적용/실행
3. before/after 측정
4. ADR 수치 갱신

## 품질 게이트
1. `ApiContractRegressionTest` 통과
2. `meeting_list_missing_user`가 404로 고정
3. `signup_invalid_phone`가 400으로 고정
4. invalid phone persisted delta가 0
