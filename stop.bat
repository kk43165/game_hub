@echo off
chcp 65001 >nul
echo 正在停止 GameHub 服务...

:: 停止 MySQL
set MYSQL_HOME=C:\Users\TY-SN076\tools\mysql-8.0.36-winx64
"%MYSQL_HOME%\bin\mysqladmin.exe" -u root -p123456 shutdown 2>nul
echo [OK] MySQL 已停止

:: 停止 Java/Maven 进程
taskkill /f /fi "WINDOWTITLE eq GameHub Backend" 2>nul
echo [OK] 后端已停止

:: 停止前端
taskkill /f /fi "WINDOWTITLE eq GameHub Frontend" 2>nul
echo [OK] 前端已停止

echo.
echo 所有服务已停止。
pause
