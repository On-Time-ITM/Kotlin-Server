# ADR-0011: SuccessWrapper가 정상 응답 본문을 제거하는 문제

**Status**: Draft  
**Date**: 2026-02-13

## 문제
`ResponseBodyAdvice` 구현(`SuccessWrapper`)의 조건식 오류로 인해 대부분의 정상 응답에서 응답 본문이 `null`로 치환된다. 이로 인해 API가 `200 OK`를 반환해도 실제 응답 바디가 비어 있는 상태가 발생한다.

## 근거 (Before Metrics)
- 측정 명령: `/Users/saeyeonn/Desktop/Project/ontime/perf/measure-before.sh`
- 측정 결과 파일: `/Users/saeyeonn/Desktop/Project/ontime/perf/results/measure-before-20260213-151613.md`
- 단건 요청 실측:
- `signup_valid`: `status=200`, `size_download=0`, `content_length=0`
- `login_seed_user`: `status=200`, `size_download=0`, `content_length=0`

## 문제 코드 위치
- `/Users/saeyeonn/Desktop/Project/ontime/src/main/kotlin/org/itm/ontime/presentation/advice/SuccessWrapper.kt:47`
- `/Users/saeyeonn/Desktop/Project/ontime/src/main/kotlin/org/itm/ontime/presentation/advice/SuccessWrapper.kt:49`
- `/Users/saeyeonn/Desktop/Project/ontime/src/main/kotlin/org/itm/ontime/presentation/advice/SuccessWrapper.kt:60`

## 배경/원인
- `beforeBodyWrite`에서 `if (body == null || body.javaClass != Void::class.java) { return null }` 조건을 사용하고 있어, `Void`가 아닌 모든 정상 바디 객체를 `null`로 반환한다.
- JSON 응답 래핑 의도(`CommonResponse.success(body)`)보다 앞선 조기 반환으로 인해 래핑이 실행되지 않는다.

## 개선 방향
1. `beforeBodyWrite` 조기 반환 조건을 `body == null`만 처리하도록 수정한다.  
이유: 정상 객체 본문은 그대로 래핑 대상이어야 하며, `null`만 예외적으로 처리해야 한다.
2. `ProblemDetail`, 바이너리/스트리밍(`Resource`, `StreamingResponseBody` 등), 이미 래핑된 `CommonResponse`는 기존대로 우회한다.  
이유: 오류 응답/파일 응답/중복 래핑을 방지해야 한다.
3. 컨트롤러 단위 통합 테스트를 추가해 `200` 응답의 본문 크기(`size_download > 0`)를 회귀 지표로 고정한다.  
이유: 재발 시 즉시 탐지 가능하도록 계측 가능한 테스트가 필요하다.

## Before 수치 (실측)
- `POST /api/v1/auth/signup` 정상 요청: `200`, `size_download=0`, `content_length=0`
- `POST /api/v1/auth/login` 정상 요청: `200`, `size_download=0`, `content_length=0`
- 기준 파일: `/Users/saeyeonn/Desktop/Project/ontime/perf/results/measure-before-20260213-151613.md`

## 적용 내용
- `SuccessWrapper` 조기 반환 조건을 `body == null`로 제한
- `ProblemDetail`/스트리밍/이미 래핑된 응답은 그대로 통과
- JSON 이외 콘텐츠 타입은 `null`이 아니라 원본 `body`를 반환하도록 수정
- 코드 위치:
- `/Users/saeyeonn/Desktop/Project/ontime/src/main/kotlin/org/itm/ontime/presentation/advice/SuccessWrapper.kt:47`
- `/Users/saeyeonn/Desktop/Project/ontime/src/main/kotlin/org/itm/ontime/presentation/advice/SuccessWrapper.kt:58`
- `/Users/saeyeonn/Desktop/Project/ontime/src/test/kotlin/org/itm/ontime/presentation/ApiContractRegressionTest.kt:44`

## After 수치 (실측)
- 측정 명령: `/Users/saeyeonn/Desktop/Project/ontime/perf/measure-after.sh`
- 기준 파일: `/Users/saeyeonn/Desktop/Project/ontime/perf/results/measure-after-20260213-152938.md`
- `POST /api/v1/auth/signup` 정상 요청: `200`, `size_download=960`
- `POST /api/v1/auth/login` 정상 요청: `200`, `size_download=962`
- 회귀 테스트: `./gradlew test --tests 'org.itm.ontime.presentation.ApiContractRegressionTest'` 통과

## Diff (Before -> After)
- `signup_valid size_download`: `0 -> 960` (응답 본문 복구)
- `login_seed_user size_download`: `0 -> 962` (응답 본문 복구)
- `signup_valid status`: `200 -> 200` (상태코드 유지)
- `login_seed_user status`: `200 -> 200` (상태코드 유지)
