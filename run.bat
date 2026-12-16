@echo off
chcp 65001 >nul
rem Локальний запуск без Docker і хостингу: збирає WAR, завантажує Tomcat 10.1 (Maven Cargo) і запускає.
rem Застосунок: http://localhost:8080/dept/   (зупинка: Ctrl+C)
setlocal
cd /d "%~dp0"

if not exist .env (
  copy .env.example .env >nul
  echo Створено .env зі значеннями за замовчуванням.
)
for /f "usebackq tokens=1,* delims==" %%A in (`findstr /v "^#" .env`) do set "%%A=%%B"

where mvn >nul 2>&1
if errorlevel 1 (
  echo Не знайдено Maven ^(mvn^). Встановіть Apache Maven 3.9+ і додайте його папку bin до PATH.
  exit /b 1
)
where java >nul 2>&1
if errorlevel 1 (
  echo Не знайдено Java. Встановіть JDK 17 або новіший.
  exit /b 1
)

call mvn -q package cargo:run "-Dcargo.jvmargs=-DDEPT_DB_URL=%DEPT_DB_URL% -DDEPT_DB_USER=%DEPT_DB_USER% -DDEPT_DB_PASSWORD=%DEPT_DB_PASSWORD% -Dfile.encoding=UTF-8"
