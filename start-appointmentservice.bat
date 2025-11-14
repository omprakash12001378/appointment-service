@echo off
echo ========================================
echo Starting Appointment Service
echo ========================================
echo.
echo Appointment Service will be available at:
echo - Via Gateway: http://localhost:8080/api/appointments
echo - Direct: http://localhost:8084/api/appointments
echo.
echo IMPORTANT: Make sure Eureka, Gateway, Patient and Doctor services are running!
echo.
cd /d "%~dp0"
call mvnw.cmd spring-boot:run

