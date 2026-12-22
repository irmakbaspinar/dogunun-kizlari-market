@echo off
chcp 65001 >nul
cd /d "%~dp0"

if exist "out\com\dogununkizlari\Main.class" (
    java -cp "out;lib/*" com.dogununkizlari.Main kapat
) else (
    powershell -NoProfile -Command "try { Invoke-WebRequest -Method POST -Uri 'http://127.0.0.1:8766/kapat' -Headers @{'X-Market'='1'} -UseBasicParsing -TimeoutSec 3 | Out-Null; Write-Host 'Uygulama kapatildi.' } catch { Write-Host 'Calisan bir uygulama bulunamadi.' }"
)
