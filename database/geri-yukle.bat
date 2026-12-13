@echo off
setlocal
chcp 65001 >nul
if "%~1"=="" goto usage
if "%~2"=="" goto usage
set "VITRIN_BACKUP=%~f1"
set "VITRIN_TARGET=%~f2"
cd /d "%~dp0.."
call "calistir\java-bul.bat"
if errorlevel 1 exit /b 1
"%VITRIN_JAVA%" -Dloader.main=com.ekip.eticaret.tools.DatabaseRestore -cp "calistir\vitrin.jar" org.springframework.boot.loader.launch.PropertiesLauncher "%VITRIN_BACKUP%" "%VITRIN_TARGET%"
exit /b %errorlevel%
:usage
echo Kullanim: database\geri-yukle.bat "C:\yedek\vitrin-yedek.zip" ".\data-geri-yuklenen\vitrin"
echo Once uygulamayi durdurun. Mevcut veritabaninin uzerine yazilmaz.
exit /b 2
