@echo off
chcp 65001 >nul
echo ============================================
echo   STM32 LED Controller - Setup and Flash
echo ============================================
echo.

set PROJECT_DIR=%~dp0..
set TOOLS_DIR=%PROJECT_DIR%\tools
set FIRMWARE_DIR=%PROJECT_DIR%\firmware

:: Paths
set OPENOCD_DIR=%TOOLS_DIR%\xpack-openocd
set CLI_DIR=%TOOLS_DIR%\arduino-cli
set OPENOCD_EXE=%OPENOCD_DIR%\bin\openocd.exe
set CLI_EXE=%CLI_DIR%\arduino-cli.exe

echo [1/4] Sprawdzam OpenOCD...
if not exist "%OPENOCD_EXE%" (
    echo Pobieram OpenOCD...
    mkdir "%OPENOCD_DIR%" 2>nul
    powershell -Command "[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri 'https://github.com/xpack-dev-tools/openocd-xpack/releases/download/v0.12.0-3/xpack-openocd-0.12.0-3-win32-x64.zip' -OutFile '%TOOLS_DIR%\openocd.zip'"
    powershell -Command "Expand-Archive -Path '%TOOLS_DIR%\openocd.zip' -DestinationPath '%TOOLS_DIR%' -Force"
    ren "%TOOLS_DIR%\xpack-openocd-0.12.0-3" "xpack-openocd"
    del "%TOOLS_DIR%\openocd.zip"
    echo OpenOCD zainstalowany.
) else (
    echo OpenOCD OK.
)

echo.
echo [2/4] Sprawdzam Arduino CLI...
if not exist "%CLI_EXE%" (
    echo Pobieram Arduino CLI...
    mkdir "%CLI_DIR%" 2>nul
    powershell -Command "[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri 'https://github.com/arduino/arduino-cli/releases/download/v1.0.4/arduino-cli_1.0.4_Windows_64bit.zip' -OutFile '%TOOLS_DIR%\cli.zip'"
    powershell -Command "Expand-Archive -Path '%TOOLS_DIR%\cli.zip' -DestinationPath '%CLI_DIR%' -Force"
    del "%TOOLS_DIR%\cli.zip"

    echo Konfiguracja Arduino CLI...
    "%CLI_EXE%" config init --overwrite
    "%CLI_EXE%" config add board_manager.additional_urls https://github.com/stm32duino/BoardManagerFiles/raw/main/package_stmicroelectronics_index.json
    "%CLI_EXE%" core update-index

    echo Instalowanie STM32 core (moze zajac 2-3 min)...
    "%CLI_EXE%" core install STMicroelectronics:stm32
    echo Arduino CLI zainstalowany.
) else (
    echo Arduino CLI OK.
)

echo.
echo [3/4] Kompilacja firmware...
"%CLI_EXE%" compile --fqbn "STMicroelectronics:stm32:GenF1:pnum=BLUEPILL_F103C8,usb=CDCgen" --output-dir "%FIRMWARE_DIR%\build" "%FIRMWARE_DIR%"

if errorlevel 1 (
    echo.
    echo BLAD kompilacji!
    pause
    exit /b 1
)

echo.
echo [4/4] Wgrywanie na STM32...
set BIN_FILE=%FIRMWARE_DIR%\build\LED_Control.ino.bin
set SCRIPTS=%OPENOCD_DIR%\openocd\scripts

"%OPENOCD_EXE%" -f "%SCRIPTS%\interface\stlink.cfg" -f "%SCRIPTS%\target\stm32f1x.cfg" -c "program {%BIN_FILE%} 0x08000000 verify reset exit"

if errorlevel 1 (
    echo.
    echo BLAD wgrywania! Sprawdz:
    echo - Czy ST-Link jest podlaczony?
    echo - Kable: SWDIO-PA13, SWCLK-PA14, GND-GND
    echo - Sterowniki: https://www.st.com/en/development-tools/stsw-link009.html
    pause
    exit /b 1
)

echo.
echo ============================================
echo   SUKCES! Firmware wgrany.
echo ============================================
echo.
echo Teraz:
echo 1. Odlacz ST-Link
echo 2. Podlacz STM32 do telefonu przez USB OTG
echo 3. Uruchom aplikacje Android
echo.
pause
