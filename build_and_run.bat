@echo off
rem Builds the dashboard if needed, and opens it.
cd /d "%~dp0"
call gradlew.bat run
