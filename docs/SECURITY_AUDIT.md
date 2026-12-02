# Security & Migration Audit (`campus-sport`)

## 1. File Upload & Download Hardening (`FileUploadSecurity` + `FileController`)
- **Extension Allowlist**: `/file/upload` restricts uploads to safe document/media extensions (`png, jpg, jpeg, webp, gif, pdf, txt, csv, xlsx, xls, docx, doc, mp4`); `/file/uploadImg` strictly restricts to image extensions (`png, jpg, jpeg, webp, gif`). Executable extensions (`.jsp`, `.html`, `.sh`, `.exe`) are rejected with an error response.
- **Size Limits**: Enforces 10 MiB max for general uploads, 5 MiB max for rich-text images, and rejects 0-byte uploads.
- **Path Traversal Guard**: `/file/download/{fileFullName}` enforces strict `^[A-Za-z0-9._-]{1,128}$` filename validation, blocks `..` / path separators, normalizes canonical paths inside the storage root, and sets `X-Content-Type-Options: nosniff`.
- **Automated Regression Suite**: Run `make test-security` (`FileUploadSecurityTest`, 10 assertions) without requiring Maven/network.

## 2. SQL Injection & ORM Hygiene
- Automated audit (`make verify` / `scripts/verify_stack.py`) checks all **23 MyBatis XML mappers**:
  - **0 `${}` string-interpolation patterns** (all dynamic values use parameterized `#{}`).
  - **0 dangling mapper Java namespaces**.

## 3. Versioned Database Migrations (`admin/src/main/resources/db/migration/`)
- `V1__activity_module.sql` — Activity registration & management tables
- `V2__equipment_module.sql` — Equipment inventory & borrow/return tables
- `V3__four_role_permissions.sql` — Four-role RBAC permissions (Student / Venue Admin / Equipment Admin / Super Admin)
- `V4__security_audit_indexes.sql` — Audit log indexing & reservation lookup performance

## 4. Production Deployment Checklist
- Replace demo passwords and JWT signing secret in `application.yml` / environment variables before public deployment.
- Serve behind HTTPS reverse proxy (`front/nginx.conf`) and restrict `/swagger-ui` in production profiles.
