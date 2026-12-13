@echo off
rem JAVA_HOME ve sistem ayarlari degistirilmez. Yalniz bu calistirma icin Java secilir.
set "VITRIN_JAVA="
set "VITRIN_JAVA_VERSION="
set "VITRIN_CHECK_FILE=%TEMP%\vitrin-java-%RANDOM%-%RANDOM%.txt"
if defined VITRIN_JAVA_HOME call :try_java "%VITRIN_JAVA_HOME%\bin\java.exe"
if defined JAVA_HOME call :try_java "%JAVA_HOME%\bin\java.exe"
for /f "delims=" %%J in ('where java 2^>nul') do call :try_java "%%J"
for /d %%J in ("%USERPROFILE%\.jdks\*") do call :try_java "%%J\bin\java.exe"
for /d %%J in ("%ProgramFiles%\Java\*" "%ProgramFiles%\Eclipse Adoptium\*" "%ProgramFiles%\Microsoft\jdk-*") do call :try_java "%%J\bin\java.exe"
if exist "%VITRIN_CHECK_FILE%" del /q "%VITRIN_CHECK_FILE%" >nul 2>&1
if defined VITRIN_JAVA exit /b 0
echo Java 17-25 bulunamadi. IntelliJ'de sectiginiz JDK klasorunu VITRIN_JAVA_HOME olarak belirtebilirsiniz.
echo Ornek: set "VITRIN_JAVA_HOME=C:\Users\KULLANICI\.jdks\openjdk-25.0.1"
exit /b 1

:try_java
if defined VITRIN_JAVA exit /b 0
if not exist "%~1" exit /b 0
set "VITRIN_CANDIDATE_VERSION="
set "VITRIN_CANDIDATE_MAJOR="
"%~1" -version >"%VITRIN_CHECK_FILE%" 2>&1
if errorlevel 1 exit /b 0
for /f "usebackq tokens=1,3" %%A in ("%VITRIN_CHECK_FILE%") do (
    if "%%A"=="java" set "VITRIN_CANDIDATE_VERSION=%%~B"
    if "%%A"=="openjdk" set "VITRIN_CANDIDATE_VERSION=%%~B"
)
if not defined VITRIN_CANDIDATE_VERSION exit /b 0
for /f "tokens=1 delims=.-_" %%M in ("%VITRIN_CANDIDATE_VERSION%") do set "VITRIN_CANDIDATE_MAJOR=%%M"
if not defined VITRIN_CANDIDATE_MAJOR exit /b 0
for /f "delims=0123456789" %%N in ("%VITRIN_CANDIDATE_MAJOR%") do exit /b 0
if %VITRIN_CANDIDATE_MAJOR% LSS 17 exit /b 0
if %VITRIN_CANDIDATE_MAJOR% GTR 25 exit /b 0
set "VITRIN_JAVA=%~1"
set "VITRIN_JAVA_VERSION=%VITRIN_CANDIDATE_VERSION%"
exit /b 0
