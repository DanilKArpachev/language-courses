-- =====================================================
-- База данных "Курсы иностранных языков" (PostgreSQL)
-- Выполнить в pgAdmin 4: Query Tool на базе language_courses
-- =====================================================

-- Удаляем таблицы, если они уже есть (чтобы скрипт можно было запускать повторно)
DROP TABLE IF EXISTS lessons;
DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS study_groups;
DROP TABLE IF EXISTS teachers;

-- 1. Преподаватели
CREATE TABLE teachers (
    id       SERIAL PRIMARY KEY,
    name     VARCHAR(100) NOT NULL,
    language VARCHAR(50)  NOT NULL,
    phone    VARCHAR(20)
);

-- 2. Группы (у каждой группы один преподаватель)
CREATE TABLE study_groups (
    id         SERIAL PRIMARY KEY,
    name       VARCHAR(50) NOT NULL,
    language   VARCHAR(50) NOT NULL,
    level      VARCHAR(10) NOT NULL,          -- A1, A2, B1, B2, C1
    teacher_id INT         NOT NULL,
    FOREIGN KEY (teacher_id) REFERENCES teachers (id)
);

-- 3. Студенты (каждый студент учится в одной группе)
CREATE TABLE students (
    id       SERIAL PRIMARY KEY,
    name     VARCHAR(100) NOT NULL,
    age      INT          NOT NULL CHECK (age BETWEEN 7 AND 100),
    phone    VARCHAR(20),
    group_id INT,
    FOREIGN KEY (group_id) REFERENCES study_groups (id)
);

-- 4. Занятия (у группы много занятий)
CREATE TABLE lessons (
    id          SERIAL PRIMARY KEY,
    group_id    INT          NOT NULL,
    lesson_date DATE         NOT NULL,
    topic       VARCHAR(150) NOT NULL,
    room        VARCHAR(20)  NOT NULL,
    FOREIGN KEY (group_id) REFERENCES study_groups (id) ON DELETE CASCADE
);

-- ===== Тестовые данные =====
INSERT INTO teachers (name, language, phone) VALUES
    ('Анна Смирнова',   'Английский', '+77011234567'),
    ('Юки Танака',      'Японский',   '+77027654321'),
    ('Ханс Мюллер',     'Немецкий',   '+77031112233');

INSERT INTO study_groups (name, language, level, teacher_id) VALUES
    ('ENG-A2',  'Английский', 'A2', 1),
    ('ENG-B1',  'Английский', 'B1', 1),
    ('JPN-A1',  'Японский',   'A1', 2),
    ('DEU-A1',  'Немецкий',   'A1', 3);

INSERT INTO students (name, age, phone, group_id) VALUES
    ('Айгерим', 20, '+77051112233', 1),
    ('Ерлан',   24, '+77052223344', 2),
    ('Дарья',   19, '+77053334455', 3),
    ('Тимур',   22, '+77054445566', 3),
    ('Мадина',  27, '+77055556677', 4);

INSERT INTO lessons (group_id, lesson_date, topic, room) VALUES
    (1, '2026-11-18', 'Present Perfect',            '101'),
    (2, '2026-11-18', 'Conditionals',               '102'),
    (3, '2026-11-19', 'Хирагана: строки А-СА',      '201'),
    (4, '2026-11-20', 'Артикли der, die, das',      '103'),
    (3, '2026-11-21', 'Хирагана: строки ТА-ХА',     '201');

-- Проверка
SELECT * FROM students;
