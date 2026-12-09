-- V3: Enforce case-insensitive email uniqueness on users without altering V1.
CREATE UNIQUE INDEX uk_users_email_lower ON users (LOWER(email));
