# 한국교원대학교 교수업적평가시스템 공통기능

Spring Boot 3.3, MyBatis, PostgreSQL 16, React 18, Vite 5 기반 공통기능 구현체입니다.

## 구조
- backend: REST API, MyBatis persistence, Flyway schema, MockMvc contract tests
- frontend: React SPA, nginx `/api/*` reverse proxy, 화면 인벤토리 23개 route
- infra/docker-compose.yml: backend, frontend, database 서비스와 healthcheck

## 주요 실행
- Backend health: `GET /api/health`
- Frontend preview port: `3000`
- Backend API port: `8080`

## Clarification blocker
실행·영속성 계약의 `decision_status=clarification_required` 상태는 handoff evidence에 남겼습니다. 구현은 명시 우선순위에 따라 MyBatis blocking persistence로 고정했습니다.
