@echo off
chcp 65001 >nul
title 小程序开发模式编译

echo ===================================
echo  启动微信小程序开发模式编译
echo ===================================
echo.
echo 编译完成后，请在微信开发者工具中导入：
echo   %~dp0dist\dev\mp-weixin
echo.
echo 正在编译，请稍候...
echo.

cmd /C "cd /d %~dp0 && set UNI_INPUT_DIR=%~dp0src&& set UNI_OUTPUT_DIR=%~dp0dist\dev\mp-weixin&& npm run build:mp-weixin"

echo.
echo 编译完成！请在微信开发者工具中导入上方目录。
echo.
pause
