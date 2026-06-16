@echo off
chcp 65001 >nul
title GameHub 一键启动

echo ==========================================
echo    GameHub 游戏信息平台 - 一键启动脚本
echo ==========================================
echo.

:: 设置环境变量
set JAVA_HOME=C:\Users\TY-SN076\tools\jdk-17.0.19+10
set MAVEN_HOME=C:\Users\TY-SN076\tools\apache-maven-3.9.6
set MYSQL_HOME=C:\Users\TY-SN076\tools\mysql-8.0.36-winx64
set PATH=%JAVA_HOME%\bin;%MAVEN_HOME%\bin;%MYSQL_HOME%\bin;%PATH%

:: 启动 MySQL
echo [1/3] 启动 MySQL...
start /B "" "%MYSQL_HOME%\bin\mysqld.exe" --defaults-file="%MYSQL_HOME%\my.ini"
timeout /t 5 /nobreak >nul

:: 检查 MySQL
"%MYSQL_HOME%\bin\mysql.exe" -u root -p123456 -e "SELECT 1" >nul 2>&1
if %errorlevel% neq 0 (
    echo [!] MySQL 启动失败
    pause
    exit /b
)
echo      MySQL 已启动 (端口 3306)

:: 启动后端
echo [2/3] 启动后端...
cd /d "%~dp0backend"
start "GameHub Backend" cmd /k "set PATH=%JAVA_HOME%\bin;%MAVEN_HOME%\bin;%MYSQL_HOME%\bin;%PATH% && mvn spring-boot:run -q"
timeout /t 30 /nobreak >nul
echo      后端已启动 (端口 8080)

:: 启动前端
echo [3/3] 启动前端...
cd /d "%~dp0frontend"
start "GameHub Frontend" cmd /k "npx vite --host"
timeout /t 5 /nobreak >nul
echo      前端已启动 (端口 5173)

echo.
echo ==========================================
echo   启动完成！
echo.
echo   前端地址:   http://localhost:5173
echo   后端 API:   http://localhost:8080/api
echo   API 文档:   http://localhost:8080/api/doc.html
echo.
echo   管理员: gameadmin / admin123
echo   管理员: demo / demo123
echo ==========================================
echo.
pause
