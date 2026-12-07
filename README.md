# Курсы иностранных языков

Настольное приложение на Java (Swing) для учёта студентов, групп, преподавателей и занятий
языковой школы. Данные хранятся в PostgreSQL и сохраняются между запусками.

**Авторы:** Карпачев Данил, Гвоздев Антон — группа 24.246

## Технологии
- Java 22, Maven
- PostgreSQL + JDBC
- Swing (графический интерфейс)

## Как запустить
1. В pgAdmin создайте базу `language_courses` и выполните скрипт `sql/language_courses.sql`.
2. Скопируйте `src/main/resources/db.properties.example` в `src/main/resources/db.properties`
   и впишите свой пароль от PostgreSQL. Этот файл в репозиторий не попадает.
3. Откройте проект в IntelliJ IDEA, загрузите Maven-зависимости (Ctrl + Shift + O).
4. Запустите `Main`.
