# STM32 LED Controller

Sterowanie diodą LED na STM32 Blue Pill przez aplikację Android (USB OTG).

## Struktura projektu

```
stm32-led-controller/
├── firmware/           # Kod STM32 (Arduino)
│   └── LED_Control.ino
├── android/            # Aplikacja Android (Kotlin)
│   └── app/
├── tools/              # Skrypty instalacyjne
│   └── setup_and_flash.bat
└── README.md
```

## Wymagania

### Sprzęt
- STM32F103C8T6 (Blue Pill)
- ST-Link V2 (do programowania)
- Kabel USB OTG (do połączenia z telefonem)
- Telefon Android z USB OTG

### Oprogramowanie (Windows)
- Git
- Android Studio (do budowania aplikacji)
- Arduino CLI + OpenOCD (instalowane automatycznie przez skrypt)

## Szybki start

### 1. Klonowanie repozytorium
```bash
git clone https://github.com/MarCixn/stm32-led-controller.git
cd stm32-led-controller
```

### 2. Wgranie firmware na STM32

Podłącz ST-Link do Blue Pill:
- SWDIO → PA13
- SWCLK → PA14
- GND → GND
- 3.3V → 3.3V (opcjonalnie)

Uruchom skrypt:
```bash
tools\setup_and_flash.bat
```

Skrypt automatycznie:
- Pobierze Arduino CLI i OpenOCD (jeśli brak)
- Zainstaluje STM32 core
- Skompiluje firmware
- Wgra na STM32

### 3. Budowanie aplikacji Android

Otwórz folder `android/` w Android Studio:
1. File → Open → wybierz folder `android`
2. Poczekaj na sync Gradle
3. Run → Run 'app' (lub zbuduj APK: Build → Build APK)

### 4. Użycie

1. Odłącz ST-Link od Blue Pill
2. Podłącz Blue Pill do telefonu przez USB OTG
3. Uruchom aplikację "STM32 LED"
4. Kliknij "Połącz"
5. Steruj diodą przyciskami ON/OFF

## Komendy Serial

| Komenda | Opis |
|---------|------|
| `1` | Włącz LED |
| `0` | Wyłącz LED |
| `t` | Toggle LED |
| `?` | Sprawdź stan |
| `p` | Ping (odpowiedź: PONG) |

## Rozwiązywanie problemów

### ST-Link nie wykryty
- Zainstaluj sterowniki: https://www.st.com/en/development-tools/stsw-link009.html
- Sprawdź połączenia kabli

### Aplikacja nie widzi urządzenia
- Upewnij się że firmware jest wgrany
- Sprawdź czy kabel USB OTG działa
- Zrestartuj aplikację po podłączeniu kabla

### Błąd kompilacji Android
- Upewnij się że masz Android Studio z SDK 34
- Wykonaj: File → Sync Project with Gradle Files

## Licencja

MIT
