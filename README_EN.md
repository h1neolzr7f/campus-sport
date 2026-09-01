# Campus Sports Venue and Equipment Management

A course project for venue booking, equipment loans, activity registration, and role-based administration. The repository contains a Vue frontend, a Spring Boot backend, and incremental database scripts.

![Login page captured from the local frontend](docs/screenshots/login.png)

> This screenshot was captured from the current frontend without a backend connection or real user data.

[中文](README.md)

## Scope

- Public portal for announcements, venues, time slots, bookings, activities, and equipment loans
- Admin modules for users, roles, permissions, venues, schedules, maintenance, activities, and inventory
- BCrypt password checks and Sa-Token JWT authorization
- Vue 3, Vite, Pinia, Element Plus, Spring Boot 2.7, MyBatis-Plus, and MySQL/MariaDB

## Verified status

The frontend completed `npm ci` and `npm run build` on 2026-09-01. The repository does **not** contain the complete base database schema; files under `scripts/` are incremental patches. A clean machine therefore cannot reproduce the full workflow from this repository alone.

## Run the frontend

```powershell
cd front
npm ci
npm run dev
```

For the full application, prepare a compatible `sport-manage` database, copy `application.yml.example` to the untracked `application.yml`, then build the backend with Maven. See [演示手册](演示手册.md) for the intended walkthrough.

This is coursework rather than a production-ready service. Replace all demo credentials and local defaults before any public deployment, and add migrations, backend tests, permission review, and upload controls.

## License

[MIT](LICENSE)
