CREATE DATABASE IF NOT EXISTS testforge
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE testforge;

CREATE TABLE IF NOT EXISTS users (
    user_id BIGINT NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(190) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    global_role ENUM('ADMIN','PROJECT_MANAGER','SECURITY_LEAD','DEVELOPER','TESTER','USER') NOT NULL DEFAULT 'USER',
    account_status ENUM('ACTIVE','DISABLED') NOT NULL DEFAULT 'ACTIVE',
    avatar_url VARCHAR(500) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id),
    UNIQUE KEY uq_users_email (email),
    KEY ix_users_role_status (global_role, account_status)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS projects (
    project_id BIGINT NOT NULL AUTO_INCREMENT,
    project_key VARCHAR(32) NOT NULL,
    name VARCHAR(160) NOT NULL,
    description TEXT NULL,
    project_status ENUM('ACTIVE','IN_PROGRESS','ON_HOLD','COMPLETED','ARCHIVED') NOT NULL DEFAULT 'ACTIVE',
    created_by BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (project_id),
    UNIQUE KEY uq_projects_key (project_key),
    KEY ix_projects_status_updated (project_status, updated_at),
    CONSTRAINT fk_projects_creator FOREIGN KEY (created_by)
        REFERENCES users(user_id) ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS requirements (
    requirement_id BIGINT NOT NULL AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    requirement_key VARCHAR(40) NOT NULL,
    title VARCHAR(180) NOT NULL,
    description TEXT NOT NULL,
    priority ENUM('CRITICAL','HIGH','MEDIUM','LOW') NOT NULL DEFAULT 'MEDIUM',
    requirement_status ENUM('DRAFT','IN_REVIEW','APPROVED','IMPLEMENTED','VERIFIED','REJECTED') NOT NULL DEFAULT 'DRAFT',
    created_by BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (requirement_id),
    UNIQUE KEY uq_requirements_project_key (project_id, requirement_key),
    KEY ix_requirements_project_status (project_id, requirement_status),
    CONSTRAINT fk_requirements_project FOREIGN KEY (project_id)
        REFERENCES projects(project_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_requirements_creator FOREIGN KEY (created_by)
        REFERENCES users(user_id) ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS test_suites (
    suite_id BIGINT NOT NULL AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    name VARCHAR(140) NOT NULL,
    description TEXT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (suite_id),
    UNIQUE KEY uq_test_suites_project_name (project_id, name),
    KEY ix_test_suites_project (project_id),
    CONSTRAINT fk_test_suites_project FOREIGN KEY (project_id)
        REFERENCES projects(project_id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS test_cases (
    test_case_id BIGINT NOT NULL AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    suite_id BIGINT NULL,
    case_key VARCHAR(50) NOT NULL,
    title VARCHAR(180) NOT NULL,
    preconditions TEXT NULL,
    expected_result TEXT NOT NULL,
    priority ENUM('CRITICAL','HIGH','MEDIUM','LOW') NOT NULL DEFAULT 'MEDIUM',
    case_status ENUM('DRAFT','READY','DEPRECATED') NOT NULL DEFAULT 'DRAFT',
    created_by BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (test_case_id),
    UNIQUE KEY uq_test_cases_project_key (project_id, case_key),
    KEY ix_test_cases_project_status (project_id, case_status),
    KEY ix_test_cases_suite (suite_id),
    CONSTRAINT fk_test_cases_project FOREIGN KEY (project_id)
        REFERENCES projects(project_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_test_cases_suite FOREIGN KEY (suite_id)
        REFERENCES test_suites(suite_id) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT fk_test_cases_creator FOREIGN KEY (created_by)
        REFERENCES users(user_id) ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS test_case_steps (
    step_id BIGINT NOT NULL AUTO_INCREMENT,
    test_case_id BIGINT NOT NULL,
    step_order INT NOT NULL,
    step_action TEXT NOT NULL,
    expected_result TEXT NULL,
    PRIMARY KEY (step_id),
    UNIQUE KEY uq_test_case_steps_order (test_case_id, step_order),
    CONSTRAINT fk_test_case_steps_case FOREIGN KEY (test_case_id)
        REFERENCES test_cases(test_case_id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS requirement_test_cases (
    requirement_id BIGINT NOT NULL,
    test_case_id BIGINT NOT NULL,
    linked_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (requirement_id, test_case_id),
    KEY ix_requirement_test_cases_case (test_case_id),
    CONSTRAINT fk_rtc_requirement FOREIGN KEY (requirement_id)
        REFERENCES requirements(requirement_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_rtc_test_case FOREIGN KEY (test_case_id)
        REFERENCES test_cases(test_case_id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS test_runs (
    test_run_id BIGINT NOT NULL AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    run_code VARCHAR(50) NOT NULL,
    name VARCHAR(160) NOT NULL,
    environment VARCHAR(120) NOT NULL,
    build_version VARCHAR(80) NULL,
    run_status ENUM('PLANNED','IN_PROGRESS','COMPLETED','CANCELLED') NOT NULL DEFAULT 'PLANNED',
    started_by BIGINT NOT NULL,
    started_at DATETIME NULL,
    completed_at DATETIME NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (test_run_id),
    UNIQUE KEY uq_test_runs_project_code (project_id, run_code),
    KEY ix_test_runs_project_created (project_id, created_at),
    KEY ix_test_runs_status (run_status),
    CONSTRAINT fk_test_runs_project FOREIGN KEY (project_id)
        REFERENCES projects(project_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_test_runs_started_by FOREIGN KEY (started_by)
        REFERENCES users(user_id) ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS test_run_cases (
    run_case_id BIGINT NOT NULL AUTO_INCREMENT,
    test_run_id BIGINT NOT NULL,
    test_case_id BIGINT NOT NULL,
    result ENUM('NOT_RUN','PASS','FAIL','BLOCKED') NOT NULL DEFAULT 'NOT_RUN',
    actual_result TEXT NULL,
    execution_notes TEXT NULL,
    assigned_to BIGINT NULL,
    executed_by BIGINT NULL,
    executed_at DATETIME NULL,
    PRIMARY KEY (run_case_id),
    UNIQUE KEY uq_test_run_case (test_run_id, test_case_id),
    KEY ix_test_run_cases_result (test_run_id, result),
    KEY ix_test_run_cases_case (test_case_id),
    CONSTRAINT fk_test_run_cases_run FOREIGN KEY (test_run_id)
        REFERENCES test_runs(test_run_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_test_run_cases_case FOREIGN KEY (test_case_id)
        REFERENCES test_cases(test_case_id) ON UPDATE CASCADE,
    CONSTRAINT fk_test_run_cases_assignee FOREIGN KEY (assigned_to)
        REFERENCES users(user_id) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT fk_test_run_cases_executor FOREIGN KEY (executed_by)
        REFERENCES users(user_id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS defects (
    defect_id BIGINT NOT NULL AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    defect_key VARCHAR(50) NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    steps_to_reproduce TEXT NOT NULL,
    severity ENUM('CRITICAL','HIGH','MEDIUM','LOW') NOT NULL DEFAULT 'MEDIUM',
    priority ENUM('URGENT','HIGH','MEDIUM','LOW') NOT NULL DEFAULT 'MEDIUM',
    defect_status ENUM('NEW','CONFIRMED','IN_PROGRESS','FIXED','RETEST','CLOSED','REOPENED','REJECTED') NOT NULL DEFAULT 'NEW',
    reported_by BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (defect_id),
    UNIQUE KEY uq_defects_project_key (project_id, defect_key),
    KEY ix_defects_project_status (project_id, defect_status),
    KEY ix_defects_severity_status (severity, defect_status),
    CONSTRAINT fk_defects_project FOREIGN KEY (project_id)
        REFERENCES projects(project_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_defects_reporter FOREIGN KEY (reported_by)
        REFERENCES users(user_id) ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS notifications (
    notification_id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    title VARCHAR(180) NOT NULL,
    message TEXT NOT NULL,
    notification_type VARCHAR(40) NOT NULL DEFAULT 'INFO',
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (notification_id),
    KEY ix_notifications_user_read_created (user_id, is_read, created_at),
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id)
        REFERENCES users(user_id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS user_settings (
    user_id BIGINT NOT NULL,
    theme ENUM('LIGHT','DARK','SYSTEM') NOT NULL DEFAULT 'LIGHT',
    email_notifications BOOLEAN NOT NULL DEFAULT TRUE,
    desktop_notifications BOOLEAN NOT NULL DEFAULT TRUE,
    language VARCHAR(10) NOT NULL DEFAULT 'en',
    PRIMARY KEY (user_id),
    CONSTRAINT fk_user_settings_user FOREIGN KEY (user_id)
        REFERENCES users(user_id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS audit_logs (
    audit_id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NULL,
    action VARCHAR(80) NOT NULL,
    entity_type VARCHAR(60) NOT NULL,
    entity_id BIGINT NULL,
    details TEXT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (audit_id),
    KEY ix_audit_logs_created (created_at),
    KEY ix_audit_logs_entity (entity_type, entity_id),
    KEY ix_audit_logs_user (user_id),
    CONSTRAINT fk_audit_logs_user FOREIGN KEY (user_id)
        REFERENCES users(user_id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;
