# TS-0002: `@WebMvcTest`에서 테스트 엔드포인트가 등록되지 않아 500 발생

## 문제
`ApiContractRegressionTest` 실행 시 `/test/*` 요청이 컨트롤러로 라우팅되지 않고 `NoResourceFoundException`(500) 발생.

## 문제 원인
- 테스트 컨트롤러를 테스트 클래스 내부 중첩 클래스로 두고 `@WebMvcTest(controllers=...)`에 지정했지만, 실제 컨텍스트 구성에서 예상대로 로드되지 않음.

## 문제 배경
- 초기 회귀 테스트를 빠르게 만들기 위해 테스트 클래스 내부에 컨트롤러를 배치했으나, 슬라이스 테스트의 컴포넌트 스캔/등록 경로와 충돌.

## 해결 방안
1. 테스트 컨트롤러를 테스트 파일의 top-level `@RestController` 클래스로 분리.
2. `@WebMvcTest`에 top-level 클래스들을 명시적으로 등록.
3. `@AutoConfigureMockMvc(addFilters = false)`를 유지해 보안 필터 영향 제거.
