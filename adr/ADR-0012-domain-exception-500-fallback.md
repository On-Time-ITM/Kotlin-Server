# ADR-0012: DomainException이 전용 매핑 없이 500으로 처리되는 문제

**Status**: Draft  
**Date**: 2026-02-13

## 문제
도메인 예외(`DomainException`, `NotFoundException` 등)가 `GlobalExceptionHandler`에서 전용 처리되지 않아, 일반 `Exception` 핸들러로 흘러가며 `500 Internal Server Error`로 응답된다.

## 근거 (Before Metrics)
- 측정 명령: `/Users/saeyeonn/Desktop/Project/ontime/perf/measure-before.sh`
- 측정 결과 파일: `/Users/saeyeonn/Desktop/Project/ontime/perf/results/measure-before-20260213-151613.md`
- 실측:
- `meeting_list_missing_user`: 단건 `status=500`
- `meeting_list_missing_user_distribution (20 requests)`: `status 500: 20`

## 문제 코드 위치
- `/Users/saeyeonn/Desktop/Project/ontime/src/main/kotlin/org/itm/ontime/application/error/GlobalExceptionHandler.kt:145`
- `/Users/saeyeonn/Desktop/Project/ontime/src/main/kotlin/org/itm/ontime/application/error/GlobalExceptionHandler.kt:146`
- `/Users/saeyeonn/Desktop/Project/ontime/src/main/kotlin/org/itm/ontime/application/error/exception/DomainException.kt:43`
- `/Users/saeyeonn/Desktop/Project/ontime/src/main/kotlin/org/itm/ontime/application/error/code/UserErrorCode.kt:11`

## 배경/원인
- `DomainException`은 자체 `ErrorResponse`(`statusCode`, `ProblemDetail`)를 구현하지만, `@ExceptionHandler(DomainException::class)`가 없다.
- 최종 fallback인 `@ExceptionHandler(Exception::class)`가 모든 도메인 예외를 포괄해 `CommonErrorCode.INTERNAL_ERROR`로 변환한다.

## 개선 방향
1. `GlobalExceptionHandler`에 `@ExceptionHandler(DomainException::class)`를 추가해 예외 자체의 HTTP 상태/바디를 사용한다.  
이유: 도메인 계층에서 정의한 에러 계약(404/409/400 등)을 API 응답으로 보존해야 한다.
2. 기존 `Exception` fallback은 비도메인 예외 전용으로 유지한다.  
이유: 예상치 못한 런타임 오류의 500 처리 경로는 필요하다.
3. 대표 케이스(존재하지 않는 사용자 조회)에 대한 상태코드 회귀 테스트를 추가한다.  
이유: 404가 다시 500으로 회귀하는 문제를 방지한다.

## Before 수치 (실측)
- `GET /api/v1/meeting/list/{missingUserId}`: 단건 `500`
- 동일 시나리오 20회 분포: `500=20`
- 기준 파일: `/Users/saeyeonn/Desktop/Project/ontime/perf/results/measure-before-20260213-151613.md`

## 적용 내용
- `GlobalExceptionHandler`에 `@ExceptionHandler(DomainException::class)` 추가
- 도메인 예외는 `ex.body`를 그대로 반환해 선언된 HTTP status를 보존
- 코드 위치:
- `/Users/saeyeonn/Desktop/Project/ontime/src/main/kotlin/org/itm/ontime/application/error/GlobalExceptionHandler.kt:146`
- `/Users/saeyeonn/Desktop/Project/ontime/src/main/kotlin/org/itm/ontime/application/error/GlobalExceptionHandler.kt:149`
- `/Users/saeyeonn/Desktop/Project/ontime/src/test/kotlin/org/itm/ontime/presentation/ApiContractRegressionTest.kt:55`

## After 수치 (실측)
- 측정 명령: `/Users/saeyeonn/Desktop/Project/ontime/perf/measure-after.sh`
- 기준 파일: `/Users/saeyeonn/Desktop/Project/ontime/perf/results/measure-after-20260213-152938.md`
- `meeting_list_missing_user`: 단건 `404`
- `meeting_list_missing_user_distribution (20 requests)`: `404=20`
- 회귀 테스트: `./gradlew test --tests 'org.itm.ontime.presentation.ApiContractRegressionTest'` 통과

## Diff (Before -> After)
- 단건 상태코드: `500 -> 404`
- 20회 분포: `500=20 -> 404=20`
- `500` 비율: `100% -> 0%`
