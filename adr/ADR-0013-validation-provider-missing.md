# ADR-0013: Bean Validation Provider 부재로 입력 검증이 비활성화되는 문제

**Status**: Draft  
**Date**: 2026-02-13

## 문제
요청 DTO에 `@Valid`, `@Pattern`, `@NotBlank`를 선언했지만, 빌드 의존성에 `spring-boot-starter-validation`이 없어 런타임 검증이 보장되지 않는다. 그 결과 형식이 잘못된 전화번호가 사용자 데이터로 저장된다.

## 근거 (Before Metrics)
- 측정 명령: `/Users/saeyeonn/Desktop/Project/ontime/perf/measure-before.sh`
- 측정 결과 파일: `/Users/saeyeonn/Desktop/Project/ontime/perf/results/measure-before-20260213-151613.md`
- 코드 증거:
- `spring-boot validation dependency references in build file: 0`
- DB 실측:
- invalid phone persisted count before: `0`
- invalid phone persisted count after: `1`
- delta persisted invalid phone rows: `1`

## 문제 코드 위치
- `/Users/saeyeonn/Desktop/Project/ontime/build.gradle.kts:32`
- `/Users/saeyeonn/Desktop/Project/ontime/build.gradle.kts:78`
- `/Users/saeyeonn/Desktop/Project/ontime/src/main/kotlin/org/itm/ontime/presentation/controller/auth/AuthController.kt:40`
- `/Users/saeyeonn/Desktop/Project/ontime/src/main/kotlin/org/itm/ontime/presentation/dto/request/auth/SignUpRequest.kt:10`
- `/Users/saeyeonn/Desktop/Project/ontime/src/main/kotlin/org/itm/ontime/presentation/dto/request/auth/SignUpRequest.kt:11`

## 배경/원인
- 컨트롤러는 `@Valid`를 사용하지만 검증 엔진(Hibernate Validator) 스타터가 누락되어 제약조건 검사 체인이 완성되지 않는다.
- 결과적으로 잘못된 형식 입력이 비즈니스 로직까지 전달되고, DB에 저장되어 데이터 무결성이 훼손된다.

## 개선 방향
1. `build.gradle.kts`에 `implementation("org.springframework.boot:spring-boot-starter-validation")`를 추가한다.  
이유: Bean Validation provider를 명시적으로 활성화해야 DTO 제약이 실제 실행된다.
2. `SignUpRequest` 검증 실패 시 `400` 반환과 DB 미저장을 검증하는 통합 테스트를 추가한다.  
이유: 입력 검증/무결성 보호를 재현 가능한 회귀 테스트로 고정해야 한다.
3. 이미 저장된 비정상 데이터(전화번호 포맷 불일치) 정리 스크립트를 별도 운영 절차로 분리한다.  
이유: 코드 수정만으로는 기존 오염 데이터를 복구할 수 없다.

## Before 수치 (실측)
- 빌드 파일 validation 의존성 참조 수: `0`
- 잘못된 전화번호 저장 증가량(delta): `+1`
- 기준 파일: `/Users/saeyeonn/Desktop/Project/ontime/perf/results/measure-before-20260213-151613.md`

## 적용 내용
- `build.gradle.kts`에 validation starter 추가
- 잘못된 signup payload의 `400` 응답을 검증하는 회귀 테스트 추가
- `SignUpRequest` 전화번호 정규식 이스케이프 오류 수정(유효 입력 false-negative 제거, 관련 이슈 `#4`)
- 코드 위치:
- `/Users/saeyeonn/Desktop/Project/ontime/build.gradle.kts:35`
- `/Users/saeyeonn/Desktop/Project/ontime/src/main/kotlin/org/itm/ontime/presentation/dto/request/auth/SignUpRequest.kt:12`
- `/Users/saeyeonn/Desktop/Project/ontime/src/test/kotlin/org/itm/ontime/presentation/ApiContractRegressionTest.kt:63`

## After 수치 (실측)
- 측정 명령: `/Users/saeyeonn/Desktop/Project/ontime/perf/measure-after.sh`
- 기준 파일: `/Users/saeyeonn/Desktop/Project/ontime/perf/results/measure-after-20260213-152938.md`
- validation 의존성 참조 수: `1`
- invalid phone persisted delta: `0`
- `signup_invalid_phone_distribution (20 requests)`: `400=20`
- `signup_valid`: `200`, `size_download=960`
- 회귀 테스트: `./gradlew test --tests 'org.itm.ontime.presentation.ApiContractRegressionTest'` 통과

## Diff (Before -> After)
- validation 의존성 참조 수: `0 -> 1`
- invalid phone persisted delta: `+1 -> 0`
- invalid signup 상태 분포: `500=20 -> 400=20`
