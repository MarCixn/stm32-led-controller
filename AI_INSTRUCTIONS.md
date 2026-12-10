# Instrukcje dla Agenta AI

## O projekcie

To jest projekt sterowania diodą LED na STM32 Blue Pill (STM32F103C8T6) przez aplikację Android via USB OTG.

## Struktura projektu

```
stm32-led-controller/
├── firmware/              # Kod Arduino dla STM32
│   └── firmware.ino       # Główny plik firmware (USB CDC Serial)
├── android/               # Aplikacja Android (Kotlin)
│   └── app/src/main/
│       ├── java/com/stm32/ledcontroller/
│       │   └── MainActivity.kt    # Główna aktywność
│       └── res/                   # Zasoby (layout, drawable, values)
├── tools/
│   └── setup_and_flash.bat        # Skrypt instalacji narzędzi i flashowania
├── STM32_LED_Control.apk          # Gotowy APK
└── README.md
```

## Protokół komunikacji USB Serial

Firmware używa USB CDC (Virtual COM Port) z baudrate 115200.

### Komendy (wysyłane do STM32):
| Komenda | Opis |
|---------|------|
| `1` | Włącz LED (PC13 = LOW) |
| `0` | Wyłącz LED (PC13 = HIGH) |
| `t` lub `T` | Toggle LED |
| `?` | Zapytaj o stan LED |
| `p` lub `P` | Ping (test połączenia) |

### Odpowiedzi (od STM32):
| Odpowiedź | Znaczenie |
|-----------|-----------|
| `STM32_LED_READY` | Urządzenie gotowe (wysyłane po starcie) |
| `LED:ON` | LED jest włączony |
| `LED:OFF` | LED jest wyłączony |
| `PONG` | Odpowiedź na ping |
| `ERR:UNKNOWN` | Nieznana komenda |

## Jak rozbudować projekt

### Dodanie nowych komend do firmware:
1. Edytuj `firmware/firmware.ino`
2. Dodaj nowy `case` w `switch(cmd)` w funkcji `loop()`
3. Skompiluj i wgraj przez `tools/setup_and_flash.bat`

### Dodanie nowych funkcji do aplikacji Android:
1. Edytuj `android/app/src/main/java/com/stm32/ledcontroller/MainActivity.kt`
2. Funkcja `sendCommand(cmd: String)` wysyła komendy do STM32
3. Funkcja `onNewData(data: ByteArray)` odbiera odpowiedzi
4. Zbuduj APK: `cd android && gradlew.bat assembleDebug`

## Wymagania do kompilacji

### Windows:
- **Firmware STM32**: Uruchom `tools/setup_and_flash.bat` - automatycznie pobierze Arduino CLI, OpenOCD i STM32 core
- **Aplikacja Android**: Android Studio lub Android SDK z Gradle

### Sprzęt:
- STM32F103C8T6 (Blue Pill)
- ST-Link V2 (do programowania)
- Kabel USB OTG (do połączenia z telefonem Android)

## Pinout STM32 Blue Pill

```
LED wbudowany: PC13 (active LOW - stan niski = LED świeci)

ST-Link:
- SWDIO -> PA13
- SWCLK -> PA14
- GND   -> GND
- 3.3V  -> 3.3V (opcjonalnie)
```

## Biblioteki używane

### Android:
- `com.github.mik3y:usb-serial-for-android:3.7.0` - obsługa USB Serial

### STM32:
- Arduino Core for STM32 (STMicroelectronics)
- USBDevice library (USB CDC)

## Typowe problemy

### ST-Link nie wykryty:
- Zainstaluj sterowniki: https://www.st.com/en/development-tools/stsw-link009.html
- Przytrzymaj RESET podczas flashowania

### Aplikacja nie widzi urządzenia:
- Sprawdź czy firmware jest wgrany (dioda powinna krótko mrugnąć po podłączeniu zasilania)
- Użyj innego kabla USB OTG
- Zrestartuj aplikację po podłączeniu kabla

### Błąd kompilacji Android:
- Upewnij się że SDK 34 jest zainstalowane
- Sprawdź `local.properties` - musi wskazywać na Android SDK

## Rozszerzenie projektu - pomysły

1. **Więcej GPIO**: Dodaj sterowanie innymi pinami (PA0-PA7, PB0-PB15)
2. **PWM**: Dodaj płynną regulację jasności LED
3. **Odczyt ADC**: Dodaj odczyt napięcia z pinów analogowych
4. **I2C/SPI**: Podłącz czujniki i wyświetlacze
5. **Zapisywanie stanu**: Użyj EEPROM do zapamiętania ustawień

## Kontakt z firmware

Aplikacja Android automatycznie:
1. Szuka urządzeń USB Serial (VID: 0x0483 - STMicroelectronics)
2. Otwiera port z baudrate 115200
3. Nasłuchuje odpowiedzi w osobnym wątku
4. Parsuje odpowiedzi i aktualizuje UI
