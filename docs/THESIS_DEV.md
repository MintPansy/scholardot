# THESIS_DEV

- 논문 제목(임시): 영어 학술 문서를 문장 단위로 한·영 병렬 읽기/번역할 수 있는 웹 시스템의 설계 및 구현

1인 개발·풀스택 프로젝트를 컴퓨터공학 학사 졸업논문으로 완성하기 위한 진행 가이드입니다.

**ScholarDot**은 팀 프로젝트로 진행한 **PaperDot**을 기반으로 발전시킨 개인 프로젝트입니다. 서비스명·브랜딩·배포 체계는 ScholarDot으로 정리했지만, 초기 아이데이션·협업 경험·기술 시행착오는 PaperDot 시절에서 출발했습니다. 논문·일지를 읽을 때 “갑자기 등장한 신규 서비스”가 아니라 **팀 프로젝트 → 개인 재구축·고도화**의 연속선으로 보는 것이 맥락에 맞습니다.

개발 일지 본문의 운영·배포 URL은 ScholarDot 기준(`https://scholardot.vercel.app`, `https://scholardot-production.up.railway.app`)으로 통일되어 있습니다. 초기 도메인(`be-paper-dot.store` 등)은 API URL 하드코딩 제거(2026-03-25) 같은 **변경 이력을 설명하는 맥락**에서만 남아 있으며, 동일 계열 과거 배포 맥락은 `docs/THESIS_LIMITATIONS.md`, `docs/archive/`, `backend/compose/nginx/` 등을 참고할 수 있습니다.

또한 `frontend/SWYP_REVIEW.md`는 해당 시점의 회고 문서이며, 현재 서비스명(ScholarDot) 및 배포 URL 안내를 반영해 두었습니다.

---

## 0. 시스템 개요 (논문용)

날짜별 일지를 읽기 **전에** 아래 흐름을 한 블록으로 제시하면, 지도교수·심사 위원이 **전체 그림**을 빠르게 잡기 쉽다.

- **처리 파이프라인**: PDF 파싱 → 문서·문단 구조 분석 → OpenAI 기반 문장 단위 번역·텍스트 처리 → 프론트에서 병렬 렌더링(원문/번역) 및 읽기 보조 UI.
- **구조적 관점**: 읽기 경험·상태 복원·인터랙션은 **프론트(Next.js)** 중심, 인증·파일·번역 파이프라인·구조 분석·복잡도 계산은 **백엔드(Spring Boot)** 에 두는 **관심사 분리** 및 프론트/백엔드 **분리 배포**.
- **지능형 계층**: OpenAI API를 활용한 학술 번역, JSON 응답 검증, 재시도·문장 수 일치 검증 등 **외부 LLM 의존 구간의 신뢰성 확보** 전략.

---

## 핵심 기능 (논문에서 강조할 블록)

구현 범위가 넓어질수록 「무엇이 핵심 기여인가」가 흐려지기 쉽다. 아래를 **독립 소제목**으로 두고 서술하면 설득력이 올라간다. (구현·일지 대응: 2026-04-09~10 정량 분석·KaTeX·번역 파이프라인 항목.)

- **문서 구조 분석 (문단, 수식, 이미지)**: 페이지별 문단·이미지 집계, 문장·LaTeX 구간 기반 수식 카운트, 분포 테이블 등.
- **복잡도 점수 계산**: 수식·이미지·문단 길이 가중치를 반영한 정량 지표(v1)로 문서 난이도·특성 요약.
- **번역 및 렌더링**: OpenAI 기반 문장 단위 한·영 병렬 표시, KaTeX 수식 렌더링, 업로드·진행률·미리보기 UX.
- **논문 내용 요약 (MVP)**: 번역 파이프라인 완료 후 앞부분 원문을 LLM으로 요약(주제·방법·결과·한계), 읽기 화면에서 접이식 패널로 제공.

---

## 1. 논문 구조와 개발의 매핑

| 논문 챕터 | 개발에서 대응하는 것 |
|-----------|----------------------|
| **서론** | 연구 배경, 문제 정의, 목표 (README·기능 명세로 정리) |
| **관련 연구** | 기술 선정 이유 (Next.js, Spring Boot, PDF.js, OpenAI 등) |
| **시스템 설계** | 아키텍처 다이어그램, API 설계, DB 스키마 |
| **구현** | 프론트/백엔드 핵심 기능별 구현 내용 (이미 README에 일부 있음) |
| **실험·평가** | 성능 측정, 사용성 테스트, 번역 품질 비교 등 |
| **결론** | 한계점, 향후 과제 |

→ **개발하면서 위 항목별로 문서/스크린샷/수치를 모아두면** 논문 작성 시 그대로 활용할 수 있다.

---

## 2. 단계별 진행 추천 (3단계)

### Phase 1: 기반 정리 (1~2주)
- [x] **논문 주제·목표 문장** 한 줄로 정리 (예: "영어 학술 논문 PDF의 자동 한글 번역 및 병렬 읽기를 지원하는 웹 시스템 설계 및 구현")
- [x] **시스템 구성도** 그리기 (사용자 → 프론트 → 백엔드 → DB/스토리지/OpenAI)
- [x] **API·ER 다이어그램** 정리 (Swagger + DB 스키마 스크린샷 또는 Mermaid)
- [x] `docs/ARCHITECTURE.md` 등에 설계 문서로 저장 → 논문 "시스템 설계" 챕터 초안

### Phase 2: 핵심 기능 완성 + 논문용 “기여점” 정리 (4~6주)
- [x] README의 **개발 추천 아이디어** 중 1~2개 우선 구현  
  - 추천: **번역 검색+하이라이트**, **실시간 번역 진행률(SSE)**  
  - 각 기능을 "논문의 구현/기여" 한 단락으로 정리
- [x] **기술적 난제 해결** 기록  
  - 예: PDF 텍스트–번역 매칭, 폴링 vs SSE, OAuth 플로우  
  - 트러블슈팅을 "구현" 챕터의 소제목으로 활용
- [ ] 테스트·CI 도입 (README 5번 항목) → "품질 유지" 내용으로 논문에 활용

### Phase 3: 실험·평가 및 논문 마무리 (2~4주)
- [ ] **정량 실험**  
  - 번역 완료 시간, API 응답 시간, 대용량 PDF 처리 시간 등
- [ ] **정성 평가**  
  - 소규모 사용자 테스트 또는 자기 사용 시나리오 정리
- [ ] 논문 초안 작성 및 지도교수 피드백 반영

**Phase별 한 줄 임팩트 (교수님용)**

> **Phase 1 결과:** 논문 「시스템 설계」에 넣을 아키텍처·API·DB 근거 문서를 갖춤.

> **Phase 2 결과:** 핵심 기능과 난제 해결 사례를 「구현·기여」 문단으로 바로 옮길 수 있다.

> **Phase 3 결과:** (완료 시) 정량·정성 지표로 「실험·평가·결론」의 실증 근거를 완성한다.

---

## 3. 1인 개발 시 유의사항

| 항목 | 권장 방법 |
|------|-----------|
| **기록** | 기능/버그별로 `docs/`에 짧은 메모(문제→해결→참고) 적기 |
| **커밋** | feat/fix 단위로 자주 커밋 → "구현 이력"이 논문 작성 시 도움 됨 |
| **문서** | README, SETUP, ARCHITECTURE를 논문 부록/참고자료로 활용 |
| **범위** | 기능을 과하게 넓히지 말고, 구현한 것의 "품질과 설명"을 높이기 |

---

## 4. 논문용 문서 템플릿 (선택)

- `docs/THESIS_CONTRIBUTIONS.md` — 논문 "기여" 문단 초안 (기능별 1~2문단)
- `docs/THESIS_EXPERIMENTS.md` — 실험 설계·결과 메모 (표·수치)
- `docs/THESIS_LIMITATIONS.md` — **기존 시스템 한계(ERR_CONNECTION_TIMED_OUT 등) + 가용성·배포 개선** 문단 및 실질 글감, 코드/API 가이드
- `docs/ARCHITECTURE.md` — 시스템 구성도, API 요약, DB 개요

필요 시 위 파일들을 만들어 두고 개발하면서 조금씩 채우면 논문 집필 시 바로 옮겨 쓸 수 있다.

### 가용성·배포 개선 (논문 반영용)

- **기존 한계**: 이전 배포 사이트 `ERR_CONNECTION_TIMED_OUT` → 도메인/서버 관리 부재로 서비스 중단.
- **개선 방향**: 호스팅·배포 전략(Vercel + GitHub), 도메인/SSL, 헬스 체크·모니터링, 에러 처리 UX(안내 메시지·재시도).
- **문단·구현 가이드**: `docs/THESIS_LIMITATIONS.md`에 논문용 문단 예시와, 헬스 API·모니터링·프론트 에러 UX를 위한 코드·API 가져오는 방법을 정리해 두었다.

---

## 5. 참고

- 루트 [README.md](../README.md) — 프로젝트 개요, 기술 스택, 개발 추천 아이디어 5가지
- [frontend/README.md](../frontend/README.md) — 기여 내용·트러블슈팅 (논문 "구현" 참고)
- [SETUP.md](SETUP.md) — 실행 방법

---

## 6. 개발 일지

날짜별 기록을 읽기 전에 상단 **`## 0. 시스템 개요 (논문용)`** 과 **`## 핵심 기능`** 을 먼저 두면, 서비스 전체 그림이 일지에 묻히지 않는다.

### 이 파일을 졸업논문에 쓰는 방법

1. **「구현」챕터**  
   날짜별 항목을 기능 단위 소제목으로 나누어 서술한다. 여기 적어 둔 **문제 → 원인 → 조치 → 관련 파일 경로**는 초안 문장을 그대로 옮기거나 각주·인용으로 연결하기 좋다.

2. **「연구의 의의·기여」**  
   각 일지 끝의 `> 본 작업은 … 효과를 얻었다` 요약을 논문 말투로 다듬어, “사용자 경험·신뢰성·유지보수” 등 **한두 문장 기여**로 쓴다.  
   바로 아래에 붙인 **`> 결과: …` 한 줄**은 과정보다 **임팩트(무엇이 좋아졌는지)**를 드러내는 용도로 두었으므로, 초록·기여 요약·슬라이드에 우선 반영하면 지도교수 피드백에 유리하다.

3. **「실험·평가」**  
   UX 개선(이어 읽기, 문서 라이브러리, 로그인 유지 등)은 **과제 수행 시간·클릭 수·오류율·설문** 같은 지표와 짝을 지어 표로 정리하면 평가 챕터의 근거가 된다. (일지에는 “무엇을 바꿨는지”만 있어도 된다.)

4. **부록·이력**  
   `THESIS_DEV.md` 전체 또는 발췌를 부록으로 두거나, Git 커밋 해시·날짜와 함께 “구현 이력”으로 제시하면 재현성·성실성을 보여준다.

5. **진행 관리**  
   상단 Phase 1~3 체크리스트와 일지 날짜를 맞춰 두면, 지도교수와 **논문 일정·남은 작업**을 공유하기 쉽다.

---

### 2026-03-17 (프론트 홈·푸터 정리)

- **홈 화면 가운데 정렬**
  - Hero, 핵심 기능 카드, 데모 섹션, CTA가 왼쪽으로 쏠리던 문제 해결.
  - 원인: `globals.css` 리셋의 `section { display: block }`가 Tailwind `flex`를 덮어씀.
  - 조치: 리셋에서 `section` 제외, `.home-page section`에 `display: flex !important`, `flex-direction: column`, `align-items: center` 적용. 각 섹션에 `flex flex-col items-center` 유지.
  - `layout.tsx`에서 body의 flex/추가 wrapper 제거해 블록 흐름 복원, `mx-auto`가 동작하도록 정리.
- **푸터**
  - 로고를 `newlogo3.png`로 변경.
  - 로고 크기 350×150px로 고정, CSS와 Image `width`/`height`·`sizes="350px"` 통일로 리사이즈 시 레이아웃 시프트 방지.
- **문서**
  - 논문 md에 당일 작업 내용 반영 (본 개발 일지).

> 본 작업은 홈 화면의 레이아웃 정렬 불일치와 브랜드 일관성 부재를 개선하기 위한 것으로, CSS 렌더링 충돌을 해소하고 로고를 통일함으로써 서비스 첫인상의 완성도를 높이는 효과를 얻었다.

> 결과: UX 안정성 개선 및 홈·푸터 레이아웃·브랜드 일관성 확보.

### 2026-03-20 (백엔드 스토리지 S3 마이그레이션 + 로그인 UX 개선)

- **스토리지 마이그레이션 (NCP → AWS S3 + 로컬 fallback)**
  - `ObjectStorageClient` 인터페이스 유지한 채, 내부 구현을 S3로 교체.
  - AWS 환경변수(`AWS_ACCESS_KEY_ID`, `AWS_SECRET_ACCESS_KEY`, `AWS_REGION`, `AWS_S3_BUCKET`)가 없으면 `LOCAL_STORAGE_ROOT` 아래 로컬 폴더로 저장/다운로드하도록 fallback 구현.
  - 기존 `storagePath` 문자열 형식에 대해 objectKey를 추출하는 `StoragePathParser`를 일반화(`ncloud://`, `s3://`, `local://`, 프로토콜 없는 형태 모두 지원).
- **AWS SDK v3 최신화**
  - `software.amazon.awssdk:s3` 버전을 `2.42.15`로 업그레이드.
- **업로드/다운로드 경로 유지**
  - 업로드/다운로드 비즈니스 로직(`DocumentFileService`, `DocumentDownloadService`)의 호출 흐름은 유지하고, 스토리지 구현/경로 파싱만 교체.
- **로그인 기능 개선 (프론트 전용)**
  - 로그인 페이지 소셜(OAuth) 버튼에 로딩/중복 클릭 방지 UX 추가.
  - `IsLogin`에서 `/auth/token`, `/users/me` 호출 실패 시 토스트 안내 + 로그인 상태 초기화로 사용자 경험 개선.
- **논문 문서 반영**
  - `docs/THESIS_LIMITATIONS.md` 및 `docs/THESIS_DEV.md`에 위 변경사항과 “가용성/장애 대응 관점”의 정리를 추가.

> 본 작업은 스토리지 의존성을 특정 클라우드 벤더에서 분리하고 로그인 과정의 사용자 피드백을 강화하기 위한 것으로, 환경 변수 기반 스토리지 전환과 로딩 UX 추가를 통해 배포 유연성과 사용 편의성을 동시에 확보하는 효과를 얻었다.

> 결과: S3/로컬 이중 스토리지와 로그인 피드백으로 배포 유연성·운영 신뢰성 향상.

### 2026-03-20 (추가: 프론트 홈/사이드바 중앙정렬 + UI 데모/로컬 기동)

- **홈 화면 UI 안정화 (프론트)**
  - `app/page.tsx`에서 Tailwind 유틸 의존을 제거하고, 전면 CSS 모듈(`page.module.css`)로 재구성해 가운데 정렬(무게중심) 흔들림을 줄인다.
  - Hero(중앙 집중) + Preview(독립 카드) + Features/Demo/CTA의 정렬 축을 CSS에서 일관되게 고정.
- **마이페이지 사이드바 아이콘 찌그러짐 방지 (프론트)**
  - 사이드바 폭(`%`) 기반 레이아웃 변동을 줄이기 위해 고정 폭으로 변경하고, 아이콘 이미지 비율 유지를 위해 `object-fit: contain` 적용.
- **읽기 화면 CSS 가독성/대비 조정 (프론트)**
  - `readHeader.module.css`, `readList.module.css`에서 폰트 크기/색/호버/선택 UI를 조정해 읽기 경험을 개선.
- **로그인 데모 우회(“UI만” 목적, 프론트 전용)**
  - `app/login/page.tsx`의 체험 버튼을 OAuth 대신 “데모 유저처럼” 동작하도록 변경해 `/read` 진입을 UI 테스트 단계에서 가능하게 했다.
- **백엔드 로컬 기동/빌드 오류 해결 (백엔드/DevOps)**
  - Docker 빌드 실패 원인(컴파일 에러) 수정: `ObjectStorageClientConfig`, `UserDocNoteService`의 문제를 최소 수정으로 해결.
  - 런타임/부팅 실패 원인인 필수 env 미설정(`JWT_SECRET`, OAuth 필수 값들)을 로컬용 더미 값으로 채워 서버가 기동되도록 처리.

> 본 작업은 프론트 레이아웃 불안정성과 로컬 개발 환경 기동 오류를 해소하기 위한 것으로, CSS 모듈 전환과 환경 변수 정비를 통해 개발·시연 환경의 안정성을 높이는 효과를 얻었다.

> 결과: CSS 모듈·환경 정비로 개발·시연 재현성과 UI 안정성 확보.

### 2026-03-25 (Phase 1 완료: ARCHITECTURE.md 작성 + API URL 정리)

- **`docs/ARCHITECTURE.md` 전면 재작성**
  - 기존 TODO 투성이 초안을 실제 코드 기반으로 완성.
  - Mermaid 시스템 구성도: 프론트 → 백엔드 → DB/S3/OpenAI 전체 흐름 다이어그램.
  - Mermaid 시퀀스 다이어그램: PDF 업로드 → 비동기 번역 파이프라인 → 번역 쌍 조회 흐름.
  - API 엔드포인트 전체 표 정리 (인증/문서/파이프라인/노트/LLM).
  - DB 테이블 7개 전체 컬럼 정리 (users, social_accounts, documents, document_files, doc_units, doc_unit_translations, user_doc_notes).
  - 기술 스택 선정 이유 1~2문장 정리 → 논문 "관련 연구" 챕터 재료.
  - → 논문 "시스템 설계" 챕터 뼈대 완성.

- **API URL 하드코딩 제거 (프론트 - `app/config/env.ts`)**
  - 기존 폴백: `"https://be-paper-dot.store"` (만료된 도메인) → `"http://localhost:8080"`으로 교체.
  - 모든 서비스 파일(services/document.ts, logout.ts, withdraw.ts, app/api/document.ts)은 이미 `getApiUrl()`을 통해 통일되어 있었다. 폴백 값만 수정.
  - 로컬 개발 시 `.env.local` 없이도 백엔드 기본 포트로 연결된다.

> 본 작업은 논문 "시스템 설계" 챕터의 기반 문서를 확보하고 만료된 API 주소를 정비하기 위한 것으로, 실제 코드 기반의 아키텍처 다이어그램·API 표·DB 스키마를 완성함으로써 논문 집필에 바로 활용 가능한 구조 문서를 갖추는 효과를 얻었다.

> 결과: 코드 기반 설계 산출물·API 연결 정비로 논문·재현성 근거 강화.

---

### 2026-03-25 (형광펜 기능 완성)

- **색상 사전 선택 UI 추가 (프론트 - ReadList.tsx)**
  - 사이드바에 형광펜 색상 선택 버튼(노랑/분홍/파랑) 3개 추가.
  - 선택된 색상에 테두리·scale 표시(`colorPickerBtnActive`)로 현재 활성 색상을 명확히 표시.
  - 기존에 우클릭 context menu에서만 색상 변경이 가능하던 구조에서, 클릭 전 색상을 사이드바에서 사전 선택하는 방식으로 개선.

- **복습 큐 → 문장 위치 점프 (프론트 - ReadList.tsx)**
  - `reviewQueue`를 `Object.entries(highlightMap)`로 변경해 key(docUnitId + lang 정보) 보존.
  - `jumpToHighlight(key)` 콜백 추가: key에서 docUnitId 추출 → data 배열에서 인덱스 조회 → itemRef 기반 smooth scroll.
  - 복습 큐 항목에 색상 dot + hover 인터랙션 스타일 적용, 클릭 시 해당 문장으로 이동.

- **완성된 형광펜 기능 전체 흐름**
  - 사이드바에서 색상 선택 → 문장 클릭 → localStorage 즉시 반영 → 복습 큐에 dot+텍스트 표시 → 복습 큐 클릭 → 해당 문장 smooth scroll.
  - 텍스트 선택 후 팝오버 "하이라이트" 클릭 시 백엔드 API(`POST /notes`) 저장도 병행.

> 본 작업은 학습 중 중요 문장을 즉시 표시하고 복습 경로를 확보하기 위한 것으로, 색상 선택 UI·localStorage 저장·복습 큐 이동을 연결함으로써 능동적 독해를 지원하는 핵심 학습 보조 기능을 완성하는 효과를 얻었다.

> 결과: 형광펜·복습 큐로 능동 독해 지원 UX 및 논문 「기능 기여」 명확화.

---

### 2026-03-24 (추가: ScholarDot 형광펜 기능 구현 계획)
- 형광펜 기능 구현 계획 (프론트 - @components/Read.tsx)

- 문장 단위 클릭으로 3색 하이라이트(노랑=중요, 초록=이해, 핑크=질문) 토글 기능 설계.

- 상태 관리: highlights: Highlight[], selectedColor: string state 추가 및 useEffect로 localStorage 로드.

- 문장 렌더링 수정: sentences.map()에서 className={sentence ${hl ? highlight-${hl.color} : ''}} 적용, onClick={toggleHighlight} 핸들러 연결.

- 하이라이트 토글 로직 핵심 (프론트 - Read.tsx)

- toggleHighlight(page, idx, color): 기존 하이라이트 제거 후 신규 추가/저장 로직 구현.

- CSS 오버레이: .highlight-yellow { background: rgba(255,255,0,0.3); } 등 3색 스타일링.

- 데이터 구조: {pageIndex: number, sentenceIndex: number, color: string}[] 배열로 문장별 색상 추적.

- localStorage 유틸리티 신규 (@lib/localStorage.ts)

- saveHighlights(key: string, data: Highlight[]): JSON 직렬화 후 저장.

- loadHighlights(key: string): Highlight[]: 파싱 후 빈 배열 반환 기본값 처리.

- 다중 PDF 지원: 키에 highlights-${pdfName} 형식 적용.

- 사이드바 UI 연계 준비 (프론트)

- 색상 선택 버튼 3개 추가: 클릭 시 setSelectedColor('yellow'|'lightgreen'|'pink').

- 하이라이트 미리보기/관리 영역 예약: 복습 큐 연결을 위한 데이터 연동 준비.

> 본 항목은 형광펜 기능의 설계 방향을 사전에 정의하기 위한 것으로, 상태 구조·CSS 오버레이·localStorage 유틸리티를 미리 설계함으로써 이후 구현 단계에서 방향 혼선 없이 진행할 수 있는 기반을 마련하는 효과를 얻었다.

> 결과: 구현 전 설계 정렬로 개발 방향 혼선 방지 및 논문 「설계」 서술 재료 확보.

---

### 2026-03-26 (논문 읽기 UX 완성도 개선 — 버그 수정 및 DB 연동 강화)

- **형광펜 색상 저장 버그 수정 (프론트 - ReadList.tsx)**
  - 텍스트 선택 후 팝오버 "하이라이트" 버튼 클릭 시 항상 노란색(`#fff59d`)으로 저장되던 버그 수정.
  - 원인: `handleSaveHighlight` 내부 `color` 필드가 `highlightColor` state를 참조하지 않고 상수로 하드코딩되어 있었다.
  - 조치: `highlightColorToHex(color: HighlightColor): string` 헬퍼 추가 (yellow→`#fff59d`, pink→`#f472b6`, blue→`#0ea5e9`), `handleSaveHighlight`의 color 필드를 `highlightColorToHex(highlightColor)`로 교체 및 dependency array에 반영.

- **메모 입력/수정 모달 구현 (프론트 - ReadList.tsx)**
  - 기존 `window.prompt()` 방식 → 스타일드 모달(overlay + textarea)로 전면 교체.
  - 신규 메모 작성: 팝오버 "메모" 버튼 클릭 → memoModal state 오픈, 기존 selectionModal 닫기.
  - 기존 메모 수정: 문단 내 `📝 N` 배지 클릭 → 해당 메모 내용이 미리 채워진 모달 오픈.
  - `Ctrl+Enter`로 저장, `Escape`로 닫기 단축키 지원.
  - 모달 타이틀을 "메모 추가" / "메모 수정"으로 분기해 사용자에게 맥락 전달.

- **메모 수정 API 연동 (프론트 + 백엔드)**
  - 백엔드 `PUT /api/v1/documents/{documentId}/notes/{noteId}` 엔드포인트가 이미 구현되어 있었으나 프론트에서 미사용 상태였다.
  - `app/api/document.ts`에 `updateNote()` 함수 추가 (PUT 요청).
  - `handleSubmitMemo`에서 `memoModal.noteId` 존재 여부에 따라 `updateNote` / `createNote` 자동 분기.

- **복습 큐 항목 삭제 버튼 추가 (프론트 - ReadList.tsx)**
  - 복습 큐 각 항목에 `×` 삭제 버튼 추가 (hover 시에만 표시, opacity 트랜지션 적용).
  - 버튼 클릭 시 `stopPropagation()`으로 문장 이동 이벤트와 분리.
  - 기존에는 반드시 본문에서 우클릭 → 컨텍스트 메뉴로만 삭제 가능했던 UX 개선.

- **에러 처리 UX 개선: alert → toast (프론트 - NewDocument.tsx)**
  - PDF 타입 미스매치 오류(`alert("PDF 파일만 업로드 가능합니다.")`) 2곳 → `toast.error()`로 교체.
  - 파일 업로드 실패 오류 `alert(message)` → `toast.error(message)`로 교체.
  - `react-toastify`는 기존에 의존성 설치 및 `Layout.tsx`에 `<ToastContainer>` 배치가 완료된 상태였다.
  - 디버그용 `console.log("translatedText", translatedText)` 제거.

- **하이라이트 DB 영속화 (프론트 - ReadList.tsx)**
  - 기존: 문장 클릭 하이라이트는 localStorage에만 저장 → 다른 기기 접속 / 캐시 초기화 시 전부 소실.
  - 변경: `applyHighlight` 호출 시 localStorage 저장과 동시에 `POST /notes`(noteType: HIGHLIGHT)로 DB 저장.
  - `removeHighlight` 시 `notesByDocUnitId`에서 HIGHLIGHT 노트를 조회해 `DELETE /notes/{noteId}` 연동.
  - 노트 로드 완료 후 DB HIGHLIGHT → `highlightMap` 동기화 useEffect 추가: localStorage에 없는 항목만 보완해 다른 기기 접속 시 하이라이트 복원.
  - 언어(en/ko) 추론: `note.content`와 `item.sourceText` 비교로 key(`${docUnitId}:en|ko`) 결정.

- **번역 데이터 새로고침 내구성 개선 (프론트 - ReadList.tsx, NewDocument.tsx)**
  - 기존: `translationPairs`, `fileName`, `documentId`가 sessionStorage에만 저장 → 새로고침 시 전부 유실, 업로드 과정 재시작 필요.
  - 변경 (NewDocument.tsx): 번역 완료 시점(`applyResult`)에 세 값을 sessionStorage와 localStorage에 동시 저장. localStorage 용량 초과 시 try/catch로 조용히 무시.
  - 변경 (ReadList.tsx): 데이터 초기화 시 sessionStorage 우선, 없으면 localStorage fallback으로 읽도록 변경.
  - 효과: 새로고침해도 마지막 번역 결과를 복원해 읽기 화면을 유지.

> 본 작업은 형광펜 색상 오류·메모 UX 불편·하이라이트 데이터 휘발성 등 읽기 화면 전반의 신뢰성 문제를 해소하기 위한 것으로, 버그 수정·DB 영속화·toast 전환을 통해 읽기 화면의 기능 완성도와 데이터 내구성을 높이는 효과를 얻었다.

> 결과: 읽기 화면 신뢰성·데이터 내구성 향상 및 메모·하이라이트 UX 완성도 확보.

---

### 2026-03-27 (실험 실행 점검 — 로컬 환경 이슈 확인)

- **실험 실행 전제 점검 (Experiment)**
  - `experiment/README.md`, `measure_pipeline.py`, `measure_latency.py` 기준으로 실험 절차와 필수 조건을 재확인.
  - `01page.pdf` 자체는 입력 파일로 사용 가능하며, 핵심 전제는 `localhost:8080` 백엔드 정상 기동이다.

- **DB 기동 이슈 (Docker)**
  - `docker compose -f compose/docker-compose.local.yml up -d` 실행 시 Docker 엔진 연결 실패.
  - 오류 핵심: `open //./pipe/dockerDesktopLinuxEngine: The system cannot find the file specified.`
  - 원인 정리: compose 파일 문법 문제가 아니라 Docker Desktop daemon 미실행 상태.

- **백엔드 기동 이슈 (Spring Boot/Gradle)**
  - `./gradlew bootRun --args='--spring.profiles.active=local'` 실행 시 실패.
  - 오류 핵심: Java Toolchain 17 미탐지(`Cannot find a Java installation ... languageVersion=17`).
  - 원인 정리: 애플리케이션 코드 문제보다 로컬 JDK 17 런타임/환경변수 미구성 이슈.

- **오늘 결론 및 다음 액션**
  - 오늘은 코드 변경/성능 측정 실행 대신, 실험 막힘 원인을 환경 레벨에서 분리 진단.
  - 다음 실행 순서: Docker Desktop 엔진 실행 확인 → JDK 17 설치 및 `JAVA_HOME` 점검 → 백엔드 기동 확인 후 `measure_pipeline.py`부터 재시도.

> 본 작업은 정량 실험 실행 전 로컬 환경의 전제 조건을 점검하기 위한 것으로, Docker 데몬 미실행과 JDK 설치 누락을 원인으로 특정함으로써 재시도 시 불필요한 코드 수정 없이 환경 설정만으로 해결 가능함을 파악하는 효과를 얻었다.

> 결과: 실험 재현을 가로막던 환경 원인 특정으로 이후 측정·논문 「실험」 준비 시간 단축.

### 2026-03-28 (프론트 Vercel 배포 + 백엔드 Railway·운영 환경 정리)

- **프론트 프로덕션 배포 (Vercel)**
  - `frontend`를 Root Directory로 두고 배포 완료. 공개 URL: `https://scholardot.vercel.app/`.
  - 빌드 실패 원인: `package.json`에 `@fontsource/noto-sans-kr`, `@fontsource/roboto` 추가 후 `pnpm-lock.yaml` 미갱신 → CI의 frozen-lockfile과 불일치 (`ERR_PNPM_OUTDATED_LOCKFILE`).
  - 해결: 로컬에서 `pnpm install`로 lockfile 동기화 후 커밋·푸시.

- **배포 아키텍처 정리 (논문·운영 메모)**
  - Vercel은 Next.js 프론트 전용. Spring Boot·PostgreSQL·장시간 프로세스는 Railway / Render / Fly.io / AWS 등 별도 호스팅.
  - 시크릿(JWT, OAuth, OpenAI, S3)은 호스팅 환경 변수로만 주입, 저장소에 커밋하지 않는다.

- **환경 변수·문서 (`frontend`)**
  - `.env.local`: 개인/로컬용으로 유지, 커밋 대상 아님.
  - `.env.example`: 플레이스홀더 중심으로 두고 팀·배포 참고용으로 쓰는 편이 좋다. `.gitignore`의 `.env*` 때문에 예시 파일이 무시되면 `!.env.example`로 예외 처리 검토.

- **카카오 로그인·CORS·OAuth (백엔드 분리 배포)**
  - 카카오 플로우는 브라우저가 백엔드 `oauth2/authorization/kakao`로 진입하고, 콜백은 백엔드 `login/oauth2/code/kakao` → 공개 HTTPS 백엔드가 필수.
  - Kakao 개발자 콘솔 Redirect URI는 **프론트가 아니라 배포된 백엔드 도메인** 기준.
  - CORS 및 로그인 후 리다이렉트: `SecurityConfig`가 `scholardot.frontend.base-url` 단일 출처 사용 → 프로덕션에서는 `FRONTEND_BASE_URL=https://scholardot.vercel.app` 등으로 맞출 것. Vercel `NEXT_PUBLIC_API_URL`은 배포된 백엔드 URL로 설정.

- **Railway·PostgreSQL 연동 메모**
  - Spring 표준: `SPRING_DATASOURCE_URL`(JDBC), `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`.
  - Railway에서는 Postgres 서비스 변수를 참조하는 형태로 채움 (예: `jdbc:postgresql://${{Postgres.PGHOST}}:${{Postgres.PGPORT}}/${{Postgres.PGDATABASE}}`, 사용자·비밀번호도 `${{Postgres.PGUSER}}` 등). `Postgres` 부분은 대시보드상 DB 서비스 이름과 일치해야 한다.

- **로컬 도구 (Windows)**
  - `openssl rand -hex 32` 미설치 시: PowerShell에서 `[System.Security.Cryptography.RandomNumberGenerator]`로 32바이트 hex 생성해 `JWT_SECRET` 등에 사용할 수 있다.

> 본 작업은 프론트와 백엔드를 각각 Vercel·Railway에 분리 배포하고 운영 환경 변수를 체계화하기 위한 것으로, 실제 서비스 URL 기준으로 OAuth·CORS·스토리지 설정을 완성함으로써 외부에서 접근 가능한 프로덕션 서비스 기반을 확보하는 효과를 얻었다.

> 결과: 공개 URL 기준 프로덕션 서비스·OAuth·CORS 운영 규칙 확립으로 외부 시연·평가할 수 있다.

---

### 2026-03-30 (ScholarDot 읽기 화면 UX 고도화 — 하이라이트·이어읽기·복습큐·검색 이동)

- **3색 하이라이트 색상 변경 + 토글 + 문서별 저장 (프론트 - ReadList.tsx)**
  - `HighlightColor` 타입을 `"yellow" | "pink" | "blue"` → `"yellow" | "green" | "pink"` 로 변경 (파랑 제거, 초록 추가).
  - 문장 클릭 동작을 토글 방식으로 수정: 이미 하이라이트된 문장을 다시 클릭하면 해제, 미하이라이트 문장은 현재 선택 색으로 적용.
  - localStorage 키를 `${namespace}:highlights` → `${namespace}:${documentId ?? 'local'}:highlights` 로 변경해 문서별 독립 저장 구현.
  - hex 색상 매핑 및 RGBA 스타일 함수(`highlightColorToHex`, `highlightColorToStyle`)를 초록 계열로 업데이트 (`#4ade80`, `rgba(74, 222, 128, 0.35)`).
  - DB 노트 동기화 색상 매핑도 `#0ea5e9(파랑)` → `#4ade80(초록)` 으로 일관 수정.

- **이어읽기 기능 추가 (프론트 - localStorage.ts + ReadList.tsx)**
  - `lib/localStorage.ts`에 `ReadingProgress` 인터페이스(`{ pageIndex, scrollTop, updatedAt }`) 및 `getReadingProgress` / `setReadingProgress` 헬퍼 함수 추가.
  - localStorage 키 형식: `readingProgress-${pdfName}` (기존 `${namespace}:position:*` 두 개 분리 키 → 단일 JSON 키로 통합).
  - 초기화 시 새 키 우선 읽고 구 키로 fallback 처리해 하위 호환 유지.
  - `saveReadingPosition`에서 `updatedAt: Date.now()`를 포함해 저장.
  - 3초마다 `setInterval`로 현재 페이지·스크롤 위치 자동저장하는 useEffect 추가.
  - 사이드바 "마지막 위치 이어 읽기" 버튼은 기존 `jumpToSavedPosition` 연결 유지.

- **복습 큐 기능 강화 (프론트 - ReadList.tsx + readList.module.css)**
  - `reviewQueue` useMemo를 페이지 오름차순 정렬로 수정: `data.findIndex`로 각 key의 실제 data 배열 위치 비교.
  - `pageOfKey(key)` 헬퍼 추가: key → docUnitId → data 인덱스 → `Math.floor(idx / ITEMS_PER_PAGE) + 1` 로 페이지 번호 계산.
  - 각 복습 큐 항목에 `p.N` 페이지 라벨 표시 (`reviewQueuePageLabel` 클래스).
  - "전체 삭제" 버튼 추가 (`clearAllHighlights` 콜백): 복습 큐가 1개 이상일 때만 조건부 렌더링.
  - `jumpToHighlight` 에 `setSelectedPageIndex(Math.floor(idx / ITEMS_PER_PAGE))` 추가: 복습 큐 클릭 시 사이드바 페이지 하이라이트도 동기화.
  - 기존 8개 제한(`slice(0, 8)`) 제거 → 전체 항목 표시.
  - CSS: `reviewQueueTitleRow`(flex between), `reviewQueueClearBtn`, `reviewQueuePageLabel`, `reviewQueueItem` align-items를 `baseline` → `center` 수정.

- **mock 데이터 4페이지로 확장 (프론트 - mockTranslationData.ts)**
  - 기존 10문장 → 32문장으로 확장 (8문장/페이지 × 4페이지).
  - 실제 학술 논문 구조로 작성: Introduction(1-8) / Related Work & Method(9-16) / Experiments(17-24) / Discussion & Conclusion(25-32).
  - 논문 주제: ScholarDot 검색 증강 프레임워크(RAG 기반 학술 문서 이해 시스템)로 설정해 프로젝트 맥락과 일치.

- **읽기 화면 + 사이드바 UI 개선 (프론트 - readList.module.css + ReadList.tsx)**
  - `sourceText` 가독성 개선: `font-weight: 800 → 600`, `line-height: 1.25 → 1.55` (장문 연속 읽기 시 눈 피로 감소).
  - `translatedText`: `line-height: 1.35 → 1.65`, `font-size: 1rem → 0.97rem` (원문/번역 시각적 위계 강화).
  - `.interactiveSentence:hover` 신규 추가: `background-color: rgba(30, 58, 138, 0.05)` (클릭 가능 문장 hover 상태 명확화).
  - `.pageCardSelected` 강화: 테두리만 → 배경 tint(`rgba(30,58,138,0.04)`) + 3px ring shadow 병행.
  - `docUnitWrapper` 클래스 신규 추가: 문장 블록 간 `border-bottom: 1px solid #f1f5f9` 구분선 및 `padding: 20px 0` 적용.
  - 사이드바 하단 도구 패널 구조 개선:
    - 형광펜·검색·복습큐 영역을 `sidebarTools` div로 묶고 `border-top`으로 페이지 썸네일 영역과 구분.
    - `sidebarDivider`(`<hr>`) 로 형광펜/검색/복습큐 섹션 간 시각 구분.
    - `sidebarSectionLabel` ("검색 · 이어읽기") 추가로 섹션 위계 명시.
    - `sidebarResumeButton`: ghost 스타일 → accent 채움 스타일(`#1e3a8a` 배경, 흰 텍스트)로 CTA 강도 강화.

- **검색 이동 기능 추가 (프론트 - ReadList.tsx + readList.module.css)**
  - `searchMatchItems` useMemo: 검색어 + 필터 모드(all/english/korean)를 반영해 매칭된 data 인덱스 목록 생성.
  - `searchMatchIdx` state: 현재 포커스 위치 (`-1` = 미이동).
  - `handleSearchKeyDown`: Enter → 다음 매치, Shift+Enter → 이전 매치, 마지막에서 첫 번째로 순환.
  - 검색어 변경 시 `searchMatchIdx`를 `-1`로 초기화해 타이핑 중 자동 스크롤 방지.
  - `searchMatchIdx` 변경 시 smooth scroll + `setSelectedPageIndex` 동기화 useEffect.
  - `highlightMatches` 함수에 `isActive` 파라미터 추가: 현재 포커스 매치는 주황색(`highlightActive` 클래스)으로, 나머지는 기존 노란색(`highlight`)으로 구분.
  - 검색 카운터 UI: 쿼리 없음→숨김 / 결과 없음→"결과 없음" / 미이동→"N개 — Enter로 이동" / 이동 중→"n / N" 으로 상태별 표시.
  - CSS: `.highlightActive`(주황 `rgba(251,146,60,0.8)` + 주황 border), `.searchCounter`(우측 정렬 소형 텍스트) 추가.

> 본 작업은 형광펜·복습 큐·이어읽기·검색 이동 등 읽기 화면의 핵심 학습 도구를 통합적으로 강화하기 위한 것으로, 문서별 독립 저장·페이지 정렬·검색 순환 이동 등을 구현함으로써 시스템의 학습 보조 기능을 논문 기여점 수준으로 고도화하는 효과를 얻었다.

> 결과: 학습 보조 도구 일체화로 논문 「기능·UX 기여」 설득력 강화.

---

### 2026-03-31

- **메모 툴팁 추가 (프론트 - ReadList.tsx + readList.module.css)**
  - 메모 배지(`memoBadge`)에 `onMouseEnter/Leave` 핸들러 추가 → `tooltipDocUnitId` state로 hover 단락 추적.
  - 메모 내용이 있을 때만 배지 아래에 말풍선 툴팁(`memoTooltip`) 조건부 렌더링.
  - 툴팁: `position: absolute`, `pointer-events: none`, `max-width: 280px`, 화살표(CSS `::before`) 포함.
  - 모바일은 `onMouseEnter`가 발생하지 않아 기존 tap→모달 방식과 충돌이 없다.
  - `memoBadgeWrapper`(relative container) 신규 추가, `memoBadge` hover 상태(`background: #e5e7eb`) 개선.

- **하이라이트 hover/active 상태 개선 (프론트 - readList.module.css)**
  - `.interactiveSentence:active` 추가: `rgba(30, 58, 138, 0.1)` (클릭 눌림 피드백).
  - `.highlightedSentence` 클래스 신규 추가: 하이라이트된 `<p>` 태그에 조건부 적용.
    - `:hover` → `box-shadow: inset 0 0 0 2px rgba(30,58,138,0.22)` (inline backgroundColor와 충돌 없음).
    - `:active` → `filter: brightness(0.93)` + 더 진한 inset shadow.
  - `.hasSavedHighlight:hover` 추가: 단락 wrapper 호버 시 배경/보더 강도 상승.

- **메모 로컬 저장 기능 추가 (프론트 - ReadList.tsx)**
  - `localMemoMap: Record<number, string[]>` state 추가, localStorage 키 `${namespace}:${documentId}:memos`로 영속.
  - `handleSubmitMemo` 개선: auth 가드 제거 → 로컬 저장 즉시 실행 후 API는 auth 있을 때만 동기화.
  - 배지 렌더링: 백엔드 메모 없으면 `localMemoMap`으로 fallback → 비로그인 상태에서도 📝 배지 즉시 표시.
  - 로컬 메모(id < 0) 클릭 시 `noteId: undefined`로 모달 열어 다음 저장 시 API 생성 재시도.

- **메모 팝업 버그 수정 (프론트 - ReadList.tsx)**
  - `handleSaveMemo`: `!documentId || !accessToken` 가드가 모달 열기 전에 차단 → `docUnitId == null`만 확인하도록 수정.
  - `handleSaveHighlight`: API 전용 로직 → 로컬 `highlightMap` 먼저 업데이트 후 API 옵션 호출로 변경. `sourceText.includes(text)`로 EN/KO lang 자동 판별.

- **하이라이트 기본 색상 변경 (프론트 - ReadList.tsx + readList.module.css)**
  - yellow(`#fff59d` / `rgba(250,204,21,0.35)`) → 연한 파랑(`#93c5fd` / `rgba(147,197,253,0.45)`)으로 교체.
  - 색상 picker 툴팁 "노랑" → "파랑" 변경.
  - `.hasSavedHighlight` 배경도 노란 계열 → 파란 계열(`rgba(147,197,253,0.1)`)로 통일.

- **복습 큐 스크롤 제한 (프론트 - readList.module.css)**
  - `.reviewQueueList`에 `max-height: 114px`, `overflow-y: auto` 추가.
  - 3개 항목까지는 전체 표시, 4개 이상부터 스크롤바 노출 → 사이드바 상단 페이지 썸네일 영역 가림 방지.

- **사이드바 페이지 더블클릭 → 원본 PDF 뷰어 모달 (프론트 - ReadList.tsx + readList.module.css)**
  - 페이지 카드 버튼에 `onDoubleClick` 핸들러 추가.
  - `pdfDataUrl` ref: 컴포넌트 마운트 시 `sessionStorage.getItem("pdfFileData")` 로 base64 PDF 데이터 참조.
  - PDF 데이터가 있을 경우 `pdfModal` state(`{ pageNum }`)를 열어 모달 표시; 없으면 무동작.
  - 모달 내 `<iframe>`에 `${pdfDataUrl}#page=${pageNum}` 형태로 해당 페이지 직접 이동.
  - `pdfModalOverlay` / `pdfModal` / `pdfModalHeader` / `pdfModalFrame` CSS 신규 추가 (`width: min(90vw, 860px)`, `height: min(90vh, 680px)`).
  - 오버레이 클릭 또는 `×` 버튼으로 닫기.

> 본 작업은 메모·하이라이트 인터랙션의 미완성 부분을 보완하고 비로그인 사용성을 확대하기 위한 것으로, 툴팁·hover 피드백·로컬 저장 우선 전략을 도입함으로써 인증 여부와 무관하게 핵심 기능을 즉시 사용할 수 있는 경험을 제공하는 효과를 얻었다.

> 결과: 비로그인·로그인 모두에서 즉시 쓸 수 있는 읽기 보조 UX로 접근성·완성도 향상.

---

### 2026-04-01

- **PDF 업로드 Railway 환경 대응 (백엔드 - ObjectStorageClientConfig.java)**
  - 로컬 스토리지 fallback 경로 우선순위를 `UPLOAD_DIR` → `LOCAL_STORAGE_ROOT` → `./uploads` 순으로 변경.
  - `UPLOAD_DIR` 환경변수로 Railway Volume 마운트 경로(예: `/app/uploads`) 지정할 수 있다.
  - 기본값을 기존 `storage/local` → `./uploads`로 변경하여 로컬 개발 환경과 일치.
  - AWS 자격증명이 없을 때만 로컬 폴더 사용하는 기존 fallback 로직은 유지.

- **원본 PDF 다운로드 API 추가 (백엔드 - DocumentController.java)**
  - `GET /documents/{documentId}/file` 엔드포인트 신규 추가.
  - `?inline=true`(기본): `Content-Disposition: inline` → 브라우저에서 PDF 바로 열기.
  - `?inline=false`: `Content-Disposition: attachment` → 파일 다운로드.
  - 기존 `DocumentDownloadService`를 재사용해 스토리지(LOCAL/S3/NCLOUD) 무관하게 동작.
  - `InputStreamResource`로 스트리밍 응답, `Content-Type: application/pdf` 설정.

- **파일 메타데이터 스키마 확장 (백엔드 - DocumentFile.java / DocumentFileService.java)**
  - 파일 엔티티 컬럼을 운영 요구사항에 맞게 확장: `original_name`, `stored_name`, `file_path`, `uploaded_at`.
  - 업로드 시 원본 파일명과 저장 파일명을 분리 저장하도록 변경.
  - 저장 파일명은 UUID 기반으로 생성해 중복 업로드 충돌을 방지.
  - 기존 응답/서비스 호환을 위해 `getOriginalFilename()`, `getStoragePath()` 호환 getter 유지.

- **파일 ID 기반 다운로드 API 추가 (백엔드 - DocumentController.java / DocumentDownloadService.java)**
  - `GET /documents/files/{fileId}` 신규 추가.
  - fileId 기준으로 DB 메타데이터를 조회한 뒤 PDF를 반환.
  - `inline/attachment`를 모두 지원하고 UTF-8 파일명(`filename*`)으로 내려주도록 처리.

- **배포 환경 변수 정리 (Vercel + Railway)**
  - Vercel 변수(`NEXT_PUBLIC_API_URL`, `NEXT_PUBLIC_BASE_URL`, OAuth redirect URI들)와 Railway 변수(`FRONTEND_BASE_URL`, `SPRING_DATASOURCE_*`, `KAKAO_*`, `JWT_SECRET`, `UPLOAD_DIR`)를 실서비스 도메인 기준으로 정리.
  - 운영 도메인 기준: 프론트 `https://scholardot.vercel.app`, 백엔드 `https://scholardot-production.up.railway.app`.
  - Kakao Redirect URI는 프론트가 아니라 백엔드 콜백(`.../login/oauth2/code/kakao`)으로 맞추는 규칙을 확정.

- **카카오 로그인 운영 점검**
  - 구조 점검 결과: 카카오 로그인은 프론트 버튼이 백엔드 OAuth 엔드포인트로 이동하는 방식이므로 백엔드 공개 HTTPS 배포가 필수.
  - CORS/리다이렉트 기준이 `scholardot.frontend.base-url` 단일 값이므로, 운영 시 `FRONTEND_BASE_URL=https://scholardot.vercel.app`로 고정.

- **Vercel 빌드 경고 수정 (`ReferenceError: location is not defined`)**
  - 원인: `Layout.tsx` 렌더 단계에서 `toast.error`/`router.push`를 즉시 호출해 SSR/SSG 중 브라우저 전역 참조가 발생.
  - 조치: 인증 리다이렉트 로직을 `useEffect`로 이동하고 중복 토스트를 ref로 제어.

- **SecurityConfig permitAll 범위 확장 (백엔드 - SecurityConfig.java)** _(2026-04-02)_
  - 증상: `https://scholardot.vercel.app/newdocument`에서 PDF 업로드 시 302 리다이렉트 + CORS 에러 발생.
  - 원인 분석: `SecurityConfig`의 `requestMatchers`에 `/documents`만 허용되어 있어, `/documents/`(슬래시 후행), `/documents/{id}` 등 하위 경로는 `anyRequest().authenticated()`에 걸려 인증 없이 접근 불가.
  - `JwtAuthFilter`는 토큰이 없으면 예외를 무시하고 통과(`catch ignored`)하는 구조라 필터 자체는 문제 없었고, matcher 범위가 좁은 것이 실제 원인.
  - 조치: `/documents/**`를 permitAll 목록에 추가.
  - 관련 파일: `backend/app/scholardot/src/main/java/swyp/scholardot/common/SecurityConfig.java`
  - 결과: 로컬 `pnpm build` 재검증에서 `location is not defined` 경고 없이 빌드 완료.

> 본 작업은 Railway 배포 환경에서의 파일 저장 경로 문제와 원본 PDF 접근 불가 문제를 해소하기 위한 것으로, 스토리지 fallback 경로 재설계·PDF 스트리밍 API 추가·Security permitAll 확장을 통해 운영 환경에서 파일 업로드·다운로드가 안정적으로 동작하는 기반을 마련하는 효과를 얻었다.

> 결과: 운영 환경에서 PDF 업·다운로드·빌드 안정화로 핵심 파이프라인 시연할 수 있다.

---

### 2026-04-02 (프론트 마이페이지 UI 완성도 고도화 + 카카오 로그인 운영 점검)

- **내 계정 페이지 카드형 리디자인 (프론트 - `app/mypage/account/page.tsx`, `account.module.css`)**
  - 로직 변경 없이 정보 구조를 카드 중심으로 재배치: 프로필 요약 카드 + 계정 정보 카드 + 위험 영역 카드.
  - 입력폼 느낌을 줄이고 읽기 전용 정보(이름/이메일/소셜 로그인)를 명확한 hierarchy로 정리.
  - 로그아웃 CTA는 상단 프로필 카드 우측 액션으로, 회원 탈퇴는 하단 위험 카드로 분리해 의도 전달 강화.
  - spacing/타이포/보더/그림자를 조정해 “기능 화면”에서 “서비스 수준 대시보드 UI” 톤으로 개선.

- **내 계정 미세 UI 개선 (프론트)**
  - 프로필 카드에 보조 정보 한 줄(`구글/카카오 로그인 · 최근 활동 없음`)을 추가해 정보 밀도 강화.
  - 계정 정보 row 경계선을 연하게 조정해 테이블 느낌을 줄이고 카드형 정보 블록 느낌을 강화.
  - 위험 영역 버튼의 danger 강조(hover/보더/텍스트)를 강화.
  - 사이드바 active 상태를 좌측 accent border + 배경 대비 강화 방식으로 개선.

- **내 문서함 empty state 개선 (프론트 - `app/mypage/mydocument/page.tsx`, `document.module.css`)**
  - empty 화면을 카드형 구조로 재구성: 아이콘 + 제목 + 설명 + 대표 CTA 1개.
  - CTA 문구를 학습 맥락으로 변경(`첫 논문 업로드하기`)하고 버튼 강조(hover/그림자) 강화.
  - “최근 읽은 문서” 영역을 “최근 학습한 문서” 톤으로 정리하고, empty 상태도 별도 카드(아이콘+보조문구)로 구성.
  - 카드 간격/패딩/정렬을 미세 조정해 대시보드 밀도와 가독성을 균형 있게 개선.

- **회원 탈퇴 모달 UI 고도화 (프론트 - `app/components/modal/DeleteUserModal.tsx`, `DeleteUserModal.module.css`)**
  - 제목 왼쪽 경고 아이콘 추가 및 타이틀 강조.
  - 위험 안내 문구를 2문장 구조로 분리해 가독성과 경고 메시지 전달력 강화.
  - 체크박스를 배경 영역으로 감싸고 문구를 `위 내용을 이해했으며 탈퇴에 동의합니다`로 명확화.
  - 탈퇴 사유 라벨/간격 정리(`탈퇴 이유를 선택해주세요 (선택사항)`), 버튼 영역을 취소(outline) / 회원 탈퇴(danger) 2축으로 개선.
  - 접근성 보강: 드롭다운 트리거 keyboard(Enter/Space) 대응 및 aria 라벨 추가.

- **카카오 로그인 운영 오류 단계별 점검**
  - KOE101/KOE205/KOE006 오류를 각각 앱 설정/동의항목/Redirect URI 불일치로 분리해 원인 추적.
  - 운영 도메인 기준으로 Kakao 콘솔 설정 규칙 확정:
    - 플랫폼: `https://scholardot.vercel.app`, `https://scholardot-production.up.railway.app`
    - Redirect URI: `https://scholardot-production.up.railway.app/login/oauth2/code/kakao`
  - 로그인 완료 후 구 도메인(`paperdot`)으로 이동하는 증상은 BE의 `FRONTEND_BASE_URL` 적용 상태 점검 필요로 정리.

> 본 작업은 마이페이지 UI의 완성도를 서비스 수준으로 끌어올리고 카카오 OAuth 운영 오류 원인을 체계적으로 분류하기 위한 것으로, 카드형 레이아웃·위험 영역 분리·접근성 개선을 적용함으로써 사용자 신뢰도 및 운영 안정성을 높이는 효과를 얻었다.

> 결과: 대시보드급 마이페이지 UI·OAuth 진단 체계로 서비스 신뢰도·운영 대응력 향상.

---

### 2026-04-02 (PDF 업로드 오류 근본 원인 해결)

- **문제 요약**
  - `POST /documents` 요청이 302 → 무한루프 → 500으로 순차적으로 변하며 업로드가 계속 실패.
  - 총 8회의 수정 시도 끝에 3가지 독립적인 근본 원인을 모두 해소했다.

- **원인 1: Spring Security form login 미비활성화 (302 리다이렉트 루프)**
  - 증상: `POST /documents` → 302 → `/login` → 302 → `/login` 무한루프.
  - 원인: `formLogin()`을 명시적으로 비활성화하지 않아 Spring Security 내부 필터가 특정 조건에서 `/login`으로 302 redirect 발생.
  - 조치: `SecurityConfig`에 `.formLogin(form -> form.disable())`, `.httpBasic(basic -> basic.disable())` 추가. `authenticationEntryPoint`를 `/documents`, `/api/**`, `/auth/**` 전체에 대해 redirect 대신 401 반환으로 변경.
  - 관련 파일: `backend/.../common/SecurityConfig.java`

- **원인 2: 프론트 ownerId null 전송 (레이스 컨디션)**
  - 증상: 302 해소 후 400 또는 500 간헐 발생.
  - 원인: `IsLogin` 컴포넌트의 `/auth/token` → `/users/me` 비동기 호출 완료 전에 업로드 `useEffect`가 실행되어 `userInfo?.userId`가 `undefined` → formData에 `"undefined"` 문자열 전송.
  - 조치 (프론트): `accessToken`이 없으면 업로드 시도 차단, `ownerId` 폼 데이터 제거.
  - 조치 (백엔드): `DocumentController`에서 `ownerId`를 프론트 폼이 아닌 JWT 토큰(`SecurityContextHolder`)에서 직접 추출.
  - 관련 파일: `frontend/.../NewDocument.tsx`, `backend/.../DocumentController.java`

- **원인 3: DB 컬럼명 불일치 (500 Internal Server Error)**
  - 증상: 302 해소 후 `DataIntegrityViolationException` 500 에러.
  - 원인: `DocumentFile` 엔티티 리팩토링 과정에서 컬럼명이 변경됐으나 Railway DB는 최초 배포 스키마 유지. `ddl-auto: update`는 컬럼명 변경을 인식 못하고 구 컬럼을 NOT NULL로 유지한 채 신규 컬럼만 추가.
  - 불일치 목록:
    - `original_name` (엔티티) ↔ `original_filename` (DB 실제) → 코드 수정
    - `file_path` (엔티티) ↔ `storage_path` (DB 실제) → 코드 수정
    - 잔존 NOT NULL 컬럼(`original_name`, `file_path`) → Railway Postgres Query에서 직접 DROP
  - 조치 (코드): `@Column(name = "file_path")` → `@Column(name = "storage_path")`, `stored_name` nullable 처리.
  - 조치 (DB): `ALTER TABLE document_files DROP COLUMN IF EXISTS file_path;` 등 직접 실행.
  - 관련 파일: `backend/.../document/domain/DocumentFile.java`

- **기타 개선 (백엔드)**
  - `DocumentFileService`: `catch (IOException | RuntimeException e)` — AWS SDK v2 `SdkException`(unchecked) 미처리 500 방지.
  - `DocumentExceptionHandler`: 범용 `Exception` 핸들러 추가 및 `log.error`로 Railway 로그에 상세 원인 출력.
  - `ObjectStorageClientConfig`: `AWS_*` 없을 시 `NCP_*` fallback 추가, 기본 경로 `./uploads` → `/tmp/uploads` (Railway read-only 파일시스템 대응).

- **결과**
  - PDF 업로드 → 번역 파이프라인 정상 동작 확인 (201 Created → 번역 완료).
  - 논문 구현 챕터 재료: Spring Security 필터 체인 구조, Hibernate `ddl-auto: update` 한계, JWT 기반 인증 흐름을 실제 트러블슈팅 사례로 정리할 수 있다.

> 본 작업은 운영 배포 환경에서 PDF 업로드가 연속으로 실패하던 복합 원인을 진단하고 제거하기 위한 것으로, Spring Security 필터 체인 재설계·프론트 레이스 컨디션 수정·DB 컬럼 불일치 직접 수정을 통해 핵심 기능의 안정적 동작을 확보하는 효과를 얻었다. 각 원인의 계층(보안·프론트·DB)이 명확히 분리되어 논문 "구현" 챕터의 트러블슈팅 사례로 직접 활용 가능하다.

> 결과: 다층 근본 원인 제거로 PDF 업로드·번역 파이프라인 안정화 및 논문용 트러블슈팅 사례 확보.

---

### 2026-04-03 (ScholarDot 문서함: 사이드바 + PDF 뷰어 UI 구현)

- **구현 목표 (UI 중심, 빠른 시연용)**
  - ScholarDot 문서함 페이지를 좌측 문서 사이드바 + 우측 PDF 뷰어 2단 구조로 재구성.
  - 기능 로직은 최소화하고, 클릭 즉시 문서가 표시되는 시연 가능한 흐름에 집중.

- **전체 레이아웃 구성 (flex 분할)**
  - 상위 컨테이너를 `display: flex`로 구성해 좌우 영역을 분할.
  - 좌측 사이드바는 고정 폭(`~250px`)으로 고정.
  - 우측 메인 뷰어는 `flex: 1`로 남은 영역 전체를 사용하도록 설정.
  - 기존 ScholarDot 카드 톤(보더/라운드/배경)을 유지해 대시보드 맥락과 일관성 확보.

- **사이드바 UI**
  - 문서 리스트를 세로 카드형으로 표시.
  - 문서 클릭 시 `selectedDocument` 상태를 갱신하고 선택 항목을 즉시 강조.
  - 선택 상태는 배경색 tint + 보더(또는 좌측 accent bar)로 구분해 현재 문서를 명확히 인지 가능하게 처리.

- **메인 PDF 영역 UI**
  - 선택된 문서가 있으면 `<iframe>`으로 PDF를 우측 영역에 바로 렌더링.
  - iframe 크기는 `width: 100%`, `height: 100%`로 고정해 뷰어 영역을 꽉 채우도록 구성.
  - 카드형 컨테이너 내부에서 overflow/여백을 정리해 깔끔한 읽기 화면 유지.

- **빈 상태 처리**
  - 선택된 문서가 없을 때는 우측 영역 중앙에 `문서를 선택해주세요` 안내 문구를 표시.
  - 초기 진입 시 사용자 행동 유도를 위한 단순한 empty state로 구성.

- **결과**
  - 문서함에서 좌측 항목 클릭 시 우측 PDF가 즉시 표시되는 구조를 완성.
  - 과도한 인터랙션 없이도 완성도 있는 ScholarDot 스타일 UI 데모가 가능한 상태로 정리.

> 본 작업은 내 문서함 페이지를 단순 목록에서 즉시 열람 가능한 2단 인터페이스로 전환하기 위한 것으로, blob URL 인증 방식과 문서 삭제 플로우를 구현함으로써 학습 흐름을 끊지 않고 문서를 탐색·관리할 수 있는 UX를 완성하는 효과를 얻었다.

> 결과: 문서함 2단 UI로 즉시 열람·탐색 흐름 시연 가능(이후 blob·삭제 연동으로 운영 수준 완성).

---

### 2026-04-03 — ScholarDot MVP 구현 완료 🎓

> **2025년 말부터 진행한 설계·구현 과정을 거쳐 핵심 기능을 모두 구현한 MVP를 완성하였다.**
> 이후에는 성능 개선, 사용자 평가, 논문 작성 및 유지보수를 중심으로 프로젝트를 고도화한다.

---

#### 오늘 마지막으로 완료한 작업

- **읽기 화면 사이드바 PDF 썸네일 표시 수정 (프론트 - ReadList.tsx)**
  - `showPdfThumbnails` 조건에서 `pageLayout.kind === "pdf"` 의존을 제거.
  - 기존 조건: `pdfDataUrl.current && pageLayout.kind === "pdf"` → 백엔드가 `sourcePage`를 미반환하면 thumbnails 미표시.
  - 변경 조건: `Boolean(pdfDataUrl.current)` → PDF 데이터가 있으면 무조건 실제 PDF 페이지 이미지를 사이드바에 렌더링.
  - 썸네일 클릭 시 해당 PDF 페이지의 첫 번째 문장으로 smooth scroll 이동하는 기존 `scrollToPage` 로직은 그대로 유지.

- **문서함 PDF 즉시 표시 구조 완성 (프론트 - mydocument/page.tsx)**
  - 기존: `<iframe src="${API_BASE_URL}/documents/${id}/file">` 방식 → Bearer 토큰 전송 불가로 인증 실패, PDF 미표시.
  - 변경: `fetch(url, { Authorization: Bearer ... })` → `res.blob()` → `URL.createObjectURL()` → blob URL을 iframe src에 주입하는 방식으로 전환.
  - `key={selectedDocumentId}` 추가로 문서 전환 시 iframe 강제 재마운트.
  - "PDF 불러오는 중..." 로딩 메시지 및 실패 fallback 메시지 추가.

- **문서 삭제 기능 추가 (프론트 + 백엔드 - mydocument/page.tsx, api/document.ts)**
  - `DELETE /api/v1/documents/{documentId}` API 함수(`deleteDocument`) 추가.
  - 사이드바 문서 항목 hover 시 `×` 삭제 버튼 표시 (평소 hidden → hover opacity 전환).
  - 삭제 클릭 → 확인 모달(문서명 포함) → 진행 중 disabled → API 호출 → 목록에서 즉시 제거.
  - 삭제된 문서가 현재 선택된 문서였을 경우 자동으로 첫 번째 문서로 포커스 전환.

- **홈 화면 Demo 섹션 YouTube 영상 삽입 (프론트 - page.tsx)**
  - Demo 섹션의 스크린샷 이미지를 YouTube embed iframe(`https://www.youtube.com/embed/IUXhopCkhoM`, 공유 링크: `https://youtu.be/IUXhopCkhoM`)으로 교체.
  - 기존 `aspect-ratio: 16/9` 컨테이너를 그대로 활용, `.demoYoutubeFrame { position: absolute; inset: 0; width: 100%; height: 100% }` 적용으로 카드 골격 유지.
  - macOS 스타일 상단 dot bar, 다크 카드 배경 등 기존 Demo 카드 디자인 그대로 유지.

- **"어떻게 동작하나요?" 모달 이미지 교체 (프론트 - page.tsx)**
  - Hero 섹션 "어떻게 동작하나요?" 버튼 클릭 시 열리는 모달 이미지를 `demo-screenshot2.png` → `howtouse.webp`로 교체.

---

#### 전체 프로젝트 완성 회고

(아래 「## 핵심 기능」 블록의 **문서 구조 분석·복잡도 점수·번역·렌더링**은 본 마일스톤 이후 2026-04-09~10에 확장되었다.)

| 구분 | 내용 |
|------|------|
| **프로젝트명** | ScholarDot — 영어 학술 논문 문장 단위 한·영 병렬 읽기 웹 시스템 |
| **기간** | 2025년 말 ~ 2026년 4월 3일 |
| **기술 스택** | Next.js 15 (App Router) · Spring Boot 3 · PostgreSQL · OpenAI · Railway · Vercel |
| **배포 URL** | 프론트: `https://scholardot.vercel.app` · 백엔드: `https://scholardot-production.up.railway.app` |

**구현 완료 핵심 기능:**

1. **PDF 업로드 → 문장 단위 자동 번역 파이프라인** — 업로드된 PDF를 백엔드에서 파싱하고, 문장 단위로 분리 후 OpenAI API를 통해 한국어 번역 결과를 DB에 저장. SSE/폴링으로 진행 상황을 프론트에 실시간 전달.

2. **문장 단위 한·영 병렬 읽기 화면** — 원문(영어)과 번역(한국어)을 문장 단위로 나란히 배치. PDF 사이드바에서 실제 PDF 페이지 이미지 썸네일 표시 및 클릭 시 해당 페이지 첫 문장으로 즉시 이동.

3. **형광펜 3색 하이라이트 + 메모 시스템** — 문장 클릭으로 파랑/초록/분홍 3색 하이라이트 토글. 텍스트 선택 후 팝오버로 하이라이트/메모 저장. localStorage 즉시 반영 + 백엔드 API 비동기 영속화 이중 저장.

4. **복습 큐 + 검색 이동** — 하이라이트된 문장을 페이지 순서로 모아 복습 큐 표시. 검색어 입력 후 Enter/Shift+Enter로 매치 간 순환 이동.

5. **이어 읽기** — 3초마다 현재 페이지·스크롤 위치 자동저장, "마지막 위치 이어 읽기" 버튼으로 복원.

6. **내 문서함** — 업로드한 문서 목록 좌측 사이드바 + 선택 문서 PDF 우측 즉시 표시(blob URL 인증 방식). 문서 삭제(확인 모달 포함).

7. **카카오/구글 OAuth 소셜 로그인** — Spring Security OAuth2 Client + JWT 기반 인증. 프론트·백엔드 분리 배포 환경에서의 Redirect URI 설정 완료.

8. **프로덕션 풀스택 배포** — Vercel(프론트) + Railway(백엔드 + PostgreSQL) 운영 환경 구성. 환경 변수 분리, CORS·Security 설정, 스토리지 fallback(S3/로컬) 처리.

**논문 기여점 요약 (논문 "구현" 챕터 재료):**
- PDF 텍스트 추출 → 문장 경계 탐지 → 번역 → DB 저장의 4단계 파이프라인 설계
- 비동기 번역 진행률 전달(폴링 방식)과 사용자 피드백 UX
- 문장 단위 병렬 읽기 인터페이스 설계 (원문/번역 시각적 계층 분리)
- 하이라이트·메모의 로컬 우선 저장 + API 비동기 동기화 이중 전략
- Spring Security 필터 체인 트러블슈팅 (form login 비활성화, JWT entryPoint 분리)
- Hibernate `ddl-auto: update` 한계와 DB 마이그레이션 직접 대응 사례

---

> 본 프로젝트는 1인 개발·풀스택·졸업논문을 동시에 완성하는 도전이었다.  
> 설계 단계의 문서화부터 운영 배포까지 전 과정을 직접 경험하며,  
> 실제 서비스 수준의 트러블슈팅과 UX 완성도를 모두 다루었다.

> 결과: 설계·구현·배포 전 주기를 1인 풀스택으로 완주하여 졸업논문 실증·시연 범위 확보.

---

### 2026-04-03 (학술 논문 전용 번역 함수 구현 — 백엔드)

- **`AcademicTranslationItem` DTO 추가 (백엔드 - `OpenAiTranslationDto.java`)**
  - 기존 `TranslationPair(source, translated)` 구조와 별개로, 학술 번역 전용 레코드 `AcademicTranslationItem(int id, String original, String translated)` 추가.
  - 응답 JSON 형식을 `[{"id": 1, "original": "...", "translated": "..."}]` 로 명시해 원문·번역 문장 간 순서 매핑을 id 필드로 보장.

- **`translateAcademic()` 메서드 구현 (백엔드 - `OpenAiTranslator.java`)**
  - 입력 텍스트를 그대로 user 메시지로 주입하고, system 프롬프트에 번역 규칙(문장 경계 유지, 병합·분리 금지, 1:1 대응)을 명시.
  - `response_format: json_object` 모드를 활성화해 OpenAI가 반드시 JSON을 반환하도록 강제.
  - 응답은 `{"translations": [...]}` 래퍼 구조로 수신하며, `parseAcademicTranslationResponse`에서 `translations` 키를 추출해 `List<AcademicTranslationItem>`으로 역직렬화.

- **외부 API 불안정성 대응: 재시도 로직 (백엔드 - `OpenAiTranslator.java`)**
  - 단일 API 호출을 `callOpenAiForAcademic()`으로 분리하고, `translateAcademic()`이 최대 `ACADEMIC_MAX_ATTEMPTS = 3`회까지 재시도하는 루프를 구성.
  - 파싱 오류(`TranslationException`)와 문장 수 불일치(`TranslationSizeMismatchException`) 모두 재시도 대상으로 처리.
  - 3회 모두 실패 시 마지막 예외 타입을 보존해 throw — 상위 호출자에서 원인 구분이 가능하도록 설계.

- **번역 결과 신뢰성 검증: 문장 수 검증 (백엔드 - `OpenAiTranslator.java`)**
  - `countSentences(String text)`: `.?!` 뒤 공백 기준 정규식(`(?<=[.?!])\\s+`)으로 입력 문장 수를 산출.
  - 매 시도 후 `items.size() != expectedCount`이면 경고 로그(`log.warn`) 출력 후 재시도 — GPT 응답이 규칙을 깨고 문장을 병합·분리한 경우를 탐지.
  - 불일치 시 기존 `TranslationSizeMismatchException`을 재사용해 예외 체계 일관성 유지.
  - → 논문 "구현" 챕터 재료: 외부 LLM 응답의 신뢰성을 코드 레벨 검증으로 확보하는 전략, 재시도를 통한 가용성 확보 전략.

- **관련 파일**
  - `backend/.../translator/dto/OpenAiTranslationDto.java`
  - `backend/.../translator/OpenAiTranslator.java`

> 본 작업은 학술 논문 번역 결과의 문장 경계 무결성을 보장하고 외부 API 불안정성에 대응하기 위한 것으로, 전용 프롬프트 설계·재시도 로직·문장 수 검증을 계층적으로 구성함으로써 신뢰 가능한 문장 단위 번역 결과를 안정적으로 확보하는 효과를 얻었다.

> 결과: LLM 응답 검증·재시도로 문장 단위 번역 파이프라인 신뢰성·가용성 확보.

---

### 2026-04-04 (읽기·문서함 UX 고도화, 세션 복원, 논문용 라이브러리 UI)

- **읽기 진행 표시·이어 읽기 정확도 (프론트 — `ReadHeader.tsx`, `readHeader.module.css`, `ReadList.tsx`, `lib/localStorage.ts`)**
  - `ReadingProgress`에 `scrollFraction`, `lastDataIndex` 추가, `documentId` 기준 키(`readingProgress-doc:{id}`)와 파일명 키 병행 저장으로 문서별 복원 일관성 강화.
  - 헤더에 **스크롤 기반 진행률 바**와 **「문장 n / 전체」** 라벨 표시.
  - 복원 전 초기 `detect()`가 진행도를 0으로 덮어쓰던 레이스를 `scrollPersistReadyRef`로 차단.
  - `lastDataIndex` 우선·`scrollTop` 보조로 마지막 읽던 문장 블록에 스크롤 정렬.

- **내 문서함 → 읽기 화면 연동 (프론트 — `mypage/mydocument/page.tsx`, `components/button/Button.tsx`)**
  - `prepareReadSession`: 번역 쌍 API 로드, `sessionStorage`/`localStorage` 동기화, PDF `fetch` → Data URL로 `pdfFileData` 주입 후 `/read` 이동.
  - 「이어서 보기」·문서 **더블클릭**에 동일 경로 적용.
  - `ReadList`에서 `pdfFileData`가 없을 때 `documentId`+토큰으로 PDF를 다시 받아 **사이드바 썸네일**이 이어 읽기 후에도 표시되도록 했다.
  - 공용 `Button`에 `disabled` prop 타입 추가(빌드 오류 해소).

- **문서 목록 정렬 (프론트 — `mydocument/page.tsx`)**
  - `getReadingProgress`의 `updatedAt` 내림차순, 없으면 `lastTranslatedAt`으로 정렬.
  - `/mypage/mydocument` 재진입 시 `pathname` effect로 로컬 진행 시각 반영 재정렬.

- **새로고침 후 로그인·데모 세션 (프론트 — `lib/authSession.ts`, `AuthBootstrap.tsx`, `Layout.tsx`, `IsLogin.tsx`, `HeaderModal.tsx`, `login/page.tsx`, `account/page.tsx`, `useLogin.ts`, `ReadList.tsx`)**
  - `/read`에 Header가 없어 토큰 복원이 안 되던 문제를 **Layout 전역 `AuthBootstrap`**(`POST /auth/token` → `/users/me`)으로 해결; `authHydrated`까지 된 뒤 보호 라우트 리다이렉트.
  - 데모 모드: `localStorage` 플래그·프로필 저장, 체험 진입 시 실제 문서용 `documentId`/`translationPairs` 등 제거 → **`sample_test.pdf`·목 데이터 고정**.
  - 실제 로그인 시 `clearDemoSession`, 로그아웃 시 데모 플래그 정리.

- **문서 라이브러리 UI (읽기 연속성·발견성 중심) (프론트 — `useDocumentLibrary.ts`, `DocumentLibraryCard.tsx`, `DocumentPdfModal.tsx`, `mydocument/page.tsx`, CSS 모듈)**
  - 사이드바+단일 iframe 구조를 **반응형 카드 그리드**(대략 3~4열)로 전환.
  - 카드: pdf.js **1페이지 썸네일**(IntersectionObserver 지연 로드), 제목, 진행률, 상대 시각 문구, 「원본 PDF」버튼, 삭제.
  - **카드 클릭(지연 단일 클릭)**: 마지막 읽기 위치로 번역 읽기 진입; **더블클릭·원본 버튼**: 전체 PDF 모달(`Esc`/오버레이 닫기).
  - Zustand로 PDF data URL 캐시·모달 상태 관리.
  - 상단 「이어 읽기」는 `documents[0]`·히어로 썸네일과 일치.

- **메모: 빈 내용 저장 시 삭제 (프론트 — `ReadList.tsx`)**
  - 메모 수정 후 내용을 모두 지우고 저장하면 `updateNote(null)` 대신 **`deleteNote`**로 노트 삭제(의미상 “메모 제거”와 일치).

> 본 작업은 학술 PDF 읽기 서비스에서 **읽기 연속성**(진행도·복원·문서함→읽기)·**발견성**(썸네일·카드 그리드)·**세션 신뢰성**(새로고침·데모 분리)을 동시에 강화하기 위한 것으로, 로컬·API·UI 계층을 맞추고 논문 「구현」「UX 평가」 챕터에서 기능적 기여와 사용자 흐름을 설명할 수 있는 근거를 확보하는 효과를 얻었다.

> 결과: 읽기 연속성·문서 발견성·세션 복원을 동시에 강화해 UX 평가·시연 근거 확보.

---

### 2026-04-09 (읽기 화면 수식 렌더링 — KaTeX + mock 테스트 문장)

- **문제**
  - 문장 단위 본문(`sourceText` / `translatedText`)이 `<p>{텍스트}</p>`로만 출력되어 LaTeX 구간이 일반 문자열처럼 보인다.
  - PDF 추출 결과가 이미 유니코드·기호로만 남은 경우(백슬래시·구분자 손실)는 표시 계층만으로는 복구 불가.

- **원인 정리**
  - **프론트**: 수식 전용 렌더러 부재로 `$...$` 등이 브라우저에서 해석되지 않는다.
  - **백엔드**: `DocUnit.sourceText`는 문자열로 저장·JSON 직렬화되며, API가 LaTeX를 의도적으로 제거하는 계층은 없다(단, **추출 파이프라인**에서 수식이 깨지면 DB에도 깨진 문자열만 저장된다).

- **구현 (최소 침습, 프론트 전용)**
  - 의존성: `katex` (`frontend/package.json`).
  - `frontend/app/components/read/mathSegments.ts`: 본문을 텍스트 / 수식 세그먼트로 분리. 지원 구분자 — 인라인 `$...$`, `\(...\)`, 디스플레이 `$$...$$`, `\[...\]`.
  - `frontend/app/components/read/MixedTextWithMath.tsx`: 세그먼트별로 `katex.renderToString`(`throwOnError: false`), `katex/dist/katex.min.css` 로드. 검색 하이라이트는 **텍스트 세그먼트에만** 적용(수식 내부는 미적용).
  - `frontend/app/components/read/readList/ReadList.tsx`: 원문·번역·사이드바 텍스트 미리보기에서 기존 문자열 출력을 `MixedTextWithMath`로 교체. 기존 `highlightMatches` 로직은 동일 동작을 컴포넌트 내부로 이전.

- **mock 데이터로 로그인 전·로컬 테스트**
  - `frontend/app/data/mockTranslationData.ts`: 앞쪽 일부 문장을 Krylov 기·overlap·장시간 평균 등 **인라인·디스플레이 수식 예시**로 교체.
  - **마지막에 `docUnitId: 33` 추가**: 이차방정식 근의 공식·정규화 브라켓(`\langle \psi \| \psi \rangle`) 등 `[Sample math]` / `[수식 샘플]` 라벨과 함께 한·영 병렬로 넣어, 로그인 없이 `/read` 진입 시 스크롤 끝에서 KaTeX 동작을 바로 확인할 수 있다.
  - 주석에 mock 분량 설명 보강(4페이지+α, 마지막 수식 테스트 문장 1개).

- **한계(논문 「한계·향후 과제」 재료)**
  - 구분자 없이 이미 깨진 텍스트(`NH−1∑` 형태)는 자동 복원하지 않는다.
  - 통화 등 일반 `$`와 충돌 가능(드물면 수동 이스케이프·규칙 보강 필요).
  - 복잡한 비표준 LaTeX는 KaTeX 미지원 시 일부만 표시될 수 있다.

> 본 작업은 학술 병렬 읽기 UI에서 **수식 가독성**을 확보하기 위한 것으로, 기존 문장 단위 구조·API·스토리지를 유지한 채 표시 계층에 KaTeX를 끼워 넣고, mock 마지막 문장으로 로그인 전에도 재현 가능한 검증 경로를 제공하는 효과를 얻었다.

> 결과: 수식 렌더링(KaTeX) 도입으로 학술 본문 가독성 향상 및 로그인 전 재현 경로 확보.

### 2026-04-09 (업로드 대기 UX 고도화 + 번역 미리보기 수식 렌더링)

- **문제**
  - 번역 대기 시간이 길어질 때 사용자가 "멈춘 것처럼" 느끼는 구간이 존재.
  - `NewDocument`의 미리보기는 일반 텍스트 출력이라 번역문 내 수식이 문자열 그대로 노출된다.

- **구현 (프론트 — `frontend/app/components/document/ui/NewDocument.tsx`, `NewDocument.module.css`)**
  - **진행 상태 UX 고도화**
    - 단계 라벨 추가: 업로드/텍스트 추출·분석/번역/결과 정리/완료 상태를 사용자에게 명시.
    - ETA 추가: 최근 폴링 이력(`translated`, `timestamp`) 기반 처리량으로 예상 남은 시간 계산.
    - 실시간 미리보기 카드 추가: 번역 완료된 문장 2개를 주기적으로 교체해 진행감 강화.
    - 기존 진행바는 업로드 퍼센트와 번역 퍼센트를 상황에 따라 전환 표시.
  - **버튼 노출 조건 정교화**
    - `translatedText.length > 0` 기반에서, 실제 파이프라인 정착(`translated + failed >= total`, `translated > 0`) 기준으로 변경.
  - **미리보기 수식 렌더링**
    - 미리보기 `sourceText`, `translatedText`를 `MixedTextWithMath`로 렌더링하도록 교체.
    - 읽기 화면과 동일한 수식 분리/KaTeX 렌더링 경로를 공유해 번역문 수식 표현 일관성 확보.

- **효과**
  - 번역 대기 중 단계·속도·샘플 결과가 함께 보여 체감 대기 시간이 감소.
  - 업로드 직후 중간 상태에서 `/read`로 조기 진입하는 빈도를 줄인다.
  - 업로드 화면 미리보기에서도 수식이 정상 표현되어 읽기 화면과의 인지적 일관성 향상.

- **작업 전환 및 개발 체크리스트 (우선순위 재정의)**
  - 초기에는 수식 포함 영문 문장 분리 렌더링을 우선 해결하려 했으나, 실제 논문 PDF 테스트에서 단기간 내 완전한 안정화를 보장하기 어려운 구간이 확인되었다.
  - 프로젝트 고도화 흐름을 유지하기 위해, 오늘은 렌더링 이슈를 후속 과제로 분리하고 **구현 가능한 정량 분석 기능(구조 분석 + 복잡도 점수 + 요약 UI)**을 먼저 확장하는 전략으로 전환한다.
  - 전환 이유: 이미 확보된 PDF/문단/수식/이미지 관련 데이터 경로를 즉시 활용 가능하며, 가시적인 결과(수치·카드 UI)를 빠르게 만들 수 있어 논문 "구현·평가" 챕터 재료 확보에 유리하다.

  - **오늘 작업 체크리스트**
    - [x] 문서 구조 분석 v1 구현 (페이지 수, 문단 수, 수식 수, 이미지 수 집계)
    - [x] 페이지별 분포 계산 로직 추가 (페이지 단위 카운트/요약)
    - [x] 복잡도 점수 v1 공식 적용 (수식 가중치 + 이미지 가중치 + 문단 평균 길이 반영)
    - [x] 분석 결과 타입/인터페이스 정리 (프론트 표시용 공통 스키마 확정)
    - [x] 문서 분석 요약 UI 추가 (카드형 지표 + 핵심 수치)
    - [ ] mock 데이터 기준 검증 케이스 작성 (수식/이미지 포함 샘플에서 값 확인)
    - [ ] `docs/THESIS_EXPERIMENTS.md`에 측정 항목 초안 반영 (정량 평가 연결)

  - **후속 과제(분리 유지)**
    - [ ] 수식 렌더링 안정화(경계 케이스: 공백/구분자 손실/비표준 LaTeX) 고도화
    - [ ] 이미지 포함 대용량 문서 처리 성능 최적화
    - [ ] 복잡도 점수 공식 튜닝 및 기준 정교화

  - 이번 전환은 "문제가 쉬운 것부터"가 아니라, **논문 일정 내 산출물 확실성**을 우선한 결정이며, 렌더링 이슈는 범위를 축소해 다음 스프린트에서 집중 해결한다.

> 본 작업은 번역 대기 구간의 체감 정체 완화와 업로드·읽기 간 수식 표현 일관성을 동시에 높이기 위한 것으로, 단계·ETA·미리보기와 KaTeX 공유 경로를 연결하는 효과를 얻었다.

> 결과: 대기 UX·수식 미리보기로 체감 대기 시간 감소 및 정량 분석(구조·복잡도) 전환 근거 마련.

---

### 2026-04-10 (정량 분석 기능 착수 — 구조 분석 v1 초반 작업)

- **오늘 목표 (가볍게 착수)**
  - 전일(4/9)에 정의한 작업 전환 체크리스트를 기준으로, 구현 난이도가 낮고 결과 확인이 빠른 항목부터 선행 착수.
  - 수식 렌더링 고도화는 보류하고, 문서 구조를 수치로 표현하는 최소 기능을 먼저 올리는 데 집중.

- **초반 진행 내용**
  - 문서 구조 분석 v1의 출력 항목을 우선 고정: `pageCount`, `paragraphCount`, `mathCount`, `imageCount`.
  - 페이지별 분포 데이터 형식을 단순화: 페이지 단위 집계 배열(페이지 번호 + 항목별 카운트) 중심으로 정리.
  - 복잡도 점수 v1은 "수식/이미지 가중치 + 문단 길이 보정" 3요소를 유지하되, 가중치 상수는 임시값으로 시작하기로 결정.

- **체크리스트 진행 상태 (4/10 기준)**
  - [x] 문서 구조 분석 v1 구현 범위 확정 (페이지/문단/수식/이미지 집계)
  - [x] 페이지별 분포 데이터 스키마 초안 확정
  - [x] 복잡도 점수 v1 공식 코드 반영
  - [x] 분석 결과 타입/인터페이스 코드 정리
  - [x] 문서 분석 요약 UI(카드형) 1차 반영
  - [ ] mock 데이터 기반 값 검증 및 보정
  - [ ] `docs/THESIS_EXPERIMENTS.md` 측정 항목 연결

- **메모**
  - 오늘은 "완성"보다 "측정 가능한 뼈대 확보"를 목표로 두었고, 다음 작업에서 점수 계산식과 요약 UI를 연결해 즉시 시각화 가능한 상태까지 끌어올릴 예정이다.

> 본 작업은 수식 렌더링 이슈와 병행 시 발생할 수 있는 일정 리스크를 줄이고 정량 분석 기능의 가시적 성과를 빠르게 확보하기 위한 것으로, 구조 지표의 범위·스키마를 먼저 고정함으로써 이후 점수화·UI 확장 단계를 안정적으로 진행할 수 있는 기반을 마련하는 효과를 얻었다.

> 결과: 구조 지표·스키마 고정으로 정량 분석 일정 리스크 완화 및 후속 구현 기반 확보.

---

### 2026-04-10 (오후 — 정량 분석 기능 완성 + 코드 정리 + 수식 렌더링 버그 수정)

- **완료한 구현 항목**

  - **문서 구조 분석 v1 (백엔드)**: `DocumentStructureAnalysisService` + `DocumentStructureAnalysisResponse` / `PageStructureStats` DTO 구현.  
    - `GET /api/v1/documents/{id}/structure-analysis` 엔드포인트 추가.  
    - PDF 1회 로드로 페이지별 문단(빈 줄 2회 이상 기준)·이미지(PDImageXObject) 집계 (`PdfTextExtractService.extractPageLayout`).  
    - doc_unit DB 조회로 문장 수 및 KaTeX 규칙과 동일한 `MathExpressionCounter`로 수식 구간 수 집계.

  - **복잡도 점수 v1 (백엔드)**: `ComplexityScoreCalculator` 순수 유틸리티 + `DocumentComplexityScore` DTO.  
    - 공식: `score = weightMath × mathCount + weightImage × imageCount + weightLength × avgParagraphLength`  
    - 가중치(`4.0`, `2.0`, `0.015`)는 `application.yml`에서 `@Value`로 주입, 환경별 오버라이드할 수 있다.  
    - 항목별 기여도(`mathContribution`, `imageContribution`, `lengthContribution`) 분리 노출 → 점수 근거 추적할 수 있다.

  - **문서 분석 요약 UI (프론트)**: `DocumentAnalysisSummary` 컴포넌트(카드형 지표 + 복잡도 카드 + 페이지별 분포 테이블).  
    - `translationReady` 완료 시점에 자동 호출, `cancelled` 플래그로 race condition 방지.  
    - 로딩/에러/null 3단계 상태 분기, 접근성(`aria-busy`, `role="status"`, `scope="col"`) 적용.  
    - 페이지 수 많은 문서용 `max-height: 220px` + sticky `thead` 스크롤 테이블.  
    - 모바일 반응형(`@media max-width: 640px`) 처리.

  - **프론트 API 단일 소스 정리**: `@/app/api/document` → `export * from "@/app/services/document"` 재export로 축소.  
    - 타입·함수 구현 전체를 `services/document.ts`로 통합, import 경로 4개 파일 일괄 수정.  
    - `tsc --noEmit` 통과 확인.

  - **수식 렌더링 버그 수정** (`MixedTextWithMath.tsx`):  
    - `isolateMathAsBlocks` 내 `$...$` 치환 정규식 수정: `/\$(?!\$)([^$\n]+?)\$/g` → `/\$(?!\$)([^$\n]+?)\$(?!\$)/g`.  
    - **원인**: 닫는 `$`에 lookahead가 없어, `$$...$$` 블록의 두 번째 `$`가 단일달러 시작으로 오인된다. docUnitId 3(`$$S_{K,\infty}...$$`)에서 KaTeX 출력 앞에 stray `$` 글자가 붙는 증상이다.  
    - 수정 후: `$$...$$`는 step 1(단일달러 치환)을 완전히 건너뛰고 step 2(`$$...$$` 분리)에서만 처리된다.

  - **sample_test.pdf mock 데이터 정비** (`mockTranslationData.ts`):  
    - docUnitId 34-36의 `[03page regression]` 깨진 PDF 추출 텍스트를 제거.  
    - 스펙트럼 형태인자 $K(\beta,t)$, 시간전개 기댓값 `$$\langle O(t)\rangle...$$`, ETH 가설 등 올바른 LaTeX 수식으로 교체.  
    - 로그인 없이 접근 가능한 데모 화면에서 수식 렌더링 정상 동작 확인 환경 확보.

- **체크리스트 진행 상태 (4/10 오후 기준)**
  - [x] 문서 구조 분석 v1 구현 (페이지 수, 문단 수, 수식 수, 이미지 수 집계)
  - [x] 페이지별 분포 계산 로직 추가
  - [x] 복잡도 점수 v1 공식 적용 (수식·이미지 가중치 + 문단 평균 길이)
  - [x] 분석 결과 타입/인터페이스 정리 (프론트 공통 스키마)
  - [x] 문서 분석 요약 UI 추가 (카드형 지표 + 핵심 수치)
  - [x] 프론트 API 모듈 단일 소스 통합
  - [x] `$$...$$` 렌더링 버그 수정 (단일달러 정규식 lookahead 추가)
  - [x] sample_test.pdf mock 수식 데이터 정비
  - [ ] mock 데이터 기반 값 검증 및 보정
  - [ ] `docs/THESIS_EXPERIMENTS.md` 측정 항목 연결

- **메모**
  - 복잡도 점수는 정규화 없는 raw 가중합이므로 논문 평가 챕터에서 "상대 순위 비교" 용도임을 명시할 것.
  - `getDocumentStructureAnalysis`만 `Error` 사용, 나머지 함수는 `ApiError` 사용 — 다음 기회에 `handleDocumentResponse`로 통일 예정.
  - 복잡도 점수 가중치 상수(`4.0`, `2.0`, `0.015`)는 임시값이므로 실제 논문 데이터 기반 튜닝 필요.

> 본 작업은 문서 구조 분석 API·복잡도 점수·분석 요약 UI·API 모듈 단일화·KaTeX 단일달러 버그 수정을 한 번에 마무리하기 위한 것으로, 「## 핵심 기능」에 대응하는 정량 근거와 시연 가능한 UI를 동시에 갖추는 효과를 얻었다.

> 결과: 구조 분석·복잡도 점수·번역·수식 렌더링을 연결한 논문 「구현·평가」용 정량·시각 근거 확보.

---

### 2026-04-11 (프론트 — 이용약관·개인정보 처리방침 내부 페이지)

- **목적**: 외부 Notion 링크 대신 ScholarDot 사이트 내에서 약관·개인정보 문서를 읽을 수 있도록 했다.
- **라우트**: `frontend/app/terms/page.tsx` (`/terms`), `frontend/app/privacy/page.tsx` (`/privacy`).
- **본문 데이터**: `frontend/app/content/terms.ts`, `frontend/app/content/privacy.ts` — `LegalBlock`(제목·문단·순서/비순서 목록) 배열로 유지보수. 타입은 `frontend/app/content/legalTypes.ts`.
- **UI**: `frontend/app/components/legal/LegalDocument.tsx` + `LegalDocument.module.css` — 카드형·`max-width` 제한·랜딩 톤과 맞춘 타이포. `inlineBold.tsx`로 본문 `**강조**` 표기 지원.
- **레이아웃**: `Layout.tsx`에서 `/terms`, `/privacy` 접근 시에도 헤더·푸터 표시.
- **링크 정리**: `Footer.tsx`, `login/page.tsx`의 Notion URL을 `/terms`, `/privacy`로 교체.

> 논문 「구현·운영」 보완: 서비스 정책 문서를 제품 UI 안에 통합해 외부 의존을 줄이고, 배포 환경에서도 동일한 경로로 안내할 수 있다.

---

### 2026-05-26 (프론트 — 랜딩 페이지 톤 개편)

- **배경**: 기존 AI/SaaS형 히어로(그라데이션·글로우·feature 카드 그리드)가 “템플릿 랜딩”처럼 보인다는 피드백. “실제 학생이 쓰는 서비스”·정보 탐색형 톤으로 전환.
- **Hero**
  - 그라데이션·`heroGlow`·블러 원 제거, 단색 `#0f172a` + 좌정렬 카피.
  - 공감형 문구(과제·세미나·PDF·번역 탭 왕복)로 교체, 상단 로고 pill 라벨 제거.
- **본문 구조**
  - feature 카드 5열 그리드 제거 → **문서함·검색·문장 병렬** 목업(상태 뱃지·검색 히트) + ops strip(실제 기능 4칸).
  - **「왜 만들었는지」** 짧은 스토리 블록 추가.
  - Research/Demo/CTA: 좌정렬·플랫 border·shadow 최소화.
- **관련 파일**: `frontend/app/page.tsx`, `frontend/app/page.module.css`.

> 본 작업은 마케팅형 랜딩과 운영 중인 학술 읽기 도구의 인상을 분리하기 위한 것으로, 시연·포트폴리오에서 “제품 신뢰”를 높이는 효과를 목표로 한다.

> 결과: AI SaaS 템플릿 느낌 축소, 실사용 웹서비스·정보 밀도 중심 랜딩으로 재구성.

---

### 2026-06-15 (프론트 — 약관·개인정보 정책 센터 UI)

- **배경**: `/terms`, `/privacy`가 좁은 중앙 카드 + 긴 본문만 나열해 Notion 붙여넣기처럼 보인다. 랜딩과 shell·톤을 맞춘 **정책 센터** 형태로 개편.
- **레이아웃**
  - `--shell-max-width`(1240px) / `--legal-read-max`(740px) CSS 변수 도입.
  - 떠 있는 카드 shadow 제거, border 12px radius, 배경 `#f1f5f9`(랜딩과 동일).
- **정보 계층**
  - 상단 메타 바: 최종 수정·시행·문의·관련 문서(약관 ↔ 개인정보) 링크.
  - **데스크톱 sticky TOC** + 스크롤 active, **모바일 접이식 목차**.
  - `h2` 조항 단위 섹션 분리(`legalSections.ts`) + divider.
- **개인정보 전용**: 본문 전 **핵심 요약** 박스(로그인·저장·보유·삭제).
- **콘텐츠 메타**: `terms.ts` / `privacy.ts`에 `meta`, `privacy`에 `summary` 필드 추가 (`legalTypes.ts` 확장).
- **관련 파일**: `LegalDocument.tsx`, `LegalDocument.module.css`, `globals.css`, `header.module.css`, `Footer.module.css`.

> 논문 「구현·운영」: 법률 문서의 신뢰감을 유지하면서 제품 UI 일관성·탐색성(목차)을 확보한 사례로 기술할 수 있다.

> 결과: Notion형 단조 UI → ScholarDot shell과 맞는 정책 페이지, 조항 탐색·요약할 수 있다.

---

### 2026-06-15 (풀스택 — 논문 내용 요약 MVP, 읽기 화면)

- **목표**: 읽기 전·중에 “이 논문이 전반적으로 무엇을 말하는지”를 3~5줄 수준으로 제공. 구조 분석(페이지·복잡도)과 **의미 요약**을 분리.
- **MVP 스펙**
  - **생성 시점**: 번역 파이프라인 Step 4 — 배치 번역 완료 직후 1회 LLM 호출.
  - **입력**: `doc_units` 앞부분 원문 최대 45문장 / 12,000자 (`document-summary.*` 설정).
  - **출력**: JSON 4필드 — `topic`, `method`, `findings`, `limitations`(한국어) → DB 저장.
  - **API**: `GET /api/v1/documents/{id}/content-summary` (`GENERATING` | `READY` | `FAILED`).
  - **UI**: `ReadList` 헤더 아래 접이식 **「이 논문 한눈에」** (`DocumentContentSummaryPanel`), `GENERATING` 시 4초 폴링.
  - **면책**: “AI 생성 요약 · 원문과 함께 확인” 문구 고정 노출.
- **백엔드**
  - `DocumentContentSummary` 엔티티 + `DocumentContentSummaryService`.
  - `CallLLMService.getChatResponseWithSystem()` — 요약 전용 system prompt.
  - `DocumentPipelineService` Step 4 연동, 문서 삭제 시 요약 함께 삭제.
- **프론트**
  - `getDocumentContentSummary()` in `services/document.ts`.
- **한계 (v2 후보)**
  - 기존 문서는 파이프라인 재실행 전까지 요약이 없다.
  - 근거 문장 ID 링크·Abstract/Conclusion 우선 추출·수동 재생성 버튼 미구현.

> 본 작업은 「핵심 기능」의 정량 분석(구조·복잡도)에 **의미적 진입점**을 더해, 학술 PDF 읽기 UX의 “맥락 파악 → 문장 단위 읽기” 흐름을 완성하기 위한 것이다.

> 결과: 읽기 화면에서 논문 개요(주제·방법·결과·한계) 확인할 수 있으며, 논문 「구현·기여」에 LLM 활용 읽기 보조 사례 추가.

---

### 2026-06-16 (프론트·백엔드 — 체험 모드 UX, 더미데이터·배포 수정, PDF 텍스트 정규화)

- **배경**: 시연용 `sample_test.pdf` 더미데이터 개편·배포 반영 과정에서 Vercel 빌드 실패, 체험 모드와 실제 로그인 기능 경계 미정리, PDF 추출 텍스트의 비정상 띄어쓰기 이슈가 겹쳐 정리.

#### 더미데이터·시연 읽기 (`mockTranslationData.ts`)

- `sample_test.pdf` 체험용 mock: 양자물리 블록 제거, 5페이지 구성 단순화.
- `MixedTextWithMath`에서 줄바꿈·분할로 `$...$` / `$$...$$`가 깨지던 문제 → 페이지 5는 산문 + display 수식 1문장(EM·F1)만 유지, 인라인 수식은 prose로 단순화.
- 체험 모드는 `documentId` 없이 `MOCK_TRANSLATION_PAIRS` 사용(`ReadList`); 데모 진입 시 `clearStoredDocumentSessionForDemo()`로 실제 문서 세션과 분리.

#### PDF 텍스트 띄어쓰기 정규화

- **프론트**: `frontend/app/lib/pdfTextNormalize.ts` — `PD F`→`PDF`, `Scholar Dot`→`ScholarDot`, `Sentence- BERT` 등 사전 치환 + 하이픈·약어 패턴. `MixedTextWithMath` 표시 전후 적용.
- **백엔드**: `PdfExtractTextNormalizer.java` — `splitToSentences` 직전 동일 계열 보정, `PdfExtractTextNormalizerTest` 단위 테스트.

#### Vercel 배포 빌드 수정

- `MixedTextWithMath.tsx`: 반환 타입 `ReactNode` import 누락 → `import { useMemo, type ReactNode } from "react"`.
- `pdfTextNormalize.ts`: `.sort()` 후 튜플 타입 widen → `as [string, string][]`로 TS 오류 해결.
- 위 오류로 프로덕션 빌드가 중단되어 더미데이터 변경이 배포에 반영되지 않던 원인 제거.

#### 논문 요약 — 체험 모드 안내 (옵션 1)

- 실제 `GET .../content-summary` API는 체험 모드에서 호출하지 않음(의도적).
- 문장 카드 목록 **맨 아래**에 `DemoContentSummaryHint` 노출: 로그인·업로드 후 AI 개요 제공, 체험에서는 미리보기가 없다.
- 관련: `DocumentContentSummaryPanel.tsx` (`DemoContentSummaryHint` export), `ReadList.tsx` (`isDemoSession` 조건).

#### 체험 모드 vs 로그인 기능 분리

- **`isDemoUserActive()`** (`lib/authSession.ts`): `demo-user` 또는 `scholardot-session-mode=demo` 판별 공통화.
- **헤더 메뉴** (`HeaderModal.tsx`)
  - 「내 문서함」「내 계정」「새 문서 만들기」: 체험 시 토스트 *「로그인 후에만 이용할 수 있습니다.」* → `/login`.
  - **로그아웃**: 체험 세션 `clearDemoSession()` + 스토어 초기화 후 **`window.location.href = "/"`** (홈). `/read`에서 `router.push`만 쓰면 Layout 보호 라우트 가드가 먼저 `/login`으로 보내는 레이스가 있어 하드 이동으로 해결.
- **URL 직접 접근 가드** (`Layout.tsx`): `/mypage/*`, `/newdocument` — 체험 유저 동일 토스트 후 `/login`으로 `replace`.

#### 관련 파일 (요약)

| 구분 | 경로 |
|------|------|
| 더미·체험 읽기 | `mockTranslationData.ts`, `ReadList.tsx`, `authSession.ts` |
| 수식·텍스트 | `MixedTextWithMath.tsx`, `pdfTextNormalize.ts` |
| 요약 UI | `DocumentContentSummaryPanel.tsx` |
| 체험 가드 | `HeaderModal.tsx`, `Layout.tsx` |
| 백엔드 정규화 | `PdfExtractTextNormalizer.java` |

> 논문 「구현·운영」: **게스트 체험(demo)** 과 **인증 사용자 기능**(문서함·업로드·LLM 요약)을 UI·라우트·세션 계층에서 분리한 사례. 시연은 mock·로컬 상태로, 유료/개인 데이터 경로는 OAuth·`documentId`로만 접근하도록 경계를 명시.

> 결과: 배포 가능 상태 복구, 시연 PDF·수식 표시 안정화, 체험 사용자의 오해(요약·문서함 미제공) 최소화 및 로그인 유도 UX 정리, 체험 로그아웃 시 비로그인 홈 복귀.

#### 백엔드·프론트 명칭 통일 (`paperdot` / `paper-dot` → `scholardot`)

- Gradle 프로젝트 경로: `backend/app/scholardot` (구 `app/paperdot` 중복 디렉터리 제거).
- Java 패키지: `swyp.paperdot.*` → `swyp.scholardot.*`, 메인 클래스 `ScholardotApplication`.
- 설정 prefix: `paperdot.*` → `scholardot.*` (`application.yml` / `application.properties`).
- JWT 리프레시 쿠키 기본명: `scholardot_refresh` (구 `paperdot_refresh`).
- `JwtAuthFilter.ScholardotPrincipal`, Docker `COPY app/scholardot`, README·DEPLOY 경로 문서 반영.
- Railway 호환: `FRONTEND_BASE_URL` 우선, 구 `PAPERDOT_FRONTEND_BASE_URL` fallback 유지.
- 프론트 npm 패키지명: `paper-dot` → `scholardot`, `PaperDotLogo` → `ScholarDotLogo`, 잔여 UI alt·주석 정리.

---

### 2026-07-09 (프론트 — GA4 연동, 주요 화면·행동 이벤트, 논문 개요 초기 접힘)

- **배경**: 서비스 운영 지표(유입·전환·핵심 기능 사용)를 GA4로 수집하고, 기존 `track()` 초안을 실제 전송 경로에 연결한다. 읽기 화면 「이 논문 한눈에」 패널은 첫 진입 시 접힌 상태가 자연스럽다는 피드백을 반영한다.

#### Google Analytics 4 (GA4) 기본 연동

- 측정 ID: `G-6H3WMQ41XP`.
- `app/components/analytics/GoogleAnalytics.tsx` — `next/script`로 gtag.js 로드, 루트 `layout.tsx`에 포함.
- `lib/gtag.ts` — `pageview`, `gaEvent`, `isGaEnabled()` (운영 환경만 전송).
- `GoogleAnalyticsPageView` — App Router 클라이언트 네비게이션마다 `page_path` 전송 (`send_page_view: false`로 초기 중복 방지).
- `DEPLOY.md`에 선택 env `NEXT_PUBLIC_GA_MEASUREMENT_ID` 안내 추가.

#### 주요 화면·행동 이벤트 (`lib/analytics.ts` → GA4)

- **화면**: `AnalyticsScreenTracker` — `/`, `/login`, `/read`, `/newdocument`, `/mypage/*`, 약관 페이지 등 `screen_view` 자동 전송.
- **인증**: 체험 로그인(`login` demo), 카카오 세션 복원 성공(`AuthBootstrap`), 로그아웃(`HeaderModal`, 내 계정).
- **문서·번역**: PDF 업로드 완료, 번역 요청·완료(`NewDocument`), 「번역 결과 보기」(`read_results_view`).
- **읽기**: 진입 경로 `read_open` (`newdocument` / `library` / `demo` / `session`) — `lib/analyticsSession.ts`로 이동 직전 `markReadEntrySource` 설정.
- **읽기 상호작용**: 필터·페이지·검색(800ms 디바운스)·하이라이트·메모 저장.
- **논문 개요**: `content_summary_toggle` — 사용자가 「이 논문 한눈에」를 펼치거나 접을 때만 기록.

#### UX — 논문 개요 패널 초기 상태

- `DocumentContentSummaryPanel`: `useState(false)` — 번역 완료 후 결과보기 진입 시 **접힌 상태**로 시작. 헤더(「이 논문 한눈에」)는 보이고 클릭 시 펼침.

#### 관련 파일

| 구분 | 경로 |
|------|------|
| GA4 스크립트 | `GoogleAnalytics.tsx`, `GoogleAnalyticsPageView.tsx`, `lib/gtag.ts` |
| 이벤트·세션 | `lib/analytics.ts`, `lib/analyticsSession.ts`, `AnalyticsScreenTracker.tsx` |
| 화면별 호출 | `login/page.tsx`, `AuthBootstrap.tsx`, `NewDocument.tsx`, `ReadList.tsx`, `HeaderModal.tsx`, `mydocument/page.tsx`, `DocumentContentSummaryPanel.tsx` |
| 문서 | `frontend/docs/ANALYTICS.md`, `DEPLOY.md` |

> 논문 「구현·운영」: Next.js App Router에서 **제3자 분석(GA4)** 을 `track()` 단일 진입점으로 묶고, 페이지뷰(URL)·화면(screen)·핵심 퍼널(업로드→번역→읽기)을 분리 수집한 사례.

> 결과: 운영 배포 시 GA4 실시간·이벤트 보고서로 주요 화면·기능 사용을 추적할 수 있으며, 로컬 개발 트래픽은 제외된다. 읽기 첫 진입 시 논문 개요가 자동으로 펼쳐지지 않아 본문 읽기에 집중할 수 있다.

---

### 2026-09-15 (백엔드·프론트 — Figure/Table 캡션 추출·본문 참조 연결 v1)

- **배경**: `THESIS_LIMITATIONS.md` §6.3의 개선 설계 중 다음 3항에 집중한다. (1) 캡션·번호·페이지 추출 (2) 본문 참조 식별 (3) 참조↔자산 연결. 클릭·미리보기 UX는 후속.

#### 추출·식별 (`FigureTableExtractor`)

- PDF 페이지 텍스트에서 `Figure`/`Fig.`/`Table` + 번호 + 캡션 후보를 정규식으로 추출. 동일 `(kind, number)`는 첫 등장 페이지를 유지.
- 본문 `doc_units.source_text`에서 `Figure 1`, `Fig. 2`, `Table 3` 등 참조를 식별.

#### 저장·연결

- `document_assets` 엔티티 (`kind`, `number`, `caption`, `source_page`, `order_in_doc`).
- 파이프라인 Step 2.5에서 페이지 추출 직후 자산 저장(번역과 독립 → 대기 중에도 조회 가능).
- `GET /api/v1/documents/{id}/assets` — `assets` + `references`(MATCHED/UNMATCHED). 캡션이 없는 참조는 `assetId=null`(보수적).
- 문서 삭제 시 assets cascade 삭제.

#### 프론트·문서

- `getDocumentAssets()` (`services/document.ts`).
- `ARCHITECTURE.md`: API·`document_assets` 테이블 반영, Future Work를 v1 도입/UX 후속으로 갱신.

> 결과: 개선 설계의 데이터·연결 계층(추출·식별·매칭)을 먼저 확보. 다음 단계는 MATCHED 참조 클릭 → 원문 페이지 이동/미리보기 UI.

#### 관련 파일

| 구분 | 경로 |
|------|------|
| 추출 | `FigureTableExtractor.java`, `FigureTableExtractorTest` |
| 도메인·API | `DocumentAsset.java`, `DocumentAssetService`, `DocumentPipelineController` |
| 파이프라인 | `DocumentPipelineService` Step 2.5 |
| FE | `frontend/app/services/document.ts` |

---

### 2026-12-16 (기획 — 12월 UX 다듬기 로드맵 수립, 읽기 화면·분석 요약 개선 시안)

- **배경**: MVP 이후 기능은 충분히 늘었지만, 실제로 써 보니 "이미 있는 기능을 편하게 쓰기 어렵다"는 문제가 더 컸다. 12월 한 달(12/16~12/31)은 새 기능을 추가하기보다 **기존 기능을 유저가 편하게 쓰도록 다듬는 것**을 목표로 잡았다.

#### 문제 정의

- **읽기 화면** (`ReadList.tsx`): doc_unit마다 원문 → 번역이 위아래로 붙어 있어 시선이 `EN → KO → EN → KO …`로 문장마다 바뀐다.
  - 한 문장을 두 번 읽어야 다음으로 넘어간다(읽기 부담 2배).
  - 문단의 논리 흐름이 문장 쌍 단위로 조각난다.
  - 지금 읽는 문장이 원본 PDF 어디쯤인지(그림·표 포함) 알기 어렵다.
- **복잡도 점수 v1** (`ComplexityScoreCalculator`): 2026-04-10에 도입한 `4.0 × 수식 + 2.0 × 이미지 + 0.015 × 평균 문단 길이` 공식을 다시 점검했다.
  - 수식·이미지가 **문서 전체 합계**라 긴 논문일수록 점수가 커진다(난이도가 아니라 분량에 비례).
  - 예: 수식 30 / 이미지 8 / 평균 문단 600자 → 120 + 16 + 9 = 145. 길이 항은 거의 영향이 없고 수식 항이 대부분이다.
  - 145점이 높은지 낮은지 해석할 **기준점이 없다**.
  - 번역 완료 화면에서 분석 요약이 `번역 결과 보기` 버튼 **위에** 항상 펼쳐져 있어, 바로 읽고 싶은 유저를 막는다.

#### 해결 방향 (로드맵 확정)

- **역할 분담 원칙**: **분량은 계산식**(예상 읽기 시간), **난이도는 LLM**(학습 수준 판정)이 맡는다. 지금 점수는 사실상 "분량 + 수식량" 지표이므로, 난이도라고 부르기보다 **읽기 시간으로 바꾸는 편이 정직하다**고 판단했다.
- **[P0] 읽기 모드 도입**: `번역 중심`(기본값 후보) / `원문 중심` / `병렬(2열)`. 한 언어로 이어 읽고, 막히는 문장만 클릭해 다른 언어를 펼친다. 형광펜·메모·검색·이어읽기는 `docUnitId` 기준이라 모든 모드에서 그대로 동작해야 한다.
- **[P0] 복잡도 점수 → 예상 읽기 시간 + 토글화**: 분석 요약은 기본 접힘, `번역 결과 보기` 버튼을 위로 올린다.
- **[P1] 읽기 흐름 보조**: 문단 단위 묶음, PDF 페이지 ↔ 본문 스크롤 동기화, Figure/Table 참조 팝오버(2026-09-15 `/assets` 활용), 이어읽기 배너, 진행률 표시.
- **[추가] 학습 수준 판정**: 모델 학습 없이 기존 `content-summary` 단계에 **기준 논문 6~10편 few-shot** 판정을 추가해 `입문 / 전공 기초 / 전공 심화` + 한 줄 근거를 붙인다. "교수/대학원생" 같은 독자 구분 대신 학습 수준 표현을 쓴다(독자 구분은 맞는지 증명하기 어렵기 때문).
- **측정**: GA4 이벤트 `read_mode_change`, `read_alt_language_open`, `analysis_summary_toggle`, `level_badge_view`, `read_session_depth`를 추가해 개선 효과를 확인한다.

#### 산출물

- `docs/ROADMAP_2026_12.md` — 문제 정의, 해결 방향, 일정(Week 1 P0 / Week 2 P1 / 마무리), 성공 기준, 범위 밖, 열린 질문.
- `docs/portfolio/01_reading_mode.png` — 읽기 화면 Before(문장 쌍 대조) / After(번역 중심 이어 읽기 + 클릭 시 원문 펼침, 모드 전환, 진행률·남은 시간, 이어서 읽기 배너, Figure 미리보기).
- `docs/portfolio/02_analysis_summary.png` — 분석 요약 Before(복잡도 145.00, 버튼이 표 아래) / After(버튼 최상단, `전공 심화 · 약 35분` 한 줄 + 상세 분석 토글) / How(계산식 + LLM few-shot 판정 구조).
- `docs/README.md`에 로드맵 링크 추가.

> 논문 「한계·개선」: 정량 지표(복잡도 점수 v1)가 **실제로 무엇을 재고 있는지** 다시 검토하고, 그 결과에 맞춰 지표의 이름과 역할을 바로잡은 사례(분량 → 계산식, 난이도 → 내용 기반 LLM 판정).

> 결과: 12월 작업의 우선순위·일정·측정 방법이 문서 하나로 고정되었고, Before/After 시안으로 개선 방향을 시각적으로 공유할 수 있게 되었다.

---

### 2026-12-17 (백엔드·프론트 — 예상 읽기 시간 계산기, 분석 요약 기본 접힘, 버튼 순서 변경)

- **배경**: 로드맵 Week 1의 첫 구현 작업. 해석이 어려운 복잡도 점수 대신 **"약 35분"처럼 바로 이해되는 분량 정보**를 보여 주고, 번역이 끝나면 다음 행동(읽기)이 먼저 보이도록 화면 순서를 바꾼다.

#### 예상 읽기 시간 계산기 (백엔드)

- `ReadingTimeCalculator` — `ComplexityScoreCalculator`와 같은 순수 유틸리티 형태로 추가.
  - 공식: `분 = 원문 글자 수 ÷ 분당 글자 수 + 수식 수 × 수식당 분 + 이미지 수 × 이미지당 분`
  - 분 단위 정수로 **올림**, 읽을 내용이 있으면 **최소 1분**, 빈 문서는 0분.
  - 음수 입력·0 이하 속도 같은 비정상 값은 해당 항을 0으로 처리해 예외 없이 계산한다.
- **기준 독자: 영어 원문** (로드맵 열린 질문 확정). 번역문(한국어) 글자 수가 아니라 doc_unit `sourceText` 글자 수와 영어 학술 문서 읽기 속도로 계산한다. 이 서비스의 대상은 영어 논문을 읽는 사람이고, 번역은 막힐 때 보는 보조 수단이라는 로드맵 방향과 맞추었다.
- 계수는 `application.yml`의 `scholardot.reading-time.*`로 분리(`@Value` 주입, 기본값 포함).

| 설정 | 초기값 | 근거 |
|------|--------|------|
| `chars-per-minute` | 900 | 영어 학술 원문 약 150wpm × 평균 6자(공백 포함) |
| `minutes-per-math` | 0.5 | 수식 1구간을 읽고 이해하는 데 드는 추가 시간(가정) |
| `minutes-per-image` | 0.3 | 그림·표 1개를 확인하는 추가 시간(가정) |

  - 초기값은 가정이며, 논문 3~5편을 직접 읽은 실제 시간과 비교해 보정한다(목표 오차 ±30%).
- `DocumentStructureAnalysisService`에서 기존 집계값(`totalSourceChars`, `mathTotal`, `imageTotal`)을 그대로 재사용 → PDF·DB 추가 조회 없음.
- `DocumentStructureAnalysisResponse`에 `estimatedReadingMinutes` 필드 추가. 기존 `complexity`는 호환을 위해 유지(참고용).
- `ReadingTimeCalculatorTest` 4건: 항목 합산·올림(27,000자 + 수식 6 + 이미지 5 → 35분), 최소 1분, 빈 문서 0분, 잘못된 속도 값 처리. 전체 통과.

#### 분석 요약 기본 접힘 (프론트)

- `DocumentAnalysisSummary`를 **기본 접힘**으로 변경.
  - 접힘: `예상 읽기 시간 약 35분 · 12쪽` 한 줄 + `상세 분석 보기 ▾` 버튼. 60분 이상은 `약 1시간 35분`으로 표시(`formatReadingTime`).
  - 펼침: 기존 지표 카드, 페이지별 분포 표, 복잡도 점수(v1). 복잡도 점수는 맨 아래로 내리고 `참고용` 태그 + "난이도 판정이 아닙니다" 설명을 붙였다.
  - 구버전 백엔드 응답(`estimatedReadingMinutes` 없음)에서는 쪽수만 표시 → 프론트·백엔드 배포 순서와 무관하게 동작.
  - 접근성: 토글 버튼에 `aria-expanded` / `aria-controls`, 펼침 영역 `hidden` 처리, `focus-visible` 외곽선, `prefers-reduced-motion`에서 화살표 회전 애니메이션 제거.
- `NewDocument`: `번역 결과 보기` 버튼을 분석 요약 **위로** 이동.
- GA4 이벤트 `analysis_summary_toggle` (`open`, `documentId`) 추가 → 상세 분석을 실제로 펼쳐 보는 비율을 확인한다. 비율이 낮으면 기본 접힘이 맞았다는 근거로 기록한다.

- **체크리스트 진행 상태 (12/17 기준)**
  - [x] 예상 읽기 시간 계산기(백엔드) + 설정값 분리
  - [x] 응답 DTO `estimatedReadingMinutes` 추가, 기존 `complexity` 호환 유지
  - [x] 단위 테스트 작성·통과
  - [x] 분석 요약 기본 접힘 토글화
  - [x] `번역 결과 보기` 버튼 순서 변경
  - [x] GA4 `analysis_summary_toggle` 이벤트 + `frontend/docs/ANALYTICS.md` 반영
  - [x] 읽기 시간 기준(영어 원문) 확정 및 로드맵 반영
  - [ ] 논문 3~5편 실측으로 계수 보정
  - [ ] 운영 환경에서 업로드 → 번역 → 분석 요약 화면 확인

- **메모**
  - 복잡도 점수(v1)를 상세 분석에서 계속 둘지는 `analysis_summary_toggle` 데이터를 보고 결정한다(로드맵 열린 질문).
  - 2.4 학습 수준 판정이 완료되면 접힘 줄에 `전공 심화 · 약 35분` 형태로 배지를 붙인다.

#### 관련 파일

| 구분 | 경로 |
|------|------|
| 계산기 | `ReadingTimeCalculator.java`, `ReadingTimeCalculatorTest.java` |
| 서비스·DTO | `DocumentStructureAnalysisService.java`, `DocumentStructureAnalysisResponse.java` |
| 설정 | `application.yml` (`scholardot.reading-time.*`) |
| FE 화면 | `DocumentAnalysisSummary.tsx`, `DocumentAnalysisSummary.module.css`, `NewDocument.tsx` |
| FE 타입·이벤트 | `frontend/app/services/document.ts`, `frontend/lib/analytics.ts`, `frontend/docs/ANALYTICS.md` |
| 문서 | `docs/ROADMAP_2026_12.md` (열린 질문: 읽기 시간 기준 확정) |

> 논문 「구현·평가」: 기존 구조 분석 수치를 재사용해 **해석할 수 있는 단위(분)** 의 지표를 만들고, 계수를 설정값으로 분리해 실측 기반으로 보정할 수 있게 한 사례. 점수 → 읽기 시간 전환은 "지표 이름이 실제로 재는 것과 일치해야 한다"는 원칙을 적용한 결과이다.

> 결과: 번역 완료 화면에서 `번역 결과 보기`가 가장 먼저 보이고, 분석 정보는 `예상 읽기 시간 약 N분 · N쪽` 한 줄로 줄었다. 상세 지표는 원하는 유저만 펼쳐 보며, 그 비율을 GA4로 측정할 수 있다.

---

### 2026-12-17 (오후 — 문서 이름 변경, 문서함 페이지 수 버그 수정, 문서 API 접근 제어)

- **배경**: 배포 사이트를 직접 써 보다가 두 가지를 발견했다. (1) 문서함 카드에 PDF 페이지 수가 숫자 없이 `p`만 표시된다. (2) `2405.12345v1.pdf` 같은 파일명만으로는 어떤 논문을 읽고 있었는지 빨리 알기 어렵다. 이름 변경 API를 설계하면서 문서 API 전반에 **소유자 확인이 빠져 있다는 보안 문제**도 함께 발견해 같이 수정했다.

#### 문서함 페이지 수 버그 수정

- **원인**: 업로드 시 `new Document(..., totalPages = null)`로 저장한 뒤 어디서도 값을 채우지 않았다. 문서 목록 API가 `totalPages: null`을 돌려주고, 카드는 `{doc.totalPages}p`를 그대로 렌더링해 `p`만 보였다.
- **수정 (세 단계)**
  - 업로드: `PdfTextExtractService.countPagesInBytes()`로 PDF 페이지 수를 세어 저장. 실패해도 업로드는 계속 진행한다.
  - 파이프라인 Step 1: 페이지별 텍스트 추출 직후 `DocumentService.recordTotalPages()`로 다시 기록(업로드 때 실패했거나 이전 버전 문서 보정).
  - 기존 문서 백필: `DocumentHistoryService`가 목록 조회 때 `totalPages`가 비어 있는 문서만 원본 PDF에서 한 번 계산해 DB에 저장. 이후 조회는 PDF를 다시 읽지 않는다. PDF 다운로드가 DB 커넥션을 오래 잡지 않도록 조회 메서드는 트랜잭션 밖에서 실행하고, 저장만 개별 트랜잭션으로 처리했다.
- **프론트**: 페이지 수를 끝내 구하지 못한 문서는 `p` 표시를 숨긴다(`DocumentLibraryCard`). 타입도 `totalPages: number | null`로 바로잡았다.

#### 문서 이름 변경

- **API**: `PATCH /api/v1/documents/{id}` `{ "title": "..." }` → `{ documentId, title, originalFilename }`.
  - 소유자만 변경 가능(아니면 403), 앞뒤 공백 제거·줄바꿈/탭은 공백 하나로 정리, 최대 100자.
  - **빈 값이면 원본 PDF 파일명으로 복원**한다. 기본 이름은 업로드 파일명이고, 원본 파일명은 `document_files.original_name`에 그대로 남아 있어 언제든 되돌릴 수 있다.
  - CORS 허용 메서드에 `PATCH` 추가.
- **읽기 화면** (`EditableDocumentTitle`): 헤더 제목을 **더블클릭**하면 입력창으로 바뀐다.
  - Enter·포커스 이탈 시 저장, Esc 취소. 한글 조합 중 Enter(`isComposing`)는 무시.
  - 키보드 사용자는 제목에 포커스 후 Enter/F2로 편집 시작. 편집이 끝나면 포커스를 제목으로 되돌린다.
  - 저장 실패 시 오류 토스트를 띄우고 입력값을 유지한 채 편집 상태로 남긴다. 체험 모드에서는 편집 불가.
- **진행률 보존 설계**: 읽기 화면은 `fileName`을 읽기 진행률·스크롤 복원 키로도 쓰고 있었다. 이름을 바꿀 때 이 키까지 바꾸면 이어읽기 기록이 끊기므로, **저장 키(`fileName`)와 화면 표시 이름(`displayTitle`)을 분리**했다. 표시 이름은 `documentTitle:{documentId}` 캐시에 두고, 서버(`documents.title`)를 원본으로 삼아 문서함에서 문서를 열 때 최신 이름으로 갱신한다.
- **문서함**: 기존부터 `documents.title`을 표시하므로 바꾼 이름이 카드와 「이어서 볼까요?」 문구에 그대로 반영된다.
- GA4 이벤트 `document_rename` (`documentId`, `restoredOriginal`) 추가.

#### 문서 API 접근 제어 (보안 수정)

- **발견한 문제**: `SecurityConfig`가 OAuth·CORS 흐름 때문에 `/api/**`, `/documents/**`를 `permitAll`로 열어 두고, 인가는 컨트롤러가 직접 확인하는 구조였다. 그런데 대부분의 문서 API가 이 확인을 하지 않아 **`documentId`만 알면 다른 사용자의 문서를 조회할 수 있었다**(IDOR).

| API | 수정 전 | 수정 후 |
|-----|---------|---------|
| 문서 목록 `translation-histories` | 쿼리의 `ownerId`만 보고 누구나 조회 | JWT로 본인 확인, `ownerId`가 다르면 403 |
| 번역 쌍·진행률·구조 분석·논문 요약·Figure/Table | 누구나 조회 | 비로그인 401, 소유자 아님 403 |
| 원본 PDF 다운로드 (`/documents/{id}/file`, `/documents/files/{fileId}`) | 누구나 다운로드 | 소유자만 |
| 번역 파이프라인 실행 `/process` | 누구나 실행(OpenAI 비용 발생) | 소유자만 |
| 업로드 | 비로그인 시 400 | 401 |
| 삭제 | 소유자 아님 → 500 | 403 |
| `/api/llm/chat`, `/api/llm/chat-pdf` | 누구나 OpenAI 호출 가능 | 로그인 필요 |

- **구현**: 확인 로직을 `DocumentAccessGuard` 한 곳으로 모았다.
  - `requireUserId()` — JWT 로그인 사용자 ID, 없으면 401 (`DocumentUnauthorizedException`)
  - `requireOwner(documentId)` — 문서 없음 404, 소유자 아님 403 (`DocumentAccessDeniedException`)
  - `requireFileOwner(fileId)` — 파일이 속한 문서 기준으로 동일하게 확인
  - 예외는 `DocumentExceptionHandler`에서 401/403 JSON 응답으로 변환.
- **프론트 영향 최소화**: 문서별 API는 이미 `Authorization` 헤더를 보내고 있어 변경이 없었다. 문서 목록만 `ownerId` 대신 토큰을 보내도록 바꾸고, 토큰이 준비된 뒤 조회·실패 시 토스트·언마운트 시 결과 무시(cancelled 플래그)를 추가했다. `/api/llm/**`는 프론트에서 호출하는 곳이 없어 영향이 없다.
- **배포 주의**: 이전 프론트는 목록 조회에 토큰을 보내지 않고(새 백엔드에서 401), 새 프론트는 `ownerId`를 보내지 않는다(이전 백엔드에서 400). 따라서 백엔드와 프론트를 **함께 배포**해야 한다.

#### 테스트

- `DocumentServiceRenameTest` 7건: 이름 변경·공백 정리·빈 값 복원·100자 초과 거부·비소유자 거부·문서 없음·`recordTotalPages` 양수만 반영.
- `PdfPageCountTest` 2건: 3쪽 PDF → 3, 빈 입력·깨진 PDF → 0.
- `DocumentAccessGuardTest` 4건: 비로그인 401, 소유자 허용, 다른 사용자 403, 없는 문서 404.
- document 패키지 테스트 24건 전체 통과. 프론트 `tsc --noEmit` 통과.
- 전체 테스트 중 `ScholardotApplicationTests` 1건은 로컬에 PostgreSQL(`postgres` 호스트)이 없어 컨텍스트 로딩에 실패한다. 이번 변경과 무관하다.

- **체크리스트 진행 상태 (12/17 오후 기준)**
  - [x] 문서함 페이지 수 버그 원인 파악 및 수정(업로드·파이프라인·기존 문서 백필)
  - [x] 문서 이름 변경 API + 읽기 화면 더블클릭 편집
  - [x] 이름 변경 후 이어읽기 진행률 유지(저장 키/표시 이름 분리)
  - [x] 문서 API 소유자 확인(`DocumentAccessGuard`) 및 LLM API 로그인 필수화
  - [x] 단위 테스트 작성·통과, `ARCHITECTURE.md`·`ANALYTICS.md` 반영
  - [ ] 운영 배포 후 확인: 기존 문서 페이지 수 표시, 이름 변경 → 문서함 반영, 다른 계정으로 문서 접근 시 403

- **메모**
  - 메모·하이라이트 API(`UserDocNoteService`)는 원래 소유자를 확인하지만 거부 시 403이 아닌 400을 반환한다. 동작에는 문제가 없어 이번에는 그대로 두었다.
  - 프론트 lint에 `DocumentLibraryCard.tsx:93`(`set-state-in-effect`) 오류 1건이 남아 있으며, 이번 변경 전부터 있던 것이다.

#### 관련 파일

| 구분 | 경로 |
|------|------|
| 접근 제어 | `DocumentAccessGuard.java`, `DocumentUnauthorizedException.java`, `DocumentAccessDeniedException.java`, `DocumentExceptionHandler.java`, `SecurityConfig.java`(CORS PATCH) |
| 컨트롤러 | `DocumentPipelineController.java`, `DocumentController.java`, `CallLLMController.java` |
| 이름 변경 | `DocumentService.java`(`rename`, `recordTotalPages`), `Document.java`(`rename`, `updateTotalPages`, `getOriginalFilename`), `DocumentRenameRequest/Response.java` |
| 페이지 수 | `PdfTextExtractService.java`(`countPages`), `DocumentPipelineService.java`(Step 1), `DocumentHistoryService.java`(백필), `DocumentTranslationHistoryItemResponse.java` |
| 테스트 | `DocumentServiceRenameTest`, `PdfPageCountTest`, `DocumentAccessGuardTest` |
| FE 읽기 화면 | `EditableDocumentTitle.tsx`, `ReadHeader.tsx`, `readHeader.module.css`, `ReadList.tsx` |
| FE 문서함·공통 | `mydocument/page.tsx`, `DocumentLibraryCard.tsx`, `services/document.ts`, `lib/localStorage.ts`, `lib/analytics.ts` |
| 문서 | `docs/ARCHITECTURE.md`, `frontend/docs/ANALYTICS.md` |

> 논문 「구현·보안」: `permitAll` + 컨트롤러 단위 인가 구조에서 인가 누락(IDOR)이 생기기 쉽다는 점을 확인하고, 소유자 확인을 단일 컴포넌트(`DocumentAccessGuard`)로 모아 엔드포인트마다 같은 규칙(401/403/404)을 적용한 사례. 외부 LLM API를 비인증으로 호출할 수 있던 비용 노출 경로도 함께 차단했다.

> 결과: 사용자는 읽기 화면에서 논문 이름을 바로 바꿔 문서함에서 무엇을 읽고 있었는지 빠르게 알아볼 수 있고, 이름을 바꿔도 이어읽기 위치는 유지된다. 문서함 카드에 실제 페이지 수가 표시되며, 다른 사용자의 문서·원본 PDF·번역 결과에는 더 이상 접근할 수 없다.

---

### 2026-12-18 (프론트 — 읽기 모드 상태·전환 UI, 선택 모드 저장)

- **배경**: 로드맵 2.1의 첫 단계. 문장마다 영어와 한국어를 번갈아 읽는 구조에서 벗어나 **한 언어로 이어 읽을 수 있도록** 읽기 모드를 도입한다. 헤더에는 이미 `전체 / 한글 / 영어` 필터가 있었지만, 선택값이 저장되지 않아 새로고침하면 매번 `전체`로 돌아갔다. 비슷한 토글을 하나 더 두는 대신 이 필터를 읽기 모드로 대체했다.

#### 읽기 모드

| 모드 | 헤더 표시 | 화면 | 기존 필터 |
|------|-----------|------|-----------|
| `translation` (기본값) | 번역 | 한국어 번역만 | 한글 |
| `source` | 원문 | 영어 원문만 | 영어 |
| `pair` | 문장 쌍 | 원문과 번역을 문장마다 함께 | 전체 |

- **상태 훅 `useReadMode`**: `useSyncExternalStore` 기반. 서버 렌더링과 hydration 중에는 기본 모드를 쓰고, 이후 저장된 모드로 바꿔 마크업 불일치를 막는다.
- **저장**: `localStorage`의 `scholardot-read:mode`. 문서별 설정이 아닌 사용자 취향으로 보고 모든 문서가 공유한다. 저장된 값이 잘못되었으면 기본 모드를 쓰고, 저장이 막힌 환경에서도 전환은 동작한다.
- **전환 UI `ReadModeToggle`**: `headerToggle.tsx`를 대체. `role="group"`·`aria-pressed`, 키보드 포커스 표시, 모드 설명 툴팁, 다크 모드 색상을 추가했다.
- **검색**: 기존 필터와 같이 현재 모드에서 보이는 언어만 검색한다.
- **GA4**: `read_filter_change`를 `read_mode_change`(`from`, `to`, `documentId`)로 대체. 같은 모드를 다시 누르면 기록하지 않는다.

#### 검증

- `tsc --noEmit`, 변경 범위 ESLint(오류 0건), 프로덕션 빌드 통과.
- 헤드리스 Chrome, 체험 모드(36문장)에서 확인: 모드별 표시 언어, 새로고침 후 모드 유지, 잘못된 저장값 처리, 저장 차단 시 전환, 모드별 검색, 이벤트 속성. 콘솔 오류 없음.

- **체크리스트 진행 상태 (12/18 기준)**
  - [x] 읽기 모드 상태 훅 + `localStorage` 저장
  - [x] 헤더 전환 UI
  - [x] `read_mode_change` 이벤트 및 `ANALYTICS.md` 반영
  - [ ] 번역·원문 모드에서 문장별로 다른 언어 펼치기 (12/19~20)
  - [ ] `병렬(2열)` 모드 추가 (12/21)
  - [ ] 모드 전환 시 읽던 위치 유지, 실제 문서에서 형광펜·메모 회귀 점검 (12/22)

- **메모**
  - 병렬 모드는 렌더링이 준비되는 12/21에 버튼을 추가한다. 동작하지 않는 버튼을 먼저 노출하지 않기 위해서다.
  - 헤더 폭 1280px 이하에서 로고와 페이지 컨트롤이 겹친다. 이번 변경 전부터 있던 문제로, 같은 날 태블릿 레이아웃 작업에서 해결했다(아래 항목).

#### 관련 파일

| 구분 | 경로 |
|------|------|
| 상태 훅 | `frontend/app/hooks/useReadMode.ts` |
| 헤더 UI | `ReadModeToggle.tsx`(기존 `headerToggle.tsx` 대체), `ReadHeader.tsx`, `readHeader.module.css` |
| 읽기 화면 | `ReadList.tsx` |
| 이벤트 | `frontend/lib/analytics.ts`, `frontend/docs/ANALYTICS.md` |

> 결과: 읽기 화면이 번역 중심으로 열리고, 사용자가 고른 모드는 새로고침하거나 다른 문서를 열어도 유지된다. 어떤 모드에서 어떤 모드로 바꾸는지 GA4로 측정해 기본 모드를 정하는 근거로 쓸 수 있다.

---

### 2026-12-18 (추가 — 읽기 화면 태블릿 레이아웃)

- **배경**: 패드로 논문을 읽는 사용자를 위해 태블릿 세로(768×1024)까지 읽기 화면을 지원한다. 기존 화면은 이 크기에서 헤더 요소가 서로 겹쳤고, 고정 사이드바(226px)와 본문 여백(좌우 120px) 때문에 본문 폭이 약 300px에 그쳤다.
- **범위**: 읽기 화면 레이아웃만 다룬다. 터치 조작과 다른 화면은 포함하지 않는다.

#### 변경 내용 (기준 폭 1024px 이하)

- **사이드바**: 기본으로 닫아 두고, 열면 본문 위에 겹쳐 띄운다. 본문 폭이 바뀌지 않으므로 여닫아도 읽던 위치가 유지된다.
  - 바깥 영역 탭, Esc, 헤더 버튼으로 닫는다. 「마지막 위치 이어 읽기」와 복습 큐 항목을 누르면 이동 후 자동으로 닫힌다.
  - 페이지 썸네일을 눌렀을 때는 닫지 않는다. 더블클릭으로 원본 PDF를 여는 동작을 유지하기 위해서다.
  - PC와 태블릿의 열림 상태를 따로 관리하고, hydration 전에는 CSS로 숨겨 깜빡임을 막는다(`useMediaQuery`).
- **본문**: 좌우 여백을 최소 40px로 줄이고, 한 줄 폭은 최대 800px로 제한한다.
- **헤더**: 절대 위치 배치를 flex로 변경. 태블릿에서는 로고를 아이콘만 표시한다. 1280px 이하 PC에서 로고와 페이지 컨트롤이 겹치던 문제도 함께 해결했다.
- **높이**: `100dvh`를 적용해 태블릿 브라우저의 주소창에 화면 아래쪽이 가려지지 않게 했다.
- **접근성**: 사이드바 버튼에 `aria-label`·`aria-expanded`를 추가하고, Esc로 닫으면 포커스를 버튼으로 되돌린다.

#### 검증

- 헤드리스 Chrome, 체험 모드: 768·820·1024·1025·1280·1440·1920px에서 헤더 겹침과 본문 가로 넘침 없음.
- 768px 본문 폭 약 300px → 673px(스크롤바 포함 측정).
- `tsc --noEmit`, 변경 범위 ESLint(오류 0건), 프로덕션 빌드 통과.

- **체크리스트**
  - [x] 읽기 화면 태블릿 레이아웃
  - [ ] 실제 패드에서 확인(주소창 높이, 화면 회전, 터치 스크롤)
  - [ ] 터치 조작 대안: 더블클릭·우클릭·hover·텍스트 선택
  - [ ] 새 문서·문서함·계정 화면 점검

#### 관련 파일

| 구분 | 경로 |
|------|------|
| 화면 폭 훅 | `frontend/app/hooks/useMediaQuery.ts` |
| 헤더 | `ReadHeader.tsx`, `readHeader.module.css` |
| 읽기 화면 | `ReadList.tsx`, `readList.module.css` |

> 결과: 태블릿 세로 화면에서 본문이 화면 폭 대부분을 차지하고, 페이지 목록·검색·복습 큐는 필요할 때만 열어 쓴다.

---

### 2026-12-19 (프론트 — 번역·원문 중심 모드 렌더링, 클릭 시 다른 언어 펼침)

- **배경**: 로드맵 12/19~20 작업. 12/18에 모드 전환은 되었지만 번역·원문 모드는 문장 쌍 화면에서 한쪽 언어만 숨긴 상태였다. 문장마다 구분선과 넓은 간격이 남아 이어 읽기 어려웠고, 막히는 문장의 다른 언어를 보려면 모드를 바꿔야 했다.

#### 변경 내용

- **이어 읽기 화면**: 번역·원문 모드에서 문장 사이 구분선을 없애고 간격을 좁혔다. 본문 글자색도 보조 텍스트용 회색·남색 대신 본문용 색으로 바꿨다.
- **다른 언어 펼치기**: 문장을 클릭하면 바로 아래에 다른 언어가 펼쳐지고, 다시 클릭하면 접힌다. 여러 문장을 동시에 펼칠 수 있으며, 모드를 바꾸면 모두 접힌다.
  - 드래그로 텍스트를 선택한 직후의 클릭은 펼치기로 처리하지 않는다.
  - 키보드·스크린리더용으로 본문 오른쪽에 `EN`/`KO` 버튼을 둔다(`aria-expanded`). PC에서는 hover·포커스 시, 터치 기기에서는 항상 보인다. 폭 640px 이하에서는 숨긴다.
- **형광펜 조작 변경**: 번역·원문 모드에서는 클릭이 펼치기로 바뀌었다. 형광펜은 드래그 선택, 우클릭, 펼친 영역의 「번역/원문 형광펜 칠하기」 버튼으로 칠한다. 버튼은 우클릭이 없는 터치 기기를 위한 것이다. 문장 쌍 모드는 기존처럼 클릭으로 칠한다.
- **복습 큐**: 현재 모드에서 숨겨진 언어에 칠한 형광펜으로 이동하면 해당 문장을 자동으로 펼친다.
- **검색**: 본문 언어만 검색하는 규칙을 유지하고, 펼친 쪽에는 검색어를 표시하지 않는다(결과 수와 표시가 어긋나지 않도록).
- **GA4**: `read_alt_language_open`(`mode`, `docUnitId`) 추가. 사용자가 직접 펼칠 때만 기록한다.
- **구조**: `ReadList.tsx`에 모드별로 반복되던 문장 렌더링을 `SentenceText` / `SentencePairView` / `ContinuousView`로 분리했다.

#### 검증

- `tsc --noEmit`, 변경 범위 ESLint(오류 0건), 프로덕션 빌드 통과.
- 헤드리스 Chrome, 체험 모드(36문장): 펼치기·접기, 드래그 선택, 키보드 조작, 형광펜(드래그·우클릭·버튼), 검색 표시, 복습 큐 이동, 문장 쌍 모드의 기존 동작 확인. 1440·1024·768·390px에서 본문 가로 넘침 없음. 콘솔 오류 없음.
- 로그인한 실제 문서와 실제 터치 기기에서는 확인하지 않았다.

- **체크리스트 진행 상태 (12/19 기준)**
  - [x] 번역·원문 모드에서 문장별로 다른 언어 펼치기
  - [x] `read_alt_language_open` 이벤트 및 `ANALYTICS.md` 반영
  - [ ] `병렬(2열)` 모드 추가 (12/21)
  - [ ] 모드 전환 시 읽던 위치 유지, 실제 문서에서 형광펜·메모 회귀 점검 (12/22)

#### 관련 파일

| 구분 | 경로 |
|------|------|
| 문장 렌더링 | `frontend/app/components/read/readList/` — `SentenceText.tsx`, `SentencePairView.tsx`, `ContinuousView.tsx` |
| 읽기 화면 | `ReadList.tsx`, `readList.module.css` |
| 이벤트 | `frontend/lib/analytics.ts`, `frontend/docs/ANALYTICS.md` |

> 결과: 한 언어로 끊김 없이 읽다가 막히는 문장만 그 자리에서 다른 언어로 확인할 수 있다. 다른 언어를 얼마나 자주 열어 보는지도 GA4로 측정할 수 있다.

---

### 2026-12-19 (추가 — 영어 원문 띄어쓰기 수정, 기본 읽기 모드를 문장 쌍으로 변경)

- **배경**: 원문 중심 모드를 확인하다가 영어 단어가 잘못 띄어지는 문제를 발견했다(`original` → `or iginal`, `their` → `the ir`). 원문이 함께 나오는 문장 쌍을 기본 모드로 바꾸면서 먼저 수정했다.

#### 변경 내용

- **원인**: PDF 추출 중 공백이 사라진 텍스트를 복구하는 `fixLineText`가 `the`·`for`·`or` 등을 단어 안에서도 찾아 분리했다.
- **단어 분리**: 알파벳이 20자 이상 붙은 덩어리에만 적용하고, 오탐이 많은 `and`·`or`는 제외했다. 대신 `findthat`처럼 짧게 붙은 단어는 복구하지 않는다.
- **숫자**: `12,000`이 `12, 000`으로 벌어지지 않도록 천 단위 쉼표를 유지한다.
- **기본 읽기 모드**: `번역` → `문장 쌍`. 헤더 버튼 순서도 문장 쌍 · 번역 · 원문으로 바꿨다. 사용자가 이미 고른 모드가 저장되어 있으면 그 모드를 따른다.

#### 검증

- `node_modules` 문서에서 뽑은 영어 소문자 단어 6,610개 중 잘못 나뉘는 단어: 500개 → 6개(모두 코드 식별자가 붙은 긴 덩어리).
- `tsc --noEmit`, 변경 범위 ESLint(오류 0건), 프로덕션 빌드 통과. 헤드리스 Chrome 체험 모드에서 첫 진입 모드, 저장된 모드 유지, 원문 표시 확인.

#### 관련 파일

| 구분 | 경로 |
|------|------|
| 띄어쓰기 보정 | `frontend/app/components/read/MixedTextWithMath.tsx` |
| 읽기 모드 | `frontend/app/hooks/useReadMode.ts`, `ReadModeToggle.tsx` |

> 결과: 영어 원문이 원래 띄어쓰기대로 표시되고, 번역이 끝나 읽기 화면에 처음 들어가면 원문과 번역을 함께 보여 준다.

---

### 2026-12-19 (백엔드·프론트 — 문단 정보 제공, 복잡도 점수 v1 제거, 띄어쓰기 규칙 완화)

- **배경**: 로드맵 「열린 질문」 두 건을 정리했다. 문단 정보는 프런트에서 추정하지 않고 백엔드가 제공하고(12/24 문단 묶음 렌더링의 준비), 복잡도 점수 v1은 예상 읽기 시간으로 대체되어 제거한다.

#### 문단 정보

- **감지 방식**: PDFBox `PDFTextStripper`의 문단 감지(들여쓰기·줄간격)를 사용한다. 문단 시작 위치에 표시 문자를 넣어 추출하고, 문장을 나눈 뒤 제거한다.
- **`SentenceSplitter`**: `DocumentPipelineService`의 문장 분할을 분리하고 문장마다 페이지와 문단 번호를 붙인다.
  - 문장 중간의 문단 표시는 무시한다(수식·단 나눔으로 인한 오탐).
  - 페이지 첫 문장이 소문자로 시작하면 앞 페이지 문단의 연속으로 본다.
- **저장·응답**: `doc_units.paragraph_index`(nullable) 추가, `translation-pairs` 응답에 `paragraphIndex` 추가. 이전에 처리한 문서는 null이다.
- **문단 수 집계 수정**: 구조 분석은 빈 줄로 문단을 셌지만 PDFBox는 문단 사이에 빈 줄을 넣지 않아 값이 맞지 않았다. 같은 감지 방식으로 통일했고, 이전 문서에도 적용된다.

#### 복잡도 점수 v1 제거

- `ComplexityScoreCalculator`, `DocumentComplexityScore`, `scholardot.complexity.*` 설정, 구조 분석 응답의 `complexity`, 상세 분석의 점수 카드를 삭제했다.

#### 영어 띄어쓰기

- 대소문자 경계와 문자·숫자 경계를 무조건 띄우던 규칙을 `The`·`We` 등 문장 첫 단어와 `Table1`·`2020and`처럼 정해진 단어로 한정했다. `F1`, `A100`, `BM25`, `KaTeX`, `LLMs`가 원래대로 표시된다.

#### 검증

- 실험용 PDF 6개(1~16쪽): 문장 분할 결과가 변경 전과 모두 동일해 번역 입력에 영향이 없다.

| PDF | 문장 | 기존 문단 수(Windows) | 변경 후 |
|-----|------|-----------|---------|
| 03page | 105 | 340 | 18 |
| 05page | 186 | 664 | 30 |
| 10page | 380 | 1,526 | 54 |
| 16page | 1,031 | 2,239 | 156 |

- 백엔드 문서 관련 단위 테스트 30건 통과(신규 6건). 프론트 `tsc`, 프로덕션 빌드, 체험 모드 브라우저 검증 통과.
- 실제 DB와 연결한 업로드 → 번역 흐름은 확인하지 않았다.

- **한계**: 마침표 없는 제목은 기존처럼 다음 문장에 붙고, 목차·각주·여백 문구는 문단이 정확하지 않을 수 있다.

#### 관련 파일

| 구분 | 경로 |
|------|------|
| 문장·문단 분리 | `SentenceSplitter.java`, `PdfTextExtractService.java`, `DocumentPipelineService.java` |
| 저장·응답 | `docUnitsEntity.java`, `DocumentTranslationPairResponse.java` |
| 구조 분석 | `DocumentStructureAnalysisService.java`, `DocumentAnalysisSummary.tsx` |
| 띄어쓰기 | `MixedTextWithMath.tsx` |
| 테스트 | `SentenceSplitterTest.java`, `PdfParagraphMarkTest.java` |

> 결과: 읽기 화면이 문단 단위로 문장을 묶을 수 있는 데이터를 갖췄고, 의미를 해석하기 어려웠던 복잡도 점수 대신 예상 읽기 시간만 남았다.
