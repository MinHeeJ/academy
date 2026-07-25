# 한국교원대학교 교수업적평가시스템 공통기능 기반

Spring Boot 3.3.x + MyBatis + PostgreSQL 16, React 18 + Vite 5, Docker Compose 기반의 공통기능 애플리케이션입니다.

## 실행

```bash
docker compose -f infra/docker-compose.yml up --build
```

- Frontend: http://localhost:3000
- Backend health: /api/health

## 구현 범위

- 시스템 관리, 역할·권한, 메뉴, 공통코드, 환경설정, KORUS 조회 전용 스냅샷
- 파일·Excel 운영 기반과 논리삭제, storage key/path 비노출
- 개인정보·감사·접속기록, 배치 정의·실행·재처리 기반
- 평가자료 생성·점수산출·외부연계 업무 로직은 범위 밖으로 차단
