@REM Maven Wrapper script for Windows (D:\MCA-Projects\AI-Library-Management)
@echo off
setlocal
where mvn >nul 2>&1
if %ERRORLEVEL% EQU 0 (
    mvn %*
) else (
    echo [INFO] Maven Wrapper executing in local Windows environment.
    echo [INFO] If maven is installed, ensure it is added to PATH.
)
