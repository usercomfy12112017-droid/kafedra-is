-- =====================================================================
-- Тестові дані. Облікові записи (логін / пароль):
--   admin                 / Admin2026!
--   t.kovalenko, ...      / Teacher2026!
--   s.melnyk, ...         / Student2026!
-- Паролі зберігаються у вигляді BCrypt-хешів (cost = 10).
-- =====================================================================

INSERT INTO app_user (login, password_hash, role) VALUES
 ('admin',        '$2a$10$u2deHt3MRxY48upbMiKtD.osvBsDjsaTENR/7FbJf5xX5Fk2xtT/e', 'ADMIN'),
 ('t.kovalenko',  '$2a$10$21hn2uvsDj0kccJB235MVOK0eew3/2N7V8WR.Nnh0gjQoN7rqAQm2', 'TEACHER'),
 ('t.shevchuk',   '$2a$10$21hn2uvsDj0kccJB235MVOK0eew3/2N7V8WR.Nnh0gjQoN7rqAQm2', 'TEACHER'),
 ('t.bondar',     '$2a$10$21hn2uvsDj0kccJB235MVOK0eew3/2N7V8WR.Nnh0gjQoN7rqAQm2', 'TEACHER'),
 ('s.melnyk',     '$2a$10$XuwdASMZthzUN7iCGTzpVOI/VwFAqx3QJLhkpfvmP9q60qdfaAiSm', 'STUDENT'),
 ('s.tkachenko',  '$2a$10$XuwdASMZthzUN7iCGTzpVOI/VwFAqx3QJLhkpfvmP9q60qdfaAiSm', 'STUDENT'),
 ('s.savchenko',  '$2a$10$XuwdASMZthzUN7iCGTzpVOI/VwFAqx3QJLhkpfvmP9q60qdfaAiSm', 'STUDENT'),
 ('s.kravets',    '$2a$10$XuwdASMZthzUN7iCGTzpVOI/VwFAqx3QJLhkpfvmP9q60qdfaAiSm', 'STUDENT'),
 ('s.polishchuk', '$2a$10$XuwdASMZthzUN7iCGTzpVOI/VwFAqx3QJLhkpfvmP9q60qdfaAiSm', 'STUDENT'),
 ('s.lysenko',    '$2a$10$XuwdASMZthzUN7iCGTzpVOI/VwFAqx3QJLhkpfvmP9q60qdfaAiSm', 'STUDENT'),
 ('s.rudenko',    '$2a$10$XuwdASMZthzUN7iCGTzpVOI/VwFAqx3QJLhkpfvmP9q60qdfaAiSm', 'STUDENT'),
 ('s.moroz',      '$2a$10$XuwdASMZthzUN7iCGTzpVOI/VwFAqx3QJLhkpfvmP9q60qdfaAiSm', 'STUDENT');

INSERT INTO student_group (name, course, specialty) VALUES
 ('КН-61м', 1, 'F3 Комп’ютерні науки'),
 ('КН-62м', 1, 'F3 Комп’ютерні науки'),
 ('КН-51м', 2, 'F3 Комп’ютерні науки');

INSERT INTO teacher (user_id, full_name, position, degree, email)
SELECT id, v.full_name, v.position, v.degree, v.email
FROM app_user u
JOIN (VALUES
 ('t.kovalenko', 'Коваленко Олександр Петрович', 'Доцент',            'к.т.н.', 'kovalenko@dept.example'),
 ('t.shevchuk',  'Шевчук Ірина Миколаївна',      'Професор',          'д.т.н.', 'shevchuk@dept.example'),
 ('t.bondar',    'Бондар Андрій Васильович',     'Старший викладач',   NULL,    'bondar@dept.example')
) AS v(login, full_name, position, degree, email) ON v.login = u.login;

INSERT INTO student (user_id, group_id, full_name, record_book_no, email)
SELECT u.id, g.id, v.full_name, v.book, v.email
FROM app_user u
JOIN (VALUES
 ('s.melnyk',     'КН-61м', 'Мельник Богдан Олегович',    'КН61-001', 'melnyk@student.example'),
 ('s.tkachenko',  'КН-61м', 'Ткаченко Софія Андріївна',    'КН61-002', 'tkachenko@student.example'),
 ('s.savchenko',  'КН-61м', 'Савченко Дмитро Ігорович',    'КН61-003', 'savchenko@student.example'),
 ('s.kravets',    'КН-62м', 'Кравець Марія Сергіївна',     'КН62-001', 'kravets@student.example'),
 ('s.polishchuk', 'КН-62м', 'Поліщук Назар Вікторович',    'КН62-002', 'polishchuk@student.example'),
 ('s.lysenko',    'КН-51м', 'Лисенко Олена Павлівна',      'КН51-001', 'lysenko@student.example'),
 ('s.rudenko',    'КН-51м', 'Руденко Артем Юрійович',      'КН51-002', 'rudenko@student.example'),
 ('s.moroz',      'КН-51м', 'Мороз Катерина Іванівна',     'КН51-003', 'moroz@student.example')
) AS v(login, grp, full_name, book, email) ON v.login = u.login
JOIN student_group g ON g.name = v.grp;

INSERT INTO discipline (name, credits, total_hours, control_type, semester) VALUES
 ('Технології створення прикладного програмного забезпечення', 5, 150, 'EXAM',   1),
 ('Методи оптимізації та дослідження операцій',               4, 120, 'EXAM',   1),
 ('Інтелектуальний аналіз даних',                              4, 120, 'CREDIT', 2),
 ('Архітектура інформаційних систем',                          5, 150, 'EXAM',   3);

INSERT INTO teaching_assignment (teacher_id, discipline_id, group_id)
SELECT t.id, d.id, g.id
FROM (VALUES
 ('Коваленко Олександр Петрович', 'Технології створення прикладного програмного забезпечення', 'КН-61м'),
 ('Коваленко Олександр Петрович', 'Технології створення прикладного програмного забезпечення', 'КН-62м'),
 ('Шевчук Ірина Миколаївна',      'Методи оптимізації та дослідження операцій',               'КН-61м'),
 ('Шевчук Ірина Миколаївна',      'Методи оптимізації та дослідження операцій',               'КН-62м'),
 ('Бондар Андрій Васильович',     'Інтелектуальний аналіз даних',                              'КН-61м'),
 ('Бондар Андрій Васильович',     'Архітектура інформаційних систем',                          'КН-51м')
) AS v(teacher, discipline, grp)
JOIN teacher t        ON t.full_name = v.teacher
JOIN discipline d     ON d.name      = v.discipline
JOIN student_group g  ON g.name      = v.grp;

INSERT INTO grade (student_id, discipline_id, teacher_id, score, grade_date, note)
SELECT s.id, d.id, t.id, v.score, v.gdate::date, v.note
FROM (VALUES
 ('КН61-001', 'Технології створення прикладного програмного забезпечення', 'Коваленко Олександр Петрович', 95, '2026-01-20', 'Відмінна курсова робота'),
 ('КН61-002', 'Технології створення прикладного програмного забезпечення', 'Коваленко Олександр Петрович', 84, '2026-01-20', NULL),
 ('КН61-003', 'Технології створення прикладного програмного забезпечення', 'Коваленко Олександр Петрович', 67, '2026-01-20', NULL),
 ('КН62-001', 'Технології створення прикладного програмного забезпечення', 'Коваленко Олександр Петрович', 78, '2026-01-21', NULL),
 ('КН62-002', 'Технології створення прикладного програмного забезпечення', 'Коваленко Олександр Петрович', 58, '2026-01-21', 'Потрібне перескладання'),
 ('КН61-001', 'Методи оптимізації та дослідження операцій',               'Шевчук Ірина Миколаївна',      88, '2026-01-25', NULL),
 ('КН61-002', 'Методи оптимізації та дослідження операцій',               'Шевчук Ірина Миколаївна',      91, '2026-01-25', NULL),
 ('КН61-001', 'Інтелектуальний аналіз даних',                              'Бондар Андрій Васильович',     73, '2026-06-10', NULL)
) AS v(book, discipline, teacher, score, gdate, note)
JOIN student s    ON s.record_book_no = v.book
JOIN discipline d ON d.name           = v.discipline
JOIN teacher t    ON t.full_name      = v.teacher;
