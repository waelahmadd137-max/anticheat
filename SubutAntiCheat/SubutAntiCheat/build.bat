@echo off
echo ========================================
echo SubutAntiCheat Build Script
echo ========================================
echo.

REM Check if Maven is installed
where mvn >nul 2>nul
if %errorlevel% neq 0 (
    echo ERROR: Maven is not installed or not in PATH
    echo.
    echo Please install Maven from: https://maven.apache.org/download.cgi
    echo Then add it to your PATH environment variable
    echo.
    pause
    exit /b 1
)

echo Maven found! Building plugin...
echo.

REM Build the plugin
call mvn clean package

if %errorlevel% equ 0 (
    echo.
    echo ========================================
    echo BUILD SUCCESSFUL!
    echo ========================================
    echo.
    echo Your plugin JAR is ready at:
    echo target\SubutAntiCheat-1.0.0.jar
    echo.
    echo Copy this file to your server's plugins folder
    echo.
) else (
    echo.
    echo ========================================
    echo BUILD FAILED!
    echo ========================================
    echo.
    echo Please check the errors above
    echo.
)

pause
