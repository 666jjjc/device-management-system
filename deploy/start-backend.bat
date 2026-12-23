@echo off
chcp 65001 >nul
set JAVA_HOME=<本机工具目录>\jdk-21.0.2
set PATH=%JAVA_HOME%\bin;<本机工具目录>\apache-maven-3.9.16\bin;%PATH%
cd /d "%~dp0..\backend"
echo [1/2] 正在打包后端...
call mvn -B -DskipTests clean package
if errorlevel 1 (
  echo 打包失败，请检查 Maven 与依赖
  pause
  exit /b 1
)
echo [2/2] 启动后端 http://localhost:8080
java -jar target\device-management-system.jar
pause