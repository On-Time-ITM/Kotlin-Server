# implementation_phases

## 우선순위 기준
1. 사용자/클라이언트 계약을 깨는 문제 우선
2. 데이터 무결성 훼손 문제 우선
3. 이후 성능/구조 개선 진행

## Phase 0 (즉시) - API 계약/무결성 복구
1. `ADR-0011-success-wrapper-null-body.md`  
우선순위: P0  
이유: 정상 응답 본문 손실은 모든 API 소비자 계약을 즉시 깨뜨림.
2. `ADR-0012-domain-exception-500-fallback.md`  
우선순위: P0  
이유: 도메인 오류가 500으로 왜곡되어 장애 오탐/클라이언트 재시도 폭증 유발.
3. `ADR-0013-validation-provider-missing.md`  
우선순위: P0  
이유: 잘못된 입력이 DB에 저장되어 데이터 무결성이 직접 훼손됨.
4. `Issue #4 (SignUp phone regex escape fix)`  
우선순위: P1  
이유: validation 활성화 이후 유효 입력까지 거절되는 false-negative를 제거해야 운영 영향이 줄어듦.

## Phase 1 - 기존 성능/안정성 ADR 실행
1. `ADR-0010-load-test-baseline.md`
2. `ADR-0006-no-cache-layer.md`
3. `ADR-0007-unpaginated-list-endpoints.md`
4. `ADR-0009-missing-explicit-indexes.md`

## Phase 2 - 보안/아키텍처/운영성
1. `ADR-0001-rate-limiting-and-open-endpoints.md`
2. `ADR-0002-domain-framework-coupling.md`
3. `ADR-0008-no-soft-delete-or-audit-trail.md`

## 실행 순서 (요약)
1. Measure before 고정 (`perf/measure-before.sh`)
2. P0 3건 코드 수정
3. Validate + measure after
4. ADR별 before/after/diff 업데이트
5. Phase 1~2 순차 진행
