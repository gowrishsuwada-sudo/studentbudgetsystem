@echo off
title Student Budget Management System
cd /d "%~dp0"

echo [1/2] Compiling Java classes...
javac -cp ".;lib/*" *.java
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERROR] Compilation failed.
    pause
    exit /b %ERRORLEVEL%
)

echo [2/2] Launching Application Window...
java -cp ".;lib/*" Main
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERROR] Application exited unexpectedly.
    pause
)
