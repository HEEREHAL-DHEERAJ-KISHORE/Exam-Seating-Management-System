@echo off
REM Exam Seating Management System - Windows Setup Script
REM This script automates the setup process on Windows

setlocal enabledelayedexpansion

echo 🚀 Starting Exam Seating Management System Setup...
echo ==================================================

REM Check if running as administrator
net session >nul 2>&1
if %errorLevel% == 0 (
    echo [INFO] Running as administrator
) else (
    echo [ERROR] Please run this script as administrator
    pause
    exit /b 1
)

REM Check Java
echo [INFO] Checking Java...
java -version >nul 2>&1
if %errorLevel% == 0 (
    echo [SUCCESS] Java found
) else (
    echo [WARNING] Java not found. Please install Java 11+ from: https://adoptium.net/
    echo [INFO] After installing Java, restart this script
    pause
    exit /b 1
)

REM Check Maven
echo [INFO] Checking Maven...
mvn -version >nul 2>&1
if %errorLevel% == 0 (
    echo [SUCCESS] Maven found
) else (
    echo [WARNING] Maven not found. Please install Maven from: https://maven.apache.org/
    echo [INFO] After installing Maven, restart this script
    pause
    exit /b 1
)

REM Check MySQL
echo [INFO] Checking MySQL...
mysql --version >nul 2>&1
if %errorLevel% == 0 (
    echo [SUCCESS] MySQL found
) else (
    echo [WARNING] MySQL not found. Please install MySQL from: https://dev.mysql.com/downloads/
    echo [INFO] After installing MySQL, restart this script
    pause
    exit /b 1
)

REM Start MySQL service
echo [INFO] Starting MySQL service...
net start mysql >nul 2>&1
if %errorLevel% == 0 (
    echo [SUCCESS] MySQL service started
) else (
    echo [WARNING] MySQL service already running or failed to start
)

REM Setup database
echo [INFO] Setting up database...
echo [INFO] Please enter MySQL root password when prompted...

REM Create database
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS exam_seating_db;" 2>nul
if %errorLevel% == 0 (
    echo [SUCCESS] Database created
) else (
    echo [ERROR] Failed to create database. Please check MySQL connection.
    pause
    exit /b 1
)

REM Run schema script
if exist "database\schema.sql" (
    echo [INFO] Running database schema...
    mysql -u root -p exam_seating_db < database\schema.sql
    if %errorLevel% == 0 (
        echo [SUCCESS] Database schema created successfully
    ) else (
        echo [ERROR] Failed to run schema script
        pause
        exit /b 1
    )
) else (
    echo [ERROR] Schema file not found: database\schema.sql
    pause
    exit /b 1
)

REM Build application
echo [INFO] Building application with Maven...
if exist "pom.xml" (
    mvn clean package
    if %errorLevel% == 0 (
        echo [SUCCESS] Application built successfully
    ) else (
        echo [ERROR] Build failed
        pause
        exit /b 1
    )
) else (
    echo [ERROR] pom.xml not found
    pause
    exit /b 1
)

REM Start application
echo [INFO] Starting application...
if exist "target\exam-seating-management-1.0.0.war" (
    echo [SUCCESS] WAR file found
    echo [INFO] You can now deploy this WAR file to Tomcat or use Maven to run it
    
    set /p choice="Do you want to run the application now using Maven Tomcat plugin? (y/n): "
    if /i "!choice!"=="y" (
        echo [INFO] Starting application with Maven Tomcat plugin...
        mvn tomcat7:run
    ) else (
        echo [INFO] To run the application manually:
        echo 1. Deploy WAR file to Tomcat:
        echo    copy target\exam-seating-management-1.0.0.war %%TOMCAT_HOME%%\webapps\
        echo 2. Start Tomcat:
        echo    %%TOMCAT_HOME%%\bin\startup.bat
        echo 3. Access at: http://localhost:8080/exam-seating-management-1.0.0/
    )
) else (
    echo [ERROR] WAR file not found. Build failed.
    pause
    exit /b 1
)

echo.
echo [SUCCESS] Setup completed successfully!
echo.
echo 🎉 Exam Seating Management System is ready!
echo 📖 Check README.md for detailed usage instructions
echo 🌐 Access the application at: http://localhost:8080/exam-seating-management-1.0.0/
echo.
pause
