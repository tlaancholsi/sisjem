@echo off
setlocal
cd /d "%~dp0"

rem ============================================================
rem  SISJEM - kompilasi dan jalankan TANPA Maven.
rem  Cukup klik dua kali file ini (atau jalankan dari CMD).
rem  Syarat: JDK terpasang dan folder lib berisi JavaFX SDK serta
rem  driver MySQL Connector/J (versi berapa pun).
rem ============================================================

where javac >nul 2>nul
if errorlevel 1 (
    echo [ERROR] javac tidak ditemukan. Pasang JDK dan pastikan folder bin milik JDK ada di PATH.
    pause
    exit /b 1
)

rem --- Cari JavaFX SDK dan jar MySQL di dalam lib (subfolder mana pun, nama folder bebas)
set "JFX="
for /r "lib" %%F in (javafx.controls.j*) do set "JFX=%%~dpF"
set "MYSQL="
for /r "lib" %%F in (mysql-connector-j-*.jar) do set "MYSQL=%%~fF"

if not defined JFX (
    echo [ERROR] File javafx.controls.jar tidak ditemukan di folder lib. Periksa folder JavaFX SDK.
    pause
    exit /b 1
)
if not defined MYSQL (
    echo [ERROR] File mysql-connector-j-xxx.jar tidak ditemukan di folder lib.
    pause
    exit /b 1
)
rem Hapus tanda backslash di akhir path agar tidak merusak tanda kutip pada perintah java
if "%JFX:~-1%"=="\" set "JFX=%JFX:~0,-1%"

echo JavaFX : %JFX%
echo MySQL  : %MYSQL%
echo.

if not exist bin mkdir bin

echo Mengompilasi...
javac -encoding UTF-8 --module-path "%JFX%" --add-modules javafx.controls,javafx.fxml -cp "%MYSQL%" -sourcepath src -d bin src\com\sisjem\Main.java
if errorlevel 1 (
    echo.
    echo [ERROR] Kompilasi gagal. Periksa pesan di atas.
    pause
    exit /b 1
)

echo Menjalankan SISJEM...
java --module-path "%JFX%" --add-modules javafx.controls,javafx.fxml -cp "bin;%MYSQL%" com.sisjem.Main
if errorlevel 1 (
    echo.
    echo [ERROR] Aplikasi berhenti dengan error. Periksa pesan di atas.
    pause
)
endlocal