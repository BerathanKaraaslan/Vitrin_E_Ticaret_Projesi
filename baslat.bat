@echo off
setlocal
chcp 65001 >nul
cd /d "%~dp0"
call "%~dp0calistir\java-bul.bat"
if errorlevel 1 (
    pause
    exit /b 1
)
if not exist "calistir\vitrin.jar" (
    echo Hazir uygulama bulunamadi. IntelliJ'den EticaretApplication sinifini calistirin.
    pause
    exit /b 1
)
echo Secilen Java: %VITRIN_JAVA_VERSION%
echo "%VITRIN_JAVA%"
echo Vitrin baslatiliyor. "Started EticaretApplication" gorununce tarayicida acin:
if defined PORT (echo http://localhost:%PORT%) else (echo http://localhost:8080)
echo Bu pencere acik kalmalidir. Durdurmak icin Ctrl+C kullanin.
"%VITRIN_JAVA%" -jar "calistir\vitrin.jar" %*
pause
