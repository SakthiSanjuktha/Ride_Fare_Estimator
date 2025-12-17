@echo off
echo ======================================
echo  Ride Fare Estimator - Starting...
echo ======================================
echo.
echo This will start the Ride Fare Estimator application.
echo.
echo Requirements:
echo - Java 8 or higher
echo - SBT (Scala Build Tool)
echo.
echo The application will:
echo 1. Compile the Scala/Spark code
echo 2. Start the API server on http://localhost:8080
echo 3. Start Spark Web UI on http://localhost:4040
echo.
echo Press Ctrl+C to stop the application
echo.
echo ======================================
echo.

cd /d "%~dp0"

echo [1/2] Compiling project...
call sbt compile

if errorlevel 1 (
    echo.
    echo ERROR: Compilation failed!
    echo Please ensure SBT is installed and configured correctly.
    pause
    exit /b 1
)

echo.
echo [2/2] Starting server...
echo.
echo Opening browser windows...
timeout /t 3 /nobreak >nul
start http://localhost:8080
start http://localhost:4040

echo.
echo ======================================
echo  Server is starting...
echo ======================================
echo  Web Application: http://localhost:8080
echo  Spark Web UI:    http://localhost:4040
echo ======================================
echo.

call sbt "runMain com.ridefareestimator.ApiServer"

pause
