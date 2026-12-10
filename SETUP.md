# Instrukcja konfiguracji środowiska

## Wymagania systemowe

- Windows 10/11 (64-bit)
- 8GB+ RAM
- 20GB wolnego miejsca na dysku
- Połączenie z internetem

---

## CZĘŚĆ 1: Środowisko Android (do rozwijania aplikacji)

### Krok 1: Zainstaluj Android Studio

1. Pobierz Android Studio: https://developer.android.com/studio
2. Uruchom instalator i zainstaluj z domyślnymi opcjami
3. Po instalacji uruchom Android Studio
4. Przejdź przez Setup Wizard - zainstaluje Android SDK

### Krok 2: Sklonuj repozytorium

```bash
git clone https://github.com/MarCixn/stm32-led-controller.git
cd stm32-led-controller
```

### Krok 3: Otwórz projekt w Android Studio

1. File → Open
2. Wybierz folder `stm32-led-controller/android`
3. Poczekaj na sync Gradle (może potrwać kilka minut)
4. Jeśli pojawi się błąd SDK - kliknij "Install missing SDK"

### Krok 4: Zbuduj APK

**Z Android Studio:**
- Build → Build Bundle(s) / APK(s) → Build APK(s)
- APK będzie w: `android/app/build/outputs/apk/debug/app-debug.apk`

**Z linii poleceń:**
```bash
cd android
gradlew.bat assembleDebug
```

### Krok 5: Zainstaluj APK na telefonie

**Opcja A - przez USB:**
1. Włącz "Debugowanie USB" na telefonie (Ustawienia → Opcje programisty)
2. Podłącz telefon do komputera
3. W Android Studio: Run → Run 'app'

**Opcja B - ręcznie:**
1. Skopiuj APK na telefon
2. Otwórz plik i zainstaluj (zezwól na instalację z nieznanych źródeł)

---

## CZĘŚĆ 2: Środowisko STM32 (do rozwijania firmware)

### Krok 1: Uruchom skrypt instalacyjny

```bash
cd stm32-led-controller
tools\setup_and_flash.bat
```

Skrypt automatycznie pobierze i zainstaluje:
- Arduino CLI
- OpenOCD (do programowania przez ST-Link)
- STM32 Arduino Core

### Krok 2: Podłącz ST-Link do Blue Pill

```
ST-Link     Blue Pill
-------     ---------
SWDIO   →   PA13 (SWDIO)
SWCLK   →   PA14 (SWCLK)
GND     →   GND
3.3V    →   3.3V (opcjonalnie)
```

### Krok 3: Wgraj firmware

Uruchom ponownie:
```bash
tools\setup_and_flash.bat
```

Jeśli ST-Link nie jest wykrywany:
1. Zainstaluj sterowniki: https://www.st.com/en/development-tools/stsw-link009.html
2. Przytrzymaj RESET na płytce podczas flashowania

---

## CZĘŚĆ 3: Struktura projektu

```
stm32-led-controller/
│
├── android/                    # Aplikacja Android
│   ├── app/
│   │   ├── src/main/
│   │   │   ├── java/.../MainActivity.kt    # Główna logika
│   │   │   └── res/
│   │   │       ├── layout/activity_main.xml # UI
│   │   │       ├── values/                  # Kolory, stringi
│   │   │       └── drawable/                # Grafiki
│   │   └── build.gradle                     # Zależności
│   └── build.gradle                         # Konfiguracja projektu
│
├── firmware/                   # Kod STM32
│   └── firmware.ino            # Główny plik Arduino
│
├── tools/                      # Narzędzia
│   └── setup_and_flash.bat     # Skrypt instalacji i flashowania
│
└── docs/                       # Dokumentacja (opcjonalnie)
```

---

## CZĘŚĆ 4: Jak rozwijać projekt

### Modyfikacja aplikacji Android

1. Otwórz `android/` w Android Studio
2. Edytuj pliki w `app/src/main/`
3. Zbuduj i przetestuj: Run → Run 'app'

**Główne pliki:**
- `MainActivity.kt` - logika połączenia USB i obsługa przycisków
- `activity_main.xml` - wygląd interfejsu
- `colors.xml` - kolory aplikacji

### Modyfikacja firmware STM32

1. Edytuj `firmware/firmware.ino`
2. Uruchom `tools\setup_and_flash.bat`

**Dodawanie nowych komend:**
```cpp
case 'x':  // Nowa komenda
    // Twój kod
    Serial.println("RESPONSE");
    break;
```

### Protokół komunikacji

| Komenda | Odpowiedź | Opis |
|---------|-----------|------|
| `1` | `LED:ON` | Włącz LED |
| `0` | `LED:OFF` | Wyłącz LED |
| `t` | `LED:ON/OFF` | Toggle |
| `?` | `LED:ON/OFF` | Sprawdź stan |
| `p` | `PONG` | Test połączenia |

---

## CZĘŚĆ 5: Rozwiązywanie problemów

### Android Studio nie widzi SDK
```
File → Project Structure → SDK Location
Ustaw ścieżkę: C:\Users\[USER]\AppData\Local\Android\Sdk
```

### Gradle sync failed
```bash
cd android
gradlew.bat --stop
gradlew.bat clean
gradlew.bat assembleDebug
```

### ST-Link nie wykryty
1. Sprawdź Device Manager - powinien być "STM32 STLink"
2. Zainstaluj sterowniki ze strony ST
3. Użyj innego portu USB

### Aplikacja nie łączy się z STM32
1. Sprawdź czy dioda mruga 3x po włączeniu (firmware działa)
2. Użyj innego kabla USB OTG
3. Zrestartuj aplikację po podłączeniu kabla
4. Sprawdź uprawnienia USB w ustawieniach telefonu

### Dioda nie reaguje ale TX/RX działa
1. Sprawdź czy firmware jest aktualny (3x mrugnięcie na starcie)
2. Upewnij się że używasz właściwego firmware (CDC, nie HID)

---

## CZĘŚĆ 6: Przydatne komendy

### Android
```bash
# Zbuduj debug APK
cd android && gradlew.bat assembleDebug

# Zbuduj release APK
cd android && gradlew.bat assembleRelease

# Wyczyść projekt
cd android && gradlew.bat clean
```

### STM32
```bash
# Kompilacja bez flashowania
arduino-cli compile --fqbn "STMicroelectronics:stm32:GenF1:pnum=BLUEPILL_F103C8,usb=CDCgen" firmware/

# Tylko flash (bez kompilacji)
openocd -f interface/stlink.cfg -f target/stm32f1x.cfg -c "program firmware/build/firmware.ino.bin 0x08000000 verify reset exit"
```

---

## Kontakt

Repozytorium: https://github.com/MarCixn/stm32-led-controller
