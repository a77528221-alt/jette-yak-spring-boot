# 제때약 프론트엔드

React 19 + TypeScript + Vite

## 명령

| 명령 | 하는 일 |
|---|---|
| `npm run dev` | 개발 서버 실행 |
| `npm run typecheck` | 타입 오류만 확인 |
| `npm run build` | 타입 확인 후 배포용 파일 만들기 (오류가 있으면 멈춤) |
| `npm run lint` | 코드 규칙 확인 |
| `npm test`, `npm run test:flows` | 자동 검사 (Node 22.18 이상 필요) |

## JavaScript에서 TypeScript로

- 화면·기능 파일 82개를 `.ts`/`.tsx`로 전환. 동작은 그대로 두고 타입만 추가
- 서버가 주는 데이터 모양은 [`src/types/api.ts`](src/types/api.ts) 한곳에 정리. 회원, 처방전, 복약 일정, 가족 등
- `tsconfig.json`은 가장 꼼꼼한 `strict` 사용. 직접 쓴 `any` 없음
- 검사 파일(`*.test.js`, `tools/qa/*.cjs`)은 JavaScript 유지
- 타입은 코드를 쓸 때의 약속이며, 서버가 실제로 그 모양을 보냈는지 실행 중에 검사하지는 않음

### 타입 덕분에 찾은 버그

처방전 삭제 확인창이 `message`, `confirmText`로 값을 넘겼지만 확인창은 `description`, `confirmLabel`을 읽음.
그래서 "관련된 모든 복약 일정이 함께 삭제됩니다"라는 경고가 화면에 나오지 않았음. 이름을 맞춰 고침.
