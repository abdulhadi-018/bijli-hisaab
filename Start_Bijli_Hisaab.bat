@echo off
setlocal
cd /d "%~dp0"
title Bijli Hisaab - Local App

echo ================================================
echo   Bijli Hisaab - starting local web app
echo ================================================
echo.

if not exist "pom.xml" (
  echo ERROR: pom.xml was not found. Extract the project and run this file from its folder.
  pause
  exit /b 1
)

where java >nul 2>nul
if errorlevel 1 (
  echo ERROR: Java is not available on PATH. Install a Java 21 JDK.
  pause
  exit /b 1
)

java -version 2>&1 | findstr /R /C:"21\." >nul
if errorlevel 1 (
  echo ERROR: Java 21 is required. Check that Java 21 is first on PATH.
  java -version
  pause
  exit /b 1
)

echo Starting from: %CD%
echo Wait for "Tomcat started on port 8080", then open http://localhost:8080
echo Keep this window open while using Bijli Hisaab. Press Ctrl+C to stop.
echo.
call "%~dp0mvnw.cmd" spring-boot:run
set "APP_EXIT=%ERRORLEVEL%"
echo.
if not "%APP_EXIT%"=="0" echo The application stopped with an error. Review the messages above.
pause
exit /b %APP_EXIT%

