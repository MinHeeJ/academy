# 한국교원대학교 교수업적평가시스템 공통기능 기반

Spring Boot 3.3.x + MyBatis + PostgreSQL 16, React 18 + Vite 5 애플리케이션입니다.

## 실행

```bash
docker compose -f infra/docker-compose.yml up --build
```

- Frontend: http://localhost:3000
- Backend health: http://localhost:8080/api/health
