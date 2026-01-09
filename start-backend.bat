@echo off
echo Setting up environment...
set GEMINI_API_KEY=AIzaSyBc5qaU8MzgZHjBCVJgHXc8v5nt89IMrQE
set GEMINI_MODEL=gemini-2.0-flash-exp

echo Starting Backend...
cd /d "%~dp0backend"
call mvn spring-boot:run

pause
