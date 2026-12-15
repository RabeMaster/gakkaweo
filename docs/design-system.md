# UI/UX Design System - Neo-Brutalism Style Guide

본 프로젝트의 프론트엔드는 아래의 네오 브루탈리즘(Neo-Brutalism) 디자인 원칙을 엄격하게 준수한다.

## 목차

1. [핵심 원칙](#1-core-principles-핵심-원칙)
2. [Tailwind Config](#2-tailwind-config-필수-확장-설정)
3. [상호작용](#3-interactive-states-상호작용)
4. [색상 규정](#4-color-palette-색상-규정)
5. [다크모드](#5-dark-mode-다크모드)
6. [타이포그래피](#6-typography-타이포그래피)
7. [레이아웃](#7-layout-레이아웃)
8. [페이지 구성](#8-페이지-구성)
9. [로그인 프로바이더 색상](#9-로그인-프로바이더-색상)
10. [컴포넌트 규칙](#10-컴포넌트-규칙) - 버튼, 입력창, 카드, 다이얼로그, 푸터, 랭킹, 모달, 프로필, 추측 피드백, 추측 기록, 힌트, 어드민
11. [반응형](#11-반응형-responsive)

---

## 기술 스택

- React + React Router + TypeScript
- Zustand (상태 관리)
- Tailwind CSS (스타일링)
- Vite (빌드)
- Pretendard (폰트)
- shadcn/ui 사용하지 않음 - Tailwind 직접 스타일링

## 1. Core Principles (핵심 원칙)

- **둥근 모서리 금지:** 모든 컴포넌트(버튼, 카드, 입력창)의 모서리는 직각(`rounded-none`)을 기본으로 한다.
- **두꺼운 테두리:** 모든 주요 요소는 굵은 테두리(`border-4 border-black` 또는 `border-2 border-black`)를 가져야 한다.
- **오프셋 그림자 (Hard Shadow):** 블러(Blur)가 들어간 부드러운 그림자는 절대 사용하지 않는다. 그림자는 오직 X, Y축으로 딱 떨어지는 솔리드 컬러이다.
- **폰트:** 항상 'Pretendard'를 사용하며, 제목과 수치 등은 가장 두꺼운 굵기(`font-black` 또는 `font-extrabold`)를 적극 사용한다.

## 2. Tailwind Config (필수 확장 설정)

```javascript
theme: {
  extend: {
    fontFamily: {
      sans: ['Pretendard', 'system-ui', 'sans-serif'],
    },
    boxShadow: {
      'brutal': '6px 6px 0px 0px rgba(0,0,0,1)',
      'brutal-sm': '3px 3px 0px 0px rgba(0,0,0,1)',
      'brutal-hover': '2px 2px 0px 0px rgba(0,0,0,1)',
      'brutal-sm-hover': '1px 1px 0px 0px rgba(0,0,0,1)',
    },
  },
}
```

### 다크모드 그림자

다크모드에서는 그림자 색상을 흰색으로 전환한다. CSS 변수 또는 별도 유틸리티로 처리:

```javascript
boxShadow: {
  'brutal-dark': '6px 6px 0px 0px rgba(255,255,255,1)',
  'brutal-dark-sm': '3px 3px 0px 0px rgba(255,255,255,1)',
  'brutal-dark-hover': '2px 2px 0px 0px rgba(255,255,255,1)',
  'brutal-dark-sm-hover': '1px 1px 0px 0px rgba(255,255,255,1)',
},
```

## 3. Interactive States (상호작용)

버튼 등 클릭 가능한 요소는 반드시 아래의 Hover/Active 상태를 구현하여 '물리적인 버튼이 눌리는' 타격감을 줘야 한다.
**translate 거리 = base shadow - hover shadow** 원칙을 지켜야 그림자 밖으로 오버슈트하지 않는다.

### md/lg 버튼 (shadow-brutal, 6px)

| 상태           | 클래스                                                                                        |
| -------------- | --------------------------------------------------------------------------------------------- |
| 기본           | `shadow-brutal`                                                                               |
| Hover          | `hover:shadow-brutal-hover hover:translate-x-1 hover:translate-y-1`                           |
| Active (Click) | `active:shadow-none active:translate-x-1.5 active:translate-y-1.5`                            |
| Disabled       | `opacity-50 cursor-not-allowed pointer-events-none translate-x-0 translate-y-0` (그림자 유지) |
| Loading        | `opacity-70 cursor-wait shadow-brutal animate-pulse`                                          |

### sm 버튼 (shadow-brutal-sm, 3px)

| 상태           | 클래스                                                                                        |
| -------------- | --------------------------------------------------------------------------------------------- |
| 기본           | `shadow-brutal-sm`                                                                            |
| Hover          | `hover:shadow-brutal-sm-hover hover:translate-x-0.5 hover:translate-y-0.5`                    |
| Active (Click) | `active:shadow-none active:translate-x-[3px] active:translate-y-[3px]`                        |
| Disabled       | `opacity-50 cursor-not-allowed pointer-events-none translate-x-0 translate-y-0` (그림자 유지) |
| Loading        | `opacity-70 cursor-wait shadow-brutal-sm animate-pulse`                                       |

모든 상태 전환에는 `transition-all duration-100`을 적용하여 부드러운 전환을 준다.

### 터치 디바이스 hover 보호 (Tailwind v4)

Tailwind v4는 `hover:` 변형을 `@media (hover: hover)` 안에 래핑한다. 터치 디바이스에서는 hover 상태가 발화하지 않으며, `active:` 상태가 press 피드백을 제공한다.

- `@custom-variant hover (&:hover);` 등으로 hover 보호를 무력화하지 않는다
- `group-hover:`로만 표시되는 요소는 터치 디바이스에서 보이지 않으므로, hover-only 힌트에 의존하지 않는다
- 모바일에서 반드시 보여야 하는 요소는 `opacity-100 md:opacity-0 md:group-hover:opacity-100` 패턴 사용

### 공용 훅/컴포넌트

| 이름              | 경로                              | 용도                                                                 |
| ----------------- | --------------------------------- | -------------------------------------------------------------------- |
| `useClickOutside` | `shared/hooks/useClickOutside.ts` | click-outside 닫기. `disabled`, `excludeRefs` 옵션                   |
| `SkeletonRow`     | `shared/ui/SkeletonRow.tsx`       | 로딩 스켈레톤. `height`, `className` props                           |
| `MobileSideSheet` | `shared/ui/MobileSideSheet.tsx`   | 모바일 전용 오른쪽 드로어. 플로팅 트리거 + 슬라이드 인/아웃 + 백드롭 |
| `DefaultAvatar`   | `shared/ui/DefaultAvatar.tsx`     | 기본 프로필 아바타. `size?: "sm" \| "md" \| "lg"` (default `"sm"`)   |
| `ConfirmDialog`   | `shared/ui/ConfirmDialog.tsx`     | 확인/취소 다이얼로그. Dialog 래핑, `whitespace-pre-line` 메시지 지원 |
| `useEscapeStack`  | `shared/hooks/useEscapeStack.ts`  | Escape 키 스택. Dialog/MobileSideSheet 공유, 최상위만 처리           |

## 4. Color Palette (색상 규정)

### 유사도 피드백 색상 (HSL 그라데이션)

퍼센트만 표시하며, 0%~100% 구간에서 HSL hue를 선형 보간하여 연속적으로 색상이 변한다.
라벨 텍스트 없이 색상만으로 피드백을 전달한다. `inline style`로 적용 (Tailwind 클래스 아님).

```
hue = (similarity / 100) × 120
배경: hsl(hue, 80%, 45%)
텍스트: 항상 #ffffff
```

**예외 - 프로그래스 바**: 텍스트가 채워진 영역(색상)과 빈 영역(gray)에 걸치므로 `#ffffff` 고정 시 라이트 모드 빈 영역에서 시인성 저하. `text-black dark:text-white` Tailwind 클래스 사용.

| 유사도 | hue  | 시각적 색상 |
| ------ | ---- | ----------- |
| 0%     | 0°   | 빨강        |
| 25%    | 30°  | 주황        |
| 50%    | 60°  | 노랑        |
| 75%    | 90°  | 연두        |
| 100%   | 120° | 초록        |

유사도 색상은 라이트/다크모드 공통으로 사용한다.

### 기본 색상

| 용도           | 라이트모드                    | 다크모드            |
| -------------- | ----------------------------- | ------------------- |
| 배경           | `bg-white`                    | `dark:bg-gray-950`  |
| 텍스트         | `text-black`                  | `dark:text-white`   |
| 테두리         | `border-black`                | `dark:border-white` |
| 카드/섹션 배경 | `bg-indigo-50` 등 연한 파스텔 | `dark:bg-gray-900`  |
| 주요 액션 버튼 | 원색 배경 + `text-black`      | 동일                |

## 5. Dark Mode (다크모드)

- Tailwind `darkMode: 'class'` 전략 사용
- 기본값: 브라우저 시스템 설정 따름 (`prefers-color-scheme`)
- 수동 토글: 헤더에 라이트/다크 스위치 배치, `localStorage`에 저장
- 테두리/그림자 색상 반전: `border-black` <-> `dark:border-white`, 그림자도 동일

## 6. Typography (타이포그래피)

| 용도        | 클래스                                     |
| ----------- | ------------------------------------------ |
| 페이지 제목 | `text-2xl md:text-4xl font-black`          |
| 섹션 제목   | `text-xl md:text-2xl font-extrabold`       |
| 유사도 수치 | `text-3xl font-black tabular-nums`         |
| 본문        | `text-base font-medium`                    |
| 보조 텍스트 | `text-sm text-gray-600 dark:text-gray-400` |

수치 표시에는 `tabular-nums`로 숫자 정렬을 맞춘다.

## 7. Layout (레이아웃)

- **반응형**: mobile-first. `md:` (768px) breakpoint 기준. 접두사 없는 클래스 = 모바일, `md:` = 데스크톱
- **최대 너비**: 게임 영역은 `max-w-2xl` 또는 `max-w-3xl` 중앙 정렬
- **간격**: Tailwind 기본 spacing 사용 (`p-4`, `gap-4`, `space-y-4` 등)
- **어드민**: `/admin`은 데스크톱 전용 (반응형 미적용)

## 8. 페이지 구성

| 페이지            | 경로       | 설명                                                                  |
| ----------------- | ---------- | --------------------------------------------------------------------- |
| 게임              | `/`        | 추측 입력, 유사도 결과, 히스토리, 힌트 마스크, 랭킹 패널 (좌측)       |
| 로그인            | `/login`   | 소셜 로그인 + 로컬 로그인 2컬럼 + 회원가입 다이얼로그                 |
| 마이페이지        | `/mypage`  | 프로필 이미지 업로드/삭제, 닉네임 확인 (✏️ 편집), 회원 탈퇴           |
| 어드민            | `/admin`   | 사이드바+탭 레이아웃 (대시보드/문장/사용자/시스템). ROLE_ADMIN만 접근 |
| 개인정보 처리방침 | `/privacy` | 개인정보 수집/이용/보호 방침                                          |
| 서비스 이용약관   | `/terms`   | 서비스 이용 조건 및 규정                                              |

## 9. 로그인 프로바이더 색상

각 프로바이더의 공식 브랜드 가이드라인을 준수한다. 로컬 계정은 중립 색상 사용.

| 프로바이더 | 라이트 배경 | 다크 배경  | 텍스트 (라이트) | 텍스트 (다크) |
| ---------- | ----------- | ---------- | --------------- | ------------- |
| 카카오     | `#FEE500`   | `#FEE500`  | `#191919`       | `#191919`     |
| Google     | `#FFFFFF`   | `#131314`  | `#1F1F1F`       | `#E3E3E3`     |
| 네이버     | `#03C75A`   | `#03C75A`  | `#FFFFFF`       | `#FFFFFF`     |
| 가까워     | `gray-200`  | `gray-700` | `black`         | `white`       |

- 카카오/네이버는 라이트/다크 공통 배경 (브랜드 색상이 양쪽 모드에서 충분한 대비 제공)
- Google만 다크모드 전용 배경 (`#131314`) 사용 - 공식 Sign-In 다크 테마 기준
- 가까워(로컬 계정)는 중립 gray + 가까워 로고 SVG 아이콘 (ㄱ/ㄲ 눈 + 원형 입)
- hover 시 배경색 변화 없음 (neo-brutalism 그림자 + translate 상호작용으로 통일)

## 10. 컴포넌트 규칙

### 버튼

```
기본: border-4 border-black bg-{color} shadow-brutal rounded-none font-bold
      px-6 py-3 transition-all duration-100
호버: hover:shadow-brutal-hover hover:translate-x-1 hover:translate-y-1
클릭: active:shadow-none active:translate-x-1.5 active:translate-y-1.5
비활성: disabled:opacity-50 disabled:cursor-not-allowed disabled:pointer-events-none
        disabled:shadow-none disabled:translate-x-0 disabled:translate-y-0
```

### 입력창

```
공통: border-4 border-black rounded-none bg-white dark:bg-gray-900 font-medium
      focus:outline-none focus:ring-0 focus:border-indigo-500 dark:focus:border-indigo-400
      placeholder:text-gray-400
md(기본): shadow-brutal px-4 py-3 text-lg
sm: shadow-brutal-sm px-3 py-1.5 text-sm
```

- `Input` 컴포넌트는 `size?: "sm" | "md"` prop을 받는다 (default `"md"`)
- 어드민 폼 필드 등 컴팩트 컨트롤에는 `size="sm"` 사용 (옆 select/Button-sm과 그림자 3px로 일치)
- 게임/마이페이지/로그인 등 기본 입력은 `size="md"` (별도 지정 불필요)

### 카드

```
border-4 border-black dark:border-white rounded-none shadow-brutal
dark:shadow-brutal-dark bg-white dark:bg-gray-900 p-6
```

### 다이얼로그

공용 컴포넌트 `shared/ui/Dialog.tsx`. 모든 다이얼로그/모달은 이 컴포넌트를 사용한다. `createPortal(document.body)`로 렌더링되어 부모 CSS 간섭 없음.

```
백드롭: fixed inset-0 z-50 bg-black/40
패널: border-4 border-black dark:border-white bg-white dark:bg-gray-900
      shadow-brutal max-h-[85vh] flex flex-col
헤더: border-b-4 px-6 py-5 (제목 + 닫기 X 버튼)
콘텐츠: px-6 py-5 overflow-y-auto flex-1
푸터: border-t-4 px-6 py-4 flex gap-3 (footer prop이 있을 때만)
```

**Props**:

| prop           | 타입         | 기본값       | 설명                                                       |
| -------------- | ------------ | ------------ | ---------------------------------------------------------- |
| `isOpen`       | `boolean`    | `true`       | `false`이면 null 반환. 부모에서 조건부 렌더링 시 생략 가능 |
| `onClose`      | `() => void` | 필수         | Escape/click-outside/X 버튼에 연결                         |
| `title`        | `string`     | 필수         | 헤더에 표시. `aria-labelledby` 자동 연결 (`useId()`)       |
| `children`     | `ReactNode`  | 필수         | 콘텐츠 영역                                                |
| `footer`       | `ReactNode`  | -            | 없으면 푸터 미렌더. 버튼 조합 전달                         |
| `maxWidth`     | `string`     | `"max-w-sm"` | 패널 최대 너비 (`max-w-md`, `max-w-lg` 등)                 |
| `disableClose` | `boolean`    | `false`      | 로딩 중 Escape/click-outside/X 차단                        |
| `className`    | `string`     | `""`         | 패널에 추가 클래스                                         |

**기능**: Escape 키 (`useEscapeStack` - 최상위만 처리, `disableClose` 시 no-op), click-outside (백드롭 `onMouseDown`), body scroll lock (모듈 레벨 카운터 + scrollbar width `paddingRight` 보상), `role="dialog" aria-modal="true" aria-labelledby`

**닫기(X) 버튼**: `border-4 shadow-brutal-sm` sm 상호작용. `disableClose` 시 `opacity-50 cursor-not-allowed`

### 푸터

```
border-t-4 border-black dark:border-white bg-white dark:bg-gray-950
max-w-6xl mx-auto px-6 py-6 flex items-center justify-between
```

- 좌측: `© 2026 가까워` (`text-sm font-bold text-gray-600 dark:text-gray-400`)
- 우측: 이용약관, 개인정보처리방침 (내부 Link), GitHub, Blog (외부 `<a>` target="\_blank")
- 링크: `text-sm font-bold text-gray-600 dark:text-gray-400 hover:text-black dark:hover:text-white transition-colors`
- Layout: `flex flex-col min-h-screen` + `<main>` `flex-1` (스티키 푸터)

### 랭킹 패널

- **1/2/3등 액센트**: `box-shadow: inset 4px 0 0 0` CSS 변수 (`--rank-1-accent`, `--rank-2-accent`, `--rank-3-accent`). 다크모드 변수 자동 전환
- **1등 shine**: `rank-shine` 애니메이션 (행 전체를 훑는 반짝임, 4s linear)
- **1등 배지**: 트로피 SVG 아이콘 (`text-black`)
- **배지 색상**: 1등=`yellow-400/300`, 2등=`slate-300/400`, 3등=`amber-600/500 text-white`. 4+등=`gray-200/700`
- **라이브 인디케이터**: `live-pulse` 애니메이션 (초록 펄스 도트) + `sseConnectionCount` (Zustand store, HEARTBEAT 기반)
- **재생/정지 버튼**: `border-2 shadow-brutal-sm-hover w-7 h-7`. 호버 시 `-top-7 right-0` 우측 기준 툴팁 (재생/정지)
- **장애 안내**: 마지막 정상 목록, 노란 상태 표시, 지연 문구, '다시 시도' 버튼을 제공한다.  
  최초 조회 실패는 '참여자 수 확인 중'으로 표시한다.
- **동작 줄이기**: `prefers-reduced-motion` 설정에 따라 반짝임과 자동 스크롤, 클리어 효과를 줄인다.
- **결과 공유 / 복사**: `결과 복사` 오른쪽에 같은 크기의 `결과 공유` 버튼을 배치한다. 복사는 공유창 없이 바로 실행한다.
  두 버튼은 처리 중 함께 비활성화하고, 결과는 토스트로 안내한다.
  문구는 제목, 시도 횟수, 최고 유사도, 도전 안내를 줄바꿈으로 구분한다.
  공유와 복사의 링크는 접속 주소와 무관하게 `https://gakkaweo.r4b2.xyz/`로 고정한다.
  기본 공유가 실패하면 클립보드에 복사한다. 사용자가 공유를 취소하면 복사하지 않는다.

  클립보드 복사도 실패하거나 지원하지 않으면 숨긴 임시 입력란으로 복사하고 바로 제거한다.

### 플레이 방법 모달

- 공용 `Dialog` 컴포넌트 사용 (`maxWidth="max-w-lg"`, footer 없음)
- 최초 방문 시 자동 표시 (localStorage `help_modal_shown`). 닫으면 재표시 안 함
- "플레이 방법" 버튼으로 언제든 재열람 (`border-2 bg-yellow-300 text-xs font-black`)
- 섹션 간 `border-t-2 border-gray-200 dark:border-gray-800` 구분선
- AI 유사도 설명: 의미 기반 측정, 글자 매칭 아님 (예시 포함)
- 클리어 후 계속 플레이 가능 안내 (left-accent 콜아웃, `<ul><li>` 구조)
- 랭킹 안내: 유사도 우선. 100% 동점자는 먼저 달성한 순서.  
  그 미만 동점자는 최고 기록 달성까지의 시도 횟수, 달성 시각 순서.
- 플레이 방법 번호 리스트: `<ol>` 내 노란 배지에 1~5 숫자

### 설정 모달

- 공용 `Dialog` 컴포넌트 사용 (footer 없음). 닫을 때 재생 중 사운드 정지
- **테마**: 라이트/다크/시스템 3버튼 토글. 활성 = `bg-black text-white`
- **사운드 볼륨**: `input[type=range]` 슬라이더 (`accent-yellow-400`). localStorage `sound_volume` (기본 0.7, 범위 0~1). 상수: `shared/config/sound.ts`. 0이면 🔇, 그 외 🔊
- **볼륨 아이콘 mute 토글**: 🔊/🔇 아이콘은 `border-2 shadow-brutal-sm-hover w-7 h-7` 버튼. 클릭 시 mute 토글, 이전 볼륨은 localStorage `sound_last_volume`에 보존(0 초과 값만 저장). 접근성: `aria-label` 동적 전환 + `aria-pressed`
- **사운드 테스트**: 런치패드 버튼 (`border-2 shadow-brutal-sm`). 색상별 구분 (클리어=green-400, 실패=red-400). 기존 재생 중 사운드 정지 후 새로 재생. 음소거 시 disabled

### 계정 관리 (마이페이지)

- 로그아웃 버튼은 공용 `Button`, 확인창은 `ConfirmDialog`를 사용한다.
- 비밀번호 변경은 공용 `Dialog`와 라벨이 있는 비밀번호 입력창으로 구성한다.
- 비밀번호 안내는 “8자 이상”, 길이 초과 오류는 “비밀번호가 너무 깁니다. 더 짧게 입력해 주세요.”처럼 쉽게 쓴다. 화면에는 인코딩/바이트 단위나 한글/영문별 최대 길이를 설명하지 않는다.

### 프로필 이미지 (마이페이지)

- **프로필 이미지 클릭** -> 팝오버(변경/삭제) 표시
- **변경**: hidden `<input type="file" accept="image/*">` -> 크롭 모달 -> 256×256 WebP 리사이징 -> 서버 업로드
- **삭제**: ConfirmDialog 확인 후 서버 삭제 -> 기본 아바타 복원
- **크롭 모달**: `react-easy-crop` - `aspect={1}`, `cropShape="rect"` (직각, 네오브루탈리즘). 줌 슬라이더 1.0~10.0
- **팝오버**: `border-4 shadow-brutal-sm`, click-outside/Escape 닫기
- **hover 오버레이**: `bg-black/40` + 편집 아이콘 (프로필 이미지 위)

### 추측 피드백

- **위치**: 게임 페이지 중앙 칼럼, GuessInput 위
- **구조**: 고정 높이 2행 (`h-6` × 2, `space-y-1`). 레이아웃 시프트 방지
- **Row 1**: 최고 유사도 - `displayGuesses`에서 `useMemo` 파생. HSL 색상 퍼센트
- **Row 2**: 에러 시 에러 메시지 (`text-red-500`) / 정상 시 마지막 추측 (guessText + HSL 퍼센트)
- **빈 상태**: 라벨 + `-` (하이픈)로 공간 유지
- **데이터 원천**: `displayGuesses` 파생 (추가 API 없음). 새로고침 시 history API -> 자동 복원
- **FE 정규화**: `normalizeGuessText()` - BE `TextNormalizer`와 동일 로직 (`[^가-힣a-zA-Z0-9\s]` 제거). 서버 호출 전 선검증

### 추측 기록 (GuessHistory)

- **제목**: "추측 기록" 항상 표시 (0개일 때도)
- **정렬**: 기록이 2개 이상이면 "최신순"과 "유사도 높은 순"을 표시한다. 기본값은 최신순이며, 새로고침하거나 오늘의 문장이 바뀌면 최신순으로 돌아간다.
- **정렬 선택**: 제목 옆에 라디오 버튼 두 개를 붙여 배치한다. 기록 영역 너비가 `32rem` 미만이면 제목과 페이지 이동 버튼 아래에 한 줄로 배치한다. 선택한 항목에는 노란색 배경과 검은색 체크 표시를 사용한다. Tab으로 진입하고 방향키로 선택한다.
- **정렬 기준**: 원래 시도 번호를 유지하고 전체 기록을 정렬한 뒤 5개씩 나눈다. 유사도가 같으면 최근 추측을 먼저 표시한다. 정렬 기준을 바꾸면 첫 페이지로 이동하며, 페이지 이동과 새 추측 제출 시에는 선택을 유지한다. 입력창 위 마지막 추측은 정렬과 관계없이 가장 최근에 입력한 문장이다.
- **5슬롯 고정**: 페이지당 5개. 부족한 슬롯은 invisible placeholder로 채워 레이아웃 시프트 방지
- **placeholder**: 실제 아이템과 동일한 DOM 구조 (`border-4`, `p-2 md:p-3`, `SimilarityBadge` 크기 매칭). `invisible aria-hidden`
- **페이지네이션**: `Button size="sm" variant="secondary"` (어드민 Pagination과 통일)

### 어제의 결과 카드 (YesterdayResultCard)

- **위치**: 게임 페이지, HintMask 카드 위. `today.yesterdaySentence && today.yesterdayDate`일 때만 렌더링
- **카드**: `border-4 shadow-brutal bg-indigo-50 dark:bg-gray-800 p-4` (기존 어제의 정답 카드 배경 유지)
- **공통**: 제목 "어제의 결과 (YYYY-MM-DD)" + 정답 문장 (`text-lg font-extrabold break-words`)
- **상태 분기 4종**:
  1. 비로그인: "로그인하면 어제의 내 기록을 볼 수 있어요" 안내 한 줄 (`text-sm text-gray-600 dark:text-gray-400`)
  2. 로그인 + 미참여(`participated=false`): 정답만
  3. 참여자: 나의 최고 추측 문장 + `SimilarityBadge` 재사용 + "N명 중 M등, K번 시도" (`tabular-nums`). `rank` null이면 등수 생략하고 시도 횟수만
  4. 클리어(`cleared=true`): 최고 추측 줄 대신 "🎉 정답을 맞혔어요!"
- **개인 기록 구분선**: `border-t-2 border-black/20 dark:border-white/20` (힌트 패널 행 구분선과 동일)
- **데이터**: `useYesterdayMe()` 쿼리 (`staleTime: Infinity`, 어제 데이터는 하루 종일 불변). 쿼리 로딩 중에는 개인 기록 줄만 비워두고 정답은 즉시 표시
- 어제 등수는 이 카드에서만 표시 (랭킹 패널의 어제 블록은 제거됨)

### 힌트 패널

- **위치**: 좌측 칼럼, RankingPanel 아래. 부모 `div.w-72.shrink-0.space-y-6`이 RankingPanel + HintPanel 래핑
- **조건**: 항상 표시. 비로그인 -> 로그인 유도 안내. 로그인 + bestSimilarity < 60 -> 잠금 안내
- **카드**: `Card` + `!p-4 space-y-3` (RankingPanel과 동일 배경)
- **제목**: "다른 플레이어의 추측" `text-lg font-extrabold`
- **상태 분기**: (1) 비로그인 -> 로그인 유도 (2) bestSimilarity < 60 -> 잠금 안내 (3) 빈 목록 (4) 힌트 목록 (스포일러 처리)
- **스포일러**: 힌트 목록 기본 `blur-sm` 처리. 클릭 시 전체 해제. 새로고침 시 자동 리셋 (React state, localStorage 미사용)
- **행 구분선**: `border-b-2 border-black/20 dark:border-white/20` (마지막 항목 제외)
- **HintRow 툴팁**: `line-clamp-2` + `scrollHeight > clientHeight` 검출 시 hover + click(터치) 커스텀 툴팁 (네이티브 `title` 미사용). 데스크톱 hover와 모바일 터치 모두 지원
- **갱신**: 매 추측 시 `["game", "hints", sentenceId]` invalidate + `staleTime: 60_000`
- **힌트 범위**: 요청자의 bestSimilarity 미만 추측만 표시 (서버측 필터링)

### 어드민 패널 (`/admin`)

- **레이아웃**: 사이드바(w-56, 고정) + 콘텐츠 영역(flex-1). `flex gap-6 items-start`
- **사이드바**: `border-4 shadow-brutal`. 탭: 대시보드/문장/사용자/시스템. 활성 탭 `bg-yellow-300 text-black`
- **테이블**: `border-4 shadow-brutal` 래퍼. 헤더 `border-b-4 bg-gray-100 dark:bg-gray-800`. 행 `border-b-2 border-black/20` + hover `bg-yellow-50`
- **테이블 정렬 헤더**: `features/admin/components/SortableHeader.tsx` + `useSortState()` 훅. 정렬 가능 컬럼만 `<SortableHeader>` 사용, 정렬 불가 컬럼은 정적 `<th>` 유지
  - **비활성 인디케이터**: 라벨 옆 회색 상하 화살표 아이콘 항상 노출하여 정렬 가능함을 시각화. hover 시 셀 배경 `bg-yellow-100 dark:bg-yellow-900/30` + 라벨 underline
  - **활성 인디케이터**: 셀 배경 `bg-yellow-300 dark:bg-yellow-600` + 라벨 `underline underline-offset-4` + 방향 박스(`border-2 border-black bg-white` 안에 ▲/▼). 좌측 라인은 사용하지 않음
  - **클릭 동작**: 같은 필드 재클릭 시 방향 토글, 다른 필드 클릭 시 `desc`로 진입. 정렬 변경 시 `setPage(0)` 리셋 필수
  - **a11y**: `<th scope="col" aria-sort="ascending|descending|none">` + 헤더 라벨은 `<button type="button">` 래핑. 버튼 `title` 속성으로 호버 안내(`클릭하여 정렬` / `오름차순/내림차순 정렬 중`)
  - **백엔드 계약**: `?sort=field,dir` (Spring 표준). 화이트리스트 외 필드/방향은 400. 도메인별 enum (`UserSortField`/`SentenceSortField`/`AuditLogSortField`)이 단일 진실
- **위젯 카드**: `border-4 shadow-brutal-sm`. 라벨 `text-xs uppercase tracking-wide`. 수치 `text-3xl font-black tabular-nums`
- **상태 배지**: `px-2 py-0.5 text-xs font-black border-2 border-black dark:border-white`. ACTIVE=green-400, USED=blue-300, DISABLED=gray-300, SUPERADMIN=purple-400, ADMIN=red-400, USER=blue-300, 차단=gray-800
- **SUPERADMIN 전용 액션 가시성**: 강제 탈퇴, 긴급 교체, 랭킹 캐시 리셋, Rate Limit 초기화, 역할 변경은 `useAuthStore().user?.role === "SUPERADMIN"` 검사로 disabled 분기. 비-SUPERADMIN ADMIN에게는 안내 문구(`text-amber-600 dark:text-amber-400`) 노출
- **다이얼로그**: 공용 `Dialog` 컴포넌트 사용. `maxWidth`는 `max-w-md`~`max-w-lg`. `disableClose`로 로딩 중 보호
- **텍스트 링크 액션**: 테이블 행 내 액션은 `text-indigo-600 dark:text-indigo-400 font-black text-xs hover:underline`
- **Pagination**: `Button sm secondary` 이전/다음 + `tabular-nums` 페이지 표시
- **공지 유형 라벨**: 안내(blue-300), 점검(orange-300), 경고(red-500). select에서도 한글 라벨 사용. SoT는 `shared/config/announcement.ts`
- **공지 배너**: `shared/ui/AnnouncementBanner.tsx`. 유형별 색상 배경 + `shadow-brutal-sm`. content `break-words` (긴 단어 wrap). 닫기 버튼 `-m-3 p-3` 터치 타겟 확보. 닫기 시 localStorage `id_startsAt` 복합 키 저장

## 11. 반응형 (Responsive)

### Breakpoint

- `md:` (768px) 단일 breakpoint. Tailwind 기본값
- mobile-first: 접두사 없는 클래스 = 모바일, `md:` = 데스크톱 오버라이드
- 어드민(`/admin`)은 대상 제외 (데스크톱 전용)

### 패딩 축소

| 대상               | 모바일      | 데스크톱          |
| ------------------ | ----------- | ----------------- |
| Layout main        | `px-4 py-6` | `md:px-6 md:py-8` |
| Card               | `p-4`       | `md:p-6`          |
| Dialog 헤더/콘텐츠 | `px-4 py-4` | `md:px-6 md:py-5` |
| Dialog 푸터        | `px-4 py-3` | `md:px-6 md:py-4` |
| Dialog 패널        | `mx-4`      | `md:mx-0`         |
| Footer             | `px-4 py-4` | `md:px-6 md:py-6` |
| Header             | `px-4 py-3` | `md:px-6 md:py-4` |

### 헤더

- 모바일/데스크톱 동일: 우측 인라인 버튼 그룹 (설정, 관리, 닉네임/로그인)
- 햄버거 메뉴 없음

### HomePage (게임)

- 데스크톱: 사이드 패널(좌 w-72) + 게임(우) 2단 (`flex-row`)
- 모바일: 게임만 표시. 사이드 패널(랭킹/힌트)은 `MobileSideSheet` 드로어로 접근

### MobileSideSheet (모바일 드로어)

- **트리거**: 화면 오른쪽 `top-[38%]` 고정 버튼 2개 (랭킹/힌트). `border-l-4 border-y-4`, hover 시 `bg-yellow-300`
- **드로어**: 오른쪽에서 슬라이드 인 (`animate-slide-in-right`, w-72). 닫을 때 슬라이드 아웃 (`animate-slide-out-right`)
- **백드롭**: `fixed inset-0 bg-black/40` (Dialog와 동일)
- **헤더**: 제목 + ✕ 닫기 버튼. 하단에 랭킹/힌트 탭 전환 바
- **닫기**: 백드롭 클릭, Escape, ✕ 버튼, 같은 탭 재클릭. body scroll lock 적용
- **키보드**: Tab으로 열린 패널 안에서 이동하며, 닫으면 패널을 연 버튼으로 포커스가 돌아간다.  
  `role="dialog"`, `aria-modal`, 제목 연결을 제공한다.
- **데스크톱**: `md:hidden`으로 숨김

### LoginPage

- 데스크톱: 소셜 + 세로 구분선 + 가까워 2단 (`flex-row`)
- 모바일: 소셜 -> 가로 구분선("또는") -> 가까워 1단 스택 (`flex-col`)
- 세로 구분선: `hidden md:flex` / 가로 구분선: `flex md:hidden`

### Footer

- 데스크톱: 좌우 배치 (`flex-row justify-between`)
- 모바일: 세로 스택 (`flex-col gap-4`), 링크 `flex-wrap`

### 타이포그래피

| 용도            | 모바일     | 데스크톱      |
| --------------- | ---------- | ------------- |
| 페이지 제목     | `text-2xl` | `md:text-4xl` |
| 섹션 제목       | `text-xl`  | `md:text-2xl` |
| HintMask 텍스트 | `text-xl`  | `md:text-2xl` |
| GameClearedCard | `text-2xl` | `md:text-3xl` |

### Toast

- 모바일: `bottom-4 right-4 left-4` (전체 너비)
- 데스크톱: `md:left-auto md:bottom-6 md:right-6` (우측 하단)
