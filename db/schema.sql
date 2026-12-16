-- =====================================================================
-- Інформаційна система кафедри університету
-- Схема бази даних (PostgreSQL 14+), третя нормальна форма
-- =====================================================================

DROP TABLE IF EXISTS grade               CASCADE;
DROP TABLE IF EXISTS teaching_assignment CASCADE;
DROP TABLE IF EXISTS student             CASCADE;
DROP TABLE IF EXISTS teacher             CASCADE;
DROP TABLE IF EXISTS discipline          CASCADE;
DROP TABLE IF EXISTS student_group       CASCADE;
DROP TABLE IF EXISTS app_user            CASCADE;

-- Облікові записи користувачів (автентифікація та ролі)
CREATE TABLE app_user (
    id            BIGSERIAL    PRIMARY KEY,
    login         VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role          VARCHAR(10)  NOT NULL CHECK (role IN ('ADMIN', 'TEACHER', 'STUDENT')),
    enabled       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Навчальні групи
CREATE TABLE student_group (
    id        BIGSERIAL    PRIMARY KEY,
    name      VARCHAR(20)  NOT NULL UNIQUE,
    course    SMALLINT     NOT NULL CHECK (course BETWEEN 1 AND 6),
    specialty VARCHAR(100) NOT NULL
);

-- Викладачі кафедри
CREATE TABLE teacher (
    id          BIGSERIAL    PRIMARY KEY,
    user_id     BIGINT       NOT NULL UNIQUE REFERENCES app_user (id) ON DELETE CASCADE,
    full_name   VARCHAR(120) NOT NULL,
    position    VARCHAR(60)  NOT NULL,
    degree      VARCHAR(60),
    email       VARCHAR(120)
);

-- Студенти
CREATE TABLE student (
    id             BIGSERIAL    PRIMARY KEY,
    user_id        BIGINT       NOT NULL UNIQUE REFERENCES app_user (id) ON DELETE CASCADE,
    group_id       BIGINT       NOT NULL REFERENCES student_group (id) ON DELETE RESTRICT,
    full_name      VARCHAR(120) NOT NULL,
    record_book_no VARCHAR(20)  NOT NULL UNIQUE,
    email          VARCHAR(120)
);
CREATE INDEX idx_student_group ON student (group_id);
CREATE INDEX idx_student_name  ON student (LOWER(full_name));

-- Навчальні дисципліни
CREATE TABLE discipline (
    id           BIGSERIAL    PRIMARY KEY,
    name         VARCHAR(150) NOT NULL UNIQUE,
    credits      SMALLINT     NOT NULL CHECK (credits > 0 AND credits <= 30),
    total_hours  SMALLINT     NOT NULL CHECK (total_hours > 0),
    control_type VARCHAR(10)  NOT NULL CHECK (control_type IN ('EXAM', 'CREDIT')),
    semester     SMALLINT     NOT NULL CHECK (semester BETWEEN 1 AND 12)
);

-- Закріплення: який викладач веде яку дисципліну в якій групі
CREATE TABLE teaching_assignment (
    id            BIGSERIAL PRIMARY KEY,
    teacher_id    BIGINT NOT NULL REFERENCES teacher (id)       ON DELETE CASCADE,
    discipline_id BIGINT NOT NULL REFERENCES discipline (id)    ON DELETE CASCADE,
    group_id      BIGINT NOT NULL REFERENCES student_group (id) ON DELETE CASCADE,
    CONSTRAINT uq_assignment UNIQUE (discipline_id, group_id)
);
CREATE INDEX idx_assignment_teacher ON teaching_assignment (teacher_id);

-- Оцінки (підсумкова оцінка студента з дисципліни за 100-бальною шкалою)
CREATE TABLE grade (
    id            BIGSERIAL PRIMARY KEY,
    student_id    BIGINT    NOT NULL REFERENCES student (id)    ON DELETE CASCADE,
    discipline_id BIGINT    NOT NULL REFERENCES discipline (id) ON DELETE CASCADE,
    teacher_id    BIGINT    NOT NULL REFERENCES teacher (id)    ON DELETE RESTRICT,
    score         SMALLINT  NOT NULL CHECK (score BETWEEN 0 AND 100),
    grade_date    DATE      NOT NULL DEFAULT CURRENT_DATE,
    note          VARCHAR(255),
    CONSTRAINT uq_grade UNIQUE (student_id, discipline_id)
);
CREATE INDEX idx_grade_discipline ON grade (discipline_id);
