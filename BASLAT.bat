@echo off
chcp 65001 >nul
cd /d "%~dp0"

where java >nul 2>&1
if errorlevel 1 (
    echo [HATA] Java bulunamadi. Lutfen Java 11 veya ustunu kurun ^(https://adoptium.net^).
    pause
    exit /b 1
)

where javac >nul 2>&1
if errorlevel 1 (
    echo [HATA] javac bulunamadi. Lutfen JDK ^(11 veya ustu^) kurulu oldugundan emin olun.
    pause
    exit /b 1
)

if not exist "out" mkdir "out"

echo Derleniyor...
javac -encoding UTF-8 -cp "lib/*" -d out src\main\java\com\dogununkizlari\*.java
if errorlevel 1 (
    echo [HATA] Derleme sirasinda hata olustu.
    pause
    exit /b 1
)

copy /y "src\main\resources\index.html" "out\index.html" >nul
if errorlevel 1 (
    echo [HATA] index.html kopyalanamadi.
    pause
    exit /b 1
)

echo Uygulama baslatiliyor...
java -cp "out;lib/*" com.dogununkizlari.Main
if errorlevel 1 (
    echo [HATA] Uygulama beklenmeyen bir sekilde sonlandi.
    pause
    exit /b 1
)
