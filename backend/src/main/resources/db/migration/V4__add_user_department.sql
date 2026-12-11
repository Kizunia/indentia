-- V4: department of a user (prototype permission scope "department", default header department).
-- users is the auth module's table, not the domain schema, so this is the only schema addition
-- the implementation plan allows (docs/plan/reference/schema-mapping.md, ADR 0008).
ALTER TABLE users ADD COLUMN department_id BIGINT;
ALTER TABLE users ADD CONSTRAINT fk_users_department
    FOREIGN KEY (department_id) REFERENCES department_master (id) ON DELETE RESTRICT;
CREATE INDEX ix_users_department_id ON users (department_id);
