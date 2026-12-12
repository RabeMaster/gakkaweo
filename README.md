<div align="center">

<img src="docs/images/og-image.png" alt="가까워 로고" />

# 가까워 - AI 유사도 기반 게임

AI 임베딩 유사도 판별 기반 데일리 웹 게임입니다. 세멘틀(Semantle), 꼬멘틀, 뉴멘틀, 끄투 등 단어/문장 유추 장르에서 영감을 받아 한국어 문장 의미 유사도에 특화된 일일 챌린지를 제공합니다.

**문장의 의미**를 비교하기 때문에, 같은 뜻의 다른 표현으로도 높은 점수를 받을 수 있습니다.

[![CI](https://github.com/RabeMaster/gakkaweo/actions/workflows/ci.yml/badge.svg)](https://github.com/RabeMaster/gakkaweo/actions/workflows/ci.yml)
[![CD](https://github.com/RabeMaster/gakkaweo/actions/workflows/cd.yml/badge.svg)](https://github.com/RabeMaster/gakkaweo/actions/workflows/cd.yml)

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-6DB33F)
![React](https://img.shields.io/badge/React-19-61DAFB)
![TypeScript](https://img.shields.io/badge/TypeScript-5.9-3178C6)
![Python](https://img.shields.io/badge/Python-3.14-3776AB)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1)
![Redis](https://img.shields.io/badge/Redis-7-DC382D)
![License](https://img.shields.io/badge/License-MIT-yellow)

[웹사이트 (운영중)](https://gakkaweo.r4b2.xyz) / [API 문서 (Swagger)](https://api.r4b2.xyz/swagger-ui.html) / [디자인 시스템](docs/design-system.md) / [기술 의사결정](docs/decisions/)

</div>

---

## 스크린샷

|                      라이트 모드                       |                      다크 모드                      |
| :----------------------------------------------------: | :-------------------------------------------------: |
| ![게임 메인 - 라이트](docs/screenshots/game-light.png) | ![게임 메인 - 다크](docs/screenshots/game-dark.png) |

|                로그인                 |            어드민 대시보드            |
| :-----------------------------------: | :-----------------------------------: |
| ![로그인](docs/screenshots/login.png) | ![어드민](docs/screenshots/admin.png) |

|                     어드민 문장 관리                      |                    어드민 시스템                    |
| :-------------------------------------------------------: | :-------------------------------------------------: |
| ![어드민 문장 관리](docs/screenshots/admin-sentences.png) | ![어드민 시스템](docs/screenshots/admin-system.png) |

---

## 주요 기능

**게임**

- 매일 자정(KST) 새 문장 출제, AI 유사도 기반 추측
- 95% 이상 달성 시 클리어, 클리어 후에도 100% 도전 가능
- 추측 히스토리 및 최고 유사도 피드백
- 다른 플레이어의 추측을 참고할 수 있는 힌트 시스템

**랭킹**

- SSE 기반 실시간 랭킹 업데이트
- 유사도 우선 정렬. 100% 동점자는 먼저 달성한 순서
- 100% 미만 동점자는 최고 기록 달성까지의 시도 횟수, 달성 시각 순서
- Redis Sorted Set 스코어 인코딩
- 서버 시작 시와 60초마다 DB 기록으로 랭킹 복구
- 장애 시 마지막 정상 목록을 유지하고 재시도 안내

**인증**

- Kakao / Google / Naver 소셜 로그인
- 자체 계정 (아이디/비밀번호) 로그인 및 회원가입
- JWT Cookie + Refresh Token Rotation

**어드민**

- 대시보드 (오늘 현황, 추이 차트, 추측 로그)
- 문장 관리 (등록, CSV 업로드, 스케줄, 긴급 교체, 유사도 테스트)
- 사용자 관리 (역할 변경, 차단, 강제 탈퇴)
- 시스템 관리 (공지, 캐시 리셋, 감사 로그)

---

## 기술 스택

| 레이어           | 기술                                                                                                          |
| ---------------- | ------------------------------------------------------------------------------------------------------------- |
| **Frontend**     | React 19, TypeScript 5.9, Tailwind CSS 4, Vite 8, React Router 7, Zustand 5, TanStack Query 5                 |
| **Backend**      | Spring Boot 3.5, Java 21, Spring Security, Spring Data JPA, Flyway, Bucket4j, Resilience4j                    |
| **AI Service**   | FastAPI, Python 3.14, sentence-transformers ([jhgan/ko-sbert-sts](https://huggingface.co/jhgan/ko-sbert-sts)) |
| **Database**     | PostgreSQL 16, Redis 7                                                                                        |
| **Infra**        | Docker Compose, Caddy, Cloudflare DNS, Prometheus, Grafana                      |
| **Deployment**   | Self-hosted Ubuntu server (Caddy/systemd, Docker Compose), GitHub Container Registry, SSH/SCP deployment scripts               |
| **CI/CD**        | GitHub Actions                                                                                                |
| **Code Quality** | ESLint + Prettier (FE), Spotless + Google Java Format (BE), Ruff (AI), Husky + lint-staged                    |
| **Testing**      | JUnit 5 + Spring Boot Test/Testcontainers (BE), Vitest 정규화 회귀 (FE), unittest 경량 회귀 (AI)              |
| **Tools**        | IntelliJ IDEA, VS Code, Postman, pgAdmin, RedisInsight, ChatGPT, Gemini, Copilot, Claude                      |

---

## 아키텍처

```mermaid
flowchart LR
    browser["브라우저"]
    dns["Cloudflare DNS"]
    browser -. DNS 조회 .-> dns

    subgraph host["자체 서버 Ubuntu"]
        caddy["Caddy / systemd"]
        dist["프론트엔드 dist"]
        subgraph compose["Docker Compose"]
            backend["Spring Boot / Java 21"]
            ai["FastAPI"]
            db[(PostgreSQL 16)]
            redis[(Redis 7)]
        end
        caddy -->|정적 파일| dist
        caddy -->|API| backend
        backend --> ai
        backend --> db
        backend --> redis
    end

    browser -->|HTTPS| caddy
```

---

## ERD

![ERD](docs/images/erd.png)

---

## 프로젝트 구조

```
gakkaweo/
├── frontend/                    # React 19 + TypeScript
│   └── src/
│       ├── app/                 # 레이아웃, 라우터, 가드
│       ├── features/            # 기능 모듈
│       │   ├── admin/           #   어드민 패널
│       │   ├── auth/            #   인증 (로그인, 회원가입, 마이페이지)
│       │   ├── game/            #   게임 (추측, 피드백, 힌트)
│       │   └── ranking/         #   실시간 랭킹
│       ├── pages/               # 라우트 페이지
│       └── shared/              # 공용 (API, 스토어, UI, 유틸)
│
├── backend/                     # Spring Boot 3.5 + Java 21
│   └── src/main/java/.../backend/
│       ├── admin/               # 어드민 API
│       ├── announcement/        # 공지 조회 API
│       ├── auth/                # 인증 (JWT, OAuth2)
│       ├── common/              # 공통 (예외, Redis 키, 시간, 유틸)
│       ├── config/              # 설정 (Security, Clock, OpenAPI 등)
│       ├── domain/              # 엔티티 + 리포지토리
│       │   ├── admin/           #   Announcement, AuditLog, SentenceUpload
│       │   ├── auth/            #   RefreshToken
│       │   ├── common/          #   BaseTimeEntity, BaseAuditableEntity
│       │   ├── game/            #   GameSession, DailySentence, GuessHistory
│       │   └── member/          #   Member, SocialAccount, LocalAccount
│       ├── game/                # 게임 로직
│       ├── healthcheck/         # 헬스체크 엔드포인트
│       ├── infra/               # 외부 의존성 - AI 클라이언트, 알림, 모니터링
│       ├── member/              # 회원 (프로필 이미지, Redis 동기화)
│       ├── ranking/             # 랭킹 (Redis Sorted Set)
│       └── ratelimit/           # Rate Limiting (Bucket4j)
│
├── ai-service/                  # FastAPI + sentence-transformers
│   └── app/
│       ├── main.py              # API 엔드포인트
│       ├── model.py             # 모델 로딩 + 유사도 계산
│       ├── normalize.py         # 텍스트 정규화
│       └── schemas.py           # 요청/응답 스키마
│
├── caddy/                       # 호스트 웹서버 설정
│   └── Caddyfile                 # HTTPS, 정적 파일, API 프록시
│
├── infra/                       # Prometheus, Grafana, 백업
│   └── backup/                  # DB 백업 자동화 (스크립트 + 운영/복구 문서)
│
├── docs/                        # 프로젝트 문서
│   ├── design-system.md         # UI/UX 디자인 시스템
│   ├── branch-strategy.md       # 브랜치 전략
│   ├── commit-convention.md     # 커밋 컨벤션
│   ├── sentence-authoring-guide.md  # 정답 문장 출제 가이드
│   ├── performance/             # DB 성능 분석
│   ├── operations/              # Caddy 설치와 운영
│   └── decisions/               # 기술 의사결정
│       ├── infra.md             #   인프라
│       ├── backend.md           #   백엔드
│       ├── frontend.md          #   프론트엔드
│       └── ai-service.md        #   AI 서비스
│
├── docker-compose.dev.yml       # 로컬 개발 환경
└── docker-compose.prod.yml      # 프로덕션 환경
```

---

## 실행 방법

### 사전 요구사항

- Docker & Docker Compose
- Java 21 (Eclipse Temurin)
- Node.js 22+ & pnpm 10
- Python 3.14+

### 1. 환경 변수 설정

```bash
cp .env.sample .env
# .env 파일을 열어 DB, Redis, JWT, OAuth 정보를 입력하세요
```

Backend는 루트 `.env`를 심볼릭 링크로 참조합니다. clone 후 링크를 생성하세요.

```bash
# macOS / Linux
ln -s ../.env backend/.env

# Windows (관리자 권한 또는 개발자 모드 필요)
mklink backend\.env ..\.env
```

### 2. 인프라 실행 (PostgreSQL, Redis, AI Service, Prometheus, Grafana)

```bash
docker compose -f docker-compose.dev.yml up -d
```

> AI Service는 FastAPI lifespan에서 CPU 모델(`jhgan/ko-sbert-sts`)을 로드하고 warmup합니다. > 최초 실행에는 모델 다운로드가 필요하며 소요 시간은 환경에 따라 달라집니다.

FE/BE/AI는 NFC 및 Unicode White_Space 입력 정책을 맞추고, 원문 2~200자 제한과 정규화 후 최소 2자 검증을 적용합니다.

### 3. Backend 실행

```bash
cd backend
./gradlew bootRun
```

서버가 `http://localhost:8080`에서 시작됩니다. Flyway가 자동으로 DB 마이그레이션을 실행합니다.

### 4. Frontend 실행

```bash
cd frontend
pnpm install
pnpm dev
```

`http://localhost:3000`에서 접속할 수 있습니다.

### 5. 초기 데이터 설정

최초 실행 시 `InitialDataSeeder`가 다음을 자동으로 처리합니다.

- **기본 문장 5개** 자동 삽입 (`backend/src/main/resources/seed/sentences.txt`). 파일을 편집해 문장을 추가/교체할 수 있으며, 중복은 자동 skip됩니다.
- `.env`에 `SEED_ADMIN_PASSWORD`(8자 이상)를 설정하면 **SUPERADMIN 계정이 자동 생성**됩니다 (username: `admin`, 닉네임 자동 생성). 이후 `/admin` 접근이 가능합니다.
- 비밀번호 8자 미만이거나 시드 파일이 없으면 서버 실행이 중단됩니다.

---

## 문서

| 문서                                                       | 설명                                          |
| ---------------------------------------------------------- | --------------------------------------------- |
| [API 문서 (Swagger)](https://api.r4b2.xyz/swagger-ui.html) | 런타임 API 문서 (public, admin은 로그인 필요) |
| [디자인 시스템](docs/design-system.md)                     | Neo-Brutalism UI 규칙, 컴포넌트 스타일 가이드 |
| [브랜치 전략](docs/branch-strategy.md)                     | main/dev 기반 브랜치 워크플로우               |
| [커밋 컨벤션](docs/commit-convention.md)                   | Conventional Commits 규칙                     |
| [문장 출제 가이드](docs/sentence-authoring-guide.md)       | 정답 문장 출제 기준과 검수 프로세스           |

### 기술 의사결정

| 문서                                      | 설명                                                    |
| ----------------------------------------- | ------------------------------------------------------- |
| [인프라](docs/decisions/infra.md)         | 홈서버, Cloudflare, 도메인, Docker Compose, 백업, CI/CD |
| [Caddy 운영](docs/operations/caddy.md) | 호스트 설치, 설정 자동 배포, DNS only 운영 |
| [백엔드](docs/decisions/backend.md)       | 패키지 구조, 트랜잭션 전략, 인증, 랭킹, Rate Limiting   |
| [프론트엔드](docs/decisions/frontend.md)  | Feature-based 구조, 상태 관리, 디자인 시스템            |
| [AI 서비스](docs/decisions/ai-service.md) | 모델 선택, 유사도 계산, 캐싱, 정규화                    |

---

## 라이선스

[MIT License](LICENSE) © 2026 Park Jun Ho

---

_마지막 업데이트: 2026-08-21_
