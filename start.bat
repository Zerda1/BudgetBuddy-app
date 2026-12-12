@echo off
setlocal

set "BACKEND_DIR=%~dp0backend"
set "JAR_FILE=%BACKEND_DIR%\target\budgetbuddy-0.1.0-SNAPSHOT.jar"

where java >nul 2>nul
if errorlevel 1 (
    echo Java was not found. Install Java 21 or later and add it to PATH.
    pause
    exit /b 1
)

if not exist "%JAR_FILE%" (
    echo BudgetBuddy executable was not found:
    echo "%JAR_FILE%"
    echo Build or copy the Spring Boot JAR to backend\target first.
    pause
    exit /b 1
)

start "BudgetBuddy" /D "%BACKEND_DIR%" cmd /k java -jar "%JAR_FILE%" --spring.profiles.active=local --server.port=8080

echo BudgetBuddy is starting. Keep the BudgetBuddy window open.
echo When startup completes, open http://localhost:8080
