# Handoff

## 현재 상태
- 브랜치: `refactor/p0-contract-integrity`
- GitHub 이슈: `#1`, `#2`, `#3`, `#4`
- P0 수정/검증/계측 완료

## 완료된 변경
1. `SuccessWrapper` 응답 본문 null 회귀 수정
2. `DomainException` 전용 예외 핸들러 추가
3. validation starter 추가
4. `SignUpRequest` 전화번호 정규식 보정
5. 회귀 테스트(`ApiContractRegressionTest`) 추가
6. ADR before/after/diff 반영
7. troubleshooting 문서화

## 남은 작업(권장)
1. 이 브랜치 변경을 기능별 브랜치로 cherry-pick 재구성(필요 시)
2. 기존 워크트리 대량 변경과 충돌 정리
3. CI 환경에서 동일 테스트/측정 재실행
4. PR 생성 후 이슈 자동 닫힘 문구 정리

## 재현 명령
1. `./gradlew test --tests 'org.itm.ontime.presentation.ApiContractRegressionTest'`
2. `SPRING_DOCKER_COMPOSE_ENABLED=false SPRING_DATASOURCE_URL='jdbc:mysql://localhost:3307/ontime?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC' SPRING_DATASOURCE_USERNAME=root SPRING_DATASOURCE_PASSWORD=ontime SERVER_PORT=8081 ./gradlew bootRun`
3. `./perf/measure-after.sh`
