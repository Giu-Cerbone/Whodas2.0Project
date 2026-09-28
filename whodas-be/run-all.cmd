@echo off
setlocal EnableExtensions

set "SCRIPT_DIR=%~dp0"
set "PROJECT_DIR=%SCRIPT_DIR%"

if "%JAVA_HOME%"=="" (
    if exist "C:\Program Files\Java\jdk-21\bin\java.exe" set "JAVA_HOME=C:\Program Files\Java\jdk-21"
)
if "%JAVA_BIN%"=="" (
    if defined JAVA_HOME (set "JAVA_BIN=%JAVA_HOME%\bin\java.exe") else set "JAVA_BIN=java.exe"
)
if not defined DB_HOST     set "DB_HOST=localhost"
if not defined DB_PORT     set "DB_PORT=5432"
if not defined DB_NAME     set "DB_NAME=mydb"
if not defined DB_USERNAME set "DB_USERNAME=postgres"
if not defined DB_PASSWORD set "DB_PASSWORD=postgres"

if not exist "%PROJECT_DIR%logs" mkdir "%PROJECT_DIR%logs"

echo WHODAS backend startup
echo Project: %PROJECT_DIR%
echo Java: %JAVA_BIN%
echo Database: jdbc:postgresql://%DB_HOST%:%DB_PORT%/%DB_NAME%
echo Database user: %DB_USERNAME%

start "WHODAS Patient Service" /D "%PROJECT_DIR%whodas-patient-service" "%JAVA_BIN%" -jar "%PROJECT_DIR%whodas-patient-service\target\whodas-patient-service-1.0.0.jar" --server.port=8081
start "WHODAS Questionnaire Service" /D "%PROJECT_DIR%whodas-questionnaire-service" "%JAVA_BIN%" -jar "%PROJECT_DIR%whodas-questionnaire-service\target\whodas-questionnaire-service-1.0.0.jar" --server.port=8082
start "WHODAS Assessment Service" /D "%PROJECT_DIR%whodas-assessment-service" "%JAVA_BIN%" -jar "%PROJECT_DIR%whodas-assessment-service\target\whodas-assessment-service-1.0.0.jar" --server.port=8083
start "WHODAS Certificate Service" /D "%PROJECT_DIR%whodas-certificate-service" "%JAVA_BIN%" -jar "%PROJECT_DIR%whodas-certificate-service\target\whodas-certificate-service-1.0.0.jar" --server.port=8084
timeout /t 5 /nobreak >nul
start "WHODAS Gateway" /D "%PROJECT_DIR%whodas-gateway" "%JAVA_BIN%" -jar "%PROJECT_DIR%whodas-gateway\target\whodas-gateway-1.0.0.jar" --server.port=8080

echo Backend services started
echo Patient: http://localhost:8081
echo Questionnaire: http://localhost:8082
echo Assessment: http://localhost:8083
echo Certificate: http://localhost:8084
echo Gateway: http://localhost:8080
