@echo off
chcp 65001 >nul
title Fix HBuilderX 4.87 Compile Error

echo ============================================
echo  Fix: Updating dcloudio packages to match
echo  HBuilderX 4.87 (alpha-5000320260310001)
echo ============================================
echo.

cd /d "d:\gongyinglian\20260102181630\platform-miniapp"

echo Step 1: Cleaning old node_modules...
if exist "node_modules" (
    rmdir /s /q "node_modules"
    echo   [OK] node_modules deleted
)
if exist "package-lock.json" (
    del /f /q "package-lock.json"
    echo   [OK] package-lock.json deleted
)

echo.
echo Step 2: Installing packages (this may take 1-2 minutes)...
npm install

if %errorlevel% neq 0 (
    echo.
    echo [ERROR] npm install failed! Check your network connection.
    pause
    exit /b 1
)

echo.
echo ============================================
echo  SUCCESS! Now go back to HBuilderX and
echo  click "Compile" again.
echo ============================================
echo.
pause
