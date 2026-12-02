-- V4: Optional audit & query performance indexes (idempotent helper notes)
-- Applied after V1 (activity), V2 (equipment), and V3 (four-role RBAC permissions).
-- Note: MySQL 8 supports CREATE INDEX; run once per database initialization.

CREATE TABLE IF NOT EXISTS sys_security_audit (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    actor VARCHAR(64) NOT NULL,
    action VARCHAR(64) NOT NULL,
    resource VARCHAR(128) NOT NULL,
    outcome VARCHAR(32) NOT NULL DEFAULT 'ALLOW',
    detail VARCHAR(512) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_audit_actor_time (actor, created_at),
    INDEX idx_audit_action (action)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
