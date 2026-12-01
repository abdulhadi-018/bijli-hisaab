@echo off
setlocal
cd /d "%~dp0"
title Bijli Hisaab - Local App

echo ================================================
echo   Bijli Hisaab - starting local web app
echo ================================================
echo.

if not exist "pom.xml" (
  echo ERROR: pom.xml was not found.
  echo Extract the ZIP first, then run this file from the project folder.
  pause
  exit /b 1
)

where java >nul 2>nul
if errorlevel 1 (
  echo ERROR: Java is not available on PATH. Install JDK 21 or newer.
  pause
  exit /b 1
)

where mvn >nul 2>nul
if errorlevel 1 (
  echo ERROR: Maven is not available on PATH. Open a new terminal after installing Maven.
  pause
  exit /b 1
)

echo Starting from: %CD%
echo Wait for "Tomcat started on port 8080", then open http://localhost:8080
echo Keep this window open while using Bijli Hisaab.
echo Press Ctrl+C here to stop the app.
echo.
call mvn clean spring-boot:run
set "APP_EXIT=%ERRORLEVEL%"
echo.
if not "%APP_EXIT%"=="0" echo The application stopped with an error. Review the messages above.
pause
exit /b %APP_EXIT%
