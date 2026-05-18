# Refactor Report (P0)

## 대상 이슈
1. #1 SuccessWrapper null-body regression
2. #2 DomainException 500 fallback
3. #3 Validation provider missing
4. #4 SignUp phone regex escaping

## 실행 결과 요약
- 코드 수정 완료: `SuccessWrapper`, `GlobalExceptionHandler`, `build.gradle.kts`, `SignUpRequest`
- 회귀 테스트 추가/통과: `ApiContractRegressionTest`
- 측정 완료:
- before: `/Users/saeyeonn/Desktop/Project/ontime/perf/results/measure-before-20260213-151613.md`
- after: `/Users/saeyeonn/Desktop/Project/ontime/perf/results/measure-after-20260213-152938.md`

## 핵심 지표 변화
1. 응답 본문 복구
- `login_seed_user size_download`: `0 -> 962`
- `signup_valid size_download`: `0 -> 960`
2. 도메인 예외 상태코드 정상화
- `meeting_list_missing_user`: `500 -> 404`
- 분포(20회): `500=20 -> 404=20`
3. 입력 검증/무결성 개선
- validation 의존성 참조 수: `0 -> 1`
- invalid phone persisted delta: `+1 -> 0`
- invalid signup 분포(20회): `500=20 -> 400=20`

## 검증 명령
1. `./gradlew test --tests 'org.itm.ontime.presentation.ApiContractRegressionTest'`
2. `./perf/measure-before.sh`
3. `./perf/measure-after.sh`

## 관련 문서
1. `adr/ADR-0011-success-wrapper-null-body.md`
2. `adr/ADR-0012-domain-exception-500-fallback.md`
3. `adr/ADR-0013-validation-provider-missing.md`
4. `adr/implementation_phases.md`
5. `trouble-shooting/`
