-- ============================================================
--  AUTH ENGINE DATABASE SCHEMA
--  File    : schema.sql
--  Place at: src/main/resources/schema.sql
--  Run in  : MySQL Workbench or any MySQL client
-- ============================================================

CREATE DATABASE IF NOT EXISTS auth_engine_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE auth_engine_db;

-- ============================================================
--  TABLE 1 : roles
--  Stores the three base roles: ADMIN, MANAGER, USER
-- ============================================================
CREATE TABLE IF NOT EXISTS roles (
    id          INT             NOT NULL AUTO_INCREMENT,
    role_name   VARCHAR(50)     NOT NULL UNIQUE,
    description VARCHAR(200),
    created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
);

-- ============================================================
--  TABLE 2 : permissions
--  Stores individual permission types
-- ============================================================
CREATE TABLE IF NOT EXISTS permissions (
    id              INT             NOT NULL AUTO_INCREMENT,
    permission_name VARCHAR(100)    NOT NULL UNIQUE,
    description     VARCHAR(200),
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
);

-- ============================================================
--  TABLE 3 : users
--  Core user table with login security fields
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
    id              INT             NOT NULL AUTO_INCREMENT,
    full_name       VARCHAR(100)    NOT NULL,
    email           VARCHAR(150)    NOT NULL UNIQUE,
    password_hash   VARCHAR(255)    NOT NULL,
    status          ENUM(
                        'ACTIVE',
                        'INACTIVE',
                        'LOCKED',
                        'PENDING'
                    )               NOT NULL DEFAULT 'ACTIVE',
    failed_attempts INT             NOT NULL DEFAULT 0,
    locked_until    DATETIME                 DEFAULT NULL,
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_login      DATETIME                 DEFAULT NULL,
    created_by      INT                      DEFAULT NULL,
    PRIMARY KEY (id),
    INDEX idx_email (email),
    INDEX idx_status (status)
);

-- ============================================================
--  TABLE 4 : user_roles
--  Many-to-many: one user can have one or more roles
-- ============================================================
CREATE TABLE IF NOT EXISTS user_roles (
    user_id     INT      NOT NULL,
    role_id     INT      NOT NULL,
    assigned_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    assigned_by INT               DEFAULT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_ur_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_ur_role FOREIGN KEY (role_id)
        REFERENCES roles (id) ON DELETE CASCADE
);

-- ============================================================
--  TABLE 5 : user_permissions
--  Granular permissions assigned per user (on top of role)
-- ============================================================
CREATE TABLE IF NOT EXISTS user_permissions (
    id            INT      NOT NULL AUTO_INCREMENT,
    user_id       INT      NOT NULL,
    permission_id INT      NOT NULL,
    granted_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    granted_by    INT               DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_user_perm (user_id, permission_id),
    CONSTRAINT fk_up_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_up_perm FOREIGN KEY (permission_id)
        REFERENCES permissions (id) ON DELETE CASCADE
);

-- ============================================================
--  TABLE 6 : documents
--  Uploaded files tracked in DB (actual file stored on disk)
-- ============================================================
CREATE TABLE IF NOT EXISTS documents (
    id           INT          NOT NULL AUTO_INCREMENT,
    title        VARCHAR(200) NOT NULL,
    description  TEXT                  DEFAULT NULL,
    file_name    VARCHAR(255) NOT NULL,
    file_path    VARCHAR(500) NOT NULL,
    file_type    VARCHAR(100),
    file_size    BIGINT                DEFAULT NULL,
    access_level ENUM(
                     'PUBLIC',
                     'USER',
                     'MANAGER',
                     'ADMIN'
                 )            NOT NULL DEFAULT 'USER',
    uploaded_by  INT          NOT NULL,
    uploaded_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_deleted   TINYINT(1)   NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    INDEX idx_uploaded_by (uploaded_by),
    INDEX idx_access_level (access_level),
    CONSTRAINT fk_doc_user FOREIGN KEY (uploaded_by)
        REFERENCES users (id)
);

-- ============================================================
--  TABLE 7 : activity_logs
--  Every important event the engine tracks
-- ============================================================
CREATE TABLE IF NOT EXISTS activity_logs (
    id         INT          NOT NULL AUTO_INCREMENT,
    user_id    INT                   DEFAULT NULL,
    action     VARCHAR(100) NOT NULL,
    resource   VARCHAR(200)          DEFAULT NULL,
    ip_address VARCHAR(50)           DEFAULT NULL,
    user_agent VARCHAR(300)          DEFAULT NULL,
    status     ENUM(
                   'SUCCESS',
                   'FAILURE',
                   'DENIED'
               )            NOT NULL DEFAULT 'SUCCESS',
    details    TEXT                  DEFAULT NULL,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_user_id    (user_id),
    INDEX idx_action     (action),
    INDEX idx_created_at (created_at),
    CONSTRAINT fk_log_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE SET NULL
);

-- ============================================================
--  TABLE 8 : sessions
--  Server-side session tracking (complements HttpSession)
-- ============================================================
CREATE TABLE IF NOT EXISTS sessions (
    session_id  VARCHAR(100) NOT NULL,
    user_id     INT          NOT NULL,
    ip_address  VARCHAR(50)           DEFAULT NULL,
    user_agent  VARCHAR(300)          DEFAULT NULL,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at  DATETIME     NOT NULL,
    is_active   TINYINT(1)   NOT NULL DEFAULT 1,
    PRIMARY KEY (session_id),
    INDEX idx_sess_user (user_id),
    CONSTRAINT fk_sess_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE CASCADE
);

-- ============================================================
--  SEED DATA — roles
-- ============================================================
INSERT INTO roles (role_name, description) VALUES
    ('ADMIN',   'Full system access — manage users, roles, permissions, logs'),
    ('MANAGER', 'Can upload, manage and assign documents'),
    ('USER',    'Can view and download permitted documents');

-- ============================================================
--  SEED DATA — permissions
-- ============================================================
INSERT INTO permissions (permission_name, description) VALUES
    ('VIEW_DOCUMENT',    'Can view documents in the portal'),
    ('DOWNLOAD_DOCUMENT','Can download documents'),
    ('UPLOAD_DOCUMENT',  'Can upload new documents'),
    ('DELETE_DOCUMENT',  'Can delete documents'),
    ('MANAGE_USERS',     'Can create, edit, lock user accounts'),
    ('ASSIGN_PERMISSION','Can grant or revoke permissions'),
    ('VIEW_LOGS',        'Can view activity audit logs');

-- ============================================================
--  SEED DATA — default ADMIN user
--  Email    : admin@authengine.com
--  Password : Admin@1234  (BCrypt hashed below)
--  NOTE     : Change this password immediately after first login
-- ============================================================
INSERT INTO users (full_name, email, password_hash, status) VALUES
    ('System Admin',
     'admin@authengine.com',
     '$2a$12$GqHMCaiRCCf6rUFqTELnBeE7gZ.RS6aSIOAv8.S5A8d7W/IWqk3Uu',
     'ACTIVE');

-- Assign ADMIN role to the default admin user
INSERT INTO user_roles (user_id, role_id)
    SELECT u.id, r.id
    FROM   users u, roles r
    WHERE  u.email     = 'admin@authengine.com'
    AND    r.role_name = 'ADMIN';

-- Grant all permissions to default admin
INSERT INTO user_permissions (user_id, permission_id)
    SELECT u.id, p.id
    FROM   users u
    CROSS  JOIN permissions p
    WHERE  u.email = 'admin@authengine.com';

-- ============================================================
--  SEED DATA — one demo regular user
--  Email    : user@authengine.com
--  Password : User@1234  (BCrypt hashed below)
-- ============================================================
INSERT INTO users (full_name, email, password_hash, status) VALUES
    ('Demo User',
     'user@authengine.com',
     '$2a$12$TaRBRE2lUiRSMloAFsAgEuHGHTBnNHNWAkFHXjGH1mUyKMnQOKiXq',
     'ACTIVE');

-- Assign USER role to demo user
INSERT INTO user_roles (user_id, role_id)
    SELECT u.id, r.id
    FROM   users u, roles r
    WHERE  u.email     = 'user@authengine.com'
    AND    r.role_name = 'USER';

-- Grant view + download permissions to demo user
INSERT INTO user_permissions (user_id, permission_id)
    SELECT u.id, p.id
    FROM   users u
    JOIN   permissions p ON p.permission_name IN ('VIEW_DOCUMENT', 'DOWNLOAD_DOCUMENT')
    WHERE  u.email = 'user@authengine.com';