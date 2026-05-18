## Summary
P0 서버 안정화 작업을 반영합니다.

- `SuccessWrapper` 응답 본문 손실 버그 수정
- `DomainException`이 500으로 내려가던 매핑 오류 수정
- Bean Validation provider 활성화(`spring-boot-starter-validation`)
- `SignUpRequest` 전화번호 정규식 이스케이프 오류 수정
- 회귀 테스트/계측 스크립트/ADR/트러블슈팅/핸드오프 문서 추가

## Related Issues
- Closes #1
- Closes #2
- Closes #3
- Closes #4

## Related ADR
- `/Users/saeyeonn/Desktop/Project/ontime/adr/ADR-0011-success-wrapper-null-body.md`
- `/Users/saeyeonn/Desktop/Project/ontime/adr/ADR-0012-domain-exception-500-fallback.md`
- `/Users/saeyeonn/Desktop/Project/ontime/adr/ADR-0013-validation-provider-missing.md`
- `/Users/saeyeonn/Desktop/Project/ontime/adr/implementation_phases.md`

## Before / After Metrics
Source:
- before: `/Users/saeyeonn/Desktop/Project/ontime/perf/results/measure-before-20260213-151613.md`
- after: `/Users/saeyeonn/Desktop/Project/ontime/perf/results/measure-after-20260213-152938.md`

| Metric | Before | After |
|---|---:|---:|
| `signup_valid size_download` | `0` | `960` |
| `login_seed_user size_download` | `0` | `962` |
| `meeting_list_missing_user status` | `500` | `404` |
| `meeting_list_missing_user (20 req)` | `500=20` | `404=20` |
| validation dependency refs | `0` | `1` |
| invalid phone persisted delta | `+1` | `0` |
| invalid signup (20 req) | `500=20` | `400=20` |

## Validation
- `./gradlew test --tests 'org.itm.ontime.presentation.ApiContractRegressionTest'`
- `./perf/measure-before.sh`
- `./perf/measure-after.sh`

## Docs / Handoff
- Report: `/Users/saeyeonn/Desktop/Project/ontime/adr/report.md`
- Handoff: `/Users/saeyeonn/Desktop/Project/ontime/adr/handoff.md`
- Package: `/Users/saeyeonn/Desktop/Project/ontime/adr/package.md`
- Troubleshooting index: `/Users/saeyeonn/Desktop/Project/ontime/trouble-shooting/README.md`
