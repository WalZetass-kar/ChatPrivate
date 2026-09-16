@echo off
echo ==============================================
echo   Menginstall DuoChat ke Perangkat Android...
echo ==============================================
echo Menunggu perangkat HP / emulator terhubung via ADB...
adb wait-for-device
echo Perangkat terdeteksi! Menginstall app-debug.apk...
adb install -r -t "app\build\outputs\apk\debug\app-debug.apk"
if %ERRORLEVEL% equ 0 (
    echo.
    echo Berhasil menginstall! Membuka DuoChat...
    adb shell am start -n com.duochat.app/.MainActivity
) else (
    echo.
    echo Gagal menginstall. Pastikan USB Debugging aktif di HP.
)
pause
