# KNUE 교수업적평가시스템 공통기능 1차

Java 17, Spring Boot 3.3, Maven, MyBatis, PostgreSQL 16, React 18, TypeScript, Vite 5, nginx 기반 공통관리 애플리케이션입니다.

## 실행

```bash
docker compose -f infra/docker-compose.yml up -d --wait --wait-timeout 300
```

- Frontend: http://localhost:3000
- Backend health: http://localhost:8080/api/health

## 기본 계정

- `admin` / 시드 Argon2id 해시 계정, R09 시스템관리자
- `professor` / 시드 Argon2id 해시 계정, R01 교원
