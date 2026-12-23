@echo off
chcp 65001 >nul
set MYSQL=<本机工具目录>\MySQL8.0.34\mysql-8.0.44-winx64\bin\mysql.exe
set SQL=%~dp0..\sql\init.sql
echo 正在初始化数据库 device_management ...
"%MYSQL%" --host=127.0.0.1 --port=3306 -udms -pYOUR_DB_PASSWORD --default-character-set=utf8mb4 -e "source %SQL:\=/%"
pause