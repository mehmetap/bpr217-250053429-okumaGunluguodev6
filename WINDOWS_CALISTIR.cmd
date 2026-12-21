@echo off
REM Hazırlayan Mehmetcan Sütsatan - github.com/mehmetap
setlocal
cd /d "%~dp0"
echo Okuma Gunlugu baslatiliyor.
echo Ilk calistirmada Maven ve JavaFX internetten indirilebilir.
echo.
call "%~dp0mvnw.cmd" javafx:run
set "RESULT=%ERRORLEVEL%"
if not "%RESULT%"=="0" (
    echo.
    echo Baslatma basarisiz oldu. JAVA_HOME veya PATH icin JDK 25 gerekli.
    echo Hata cozum adimlari icin JAVA_FX_HATASI_COZUMU.md dosyasina bakin.
    pause
)
exit /b %RESULT%
