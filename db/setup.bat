@echo off
chcp 65001 >nul
rem Створює базу даних dept_is, користувача dept_user, таблиці та тестові дані.
rem Потрібен PostgreSQL 14+ (клієнт psql). Запуск: db\setup.bat
setlocal
cd /d "%~dp0"

if "%PGHOST%"=="" set PGHOST=localhost
if "%PGPORT%"=="" set PGPORT=5432
if "%PGUSER%"=="" set PGUSER=postgres
if "%DEPT_DB_NAME%"=="" set DEPT_DB_NAME=dept_is
if "%DEPT_DB_USER%"=="" set DEPT_DB_USER=dept_user
if "%DEPT_DB_PASSWORD%"=="" set DEPT_DB_PASSWORD=dept_pass
set PGCLIENTENCODING=UTF8

where psql >nul 2>&1
if errorlevel 1 (
  for /d %%D in ("%ProgramFiles%\PostgreSQL\*") do if exist "%%D\bin\psql.exe" set "PATH=%%D\bin;%PATH%"
)
where psql >nul 2>&1
if errorlevel 1 (
  echo Не знайдено psql. Встановіть PostgreSQL 16 або додайте його папку bin до PATH.
  exit /b 1
)

if "%PGPASSWORD%"=="" set /p PGPASSWORD=Пароль користувача %PGUSER% (його ви задали під час встановлення PostgreSQL): 

echo ==^> Користувач %DEPT_DB_USER%
psql -X -q -v ON_ERROR_STOP=1 -d postgres -v db_user=%DEPT_DB_USER% -v db_password=%DEPT_DB_PASSWORD% -f create_role.sql
if errorlevel 1 goto fail

echo ==^> База даних %DEPT_DB_NAME%
psql -X -q -v ON_ERROR_STOP=1 -d postgres -c "DROP DATABASE IF EXISTS \"%DEPT_DB_NAME%\"" -c "CREATE DATABASE \"%DEPT_DB_NAME%\" OWNER \"%DEPT_DB_USER%\" ENCODING 'UTF8' TEMPLATE template0"
if errorlevel 1 goto fail

echo ==^> Схема та тестові дані
psql -X -q -v ON_ERROR_STOP=1 -d %DEPT_DB_NAME% -c "SET client_min_messages = warning" -c "SET ROLE \"%DEPT_DB_USER%\"" -f schema.sql -f seed.sql
if errorlevel 1 goto fail

echo ==^> Готово.
exit /b 0

:fail
echo Помилка. Перевірте пароль користувача %PGUSER% і чи запущена служба PostgreSQL.
exit /b 1
