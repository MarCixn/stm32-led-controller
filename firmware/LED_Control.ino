// STM32 Blue Pill - LED Control via USB CDC Serial
// Sterowanie dioda PC13 przez USB Serial
// Kompatybilne z Android USB Serial

#define LED_PIN PC13

void setup() {
    Serial.begin(115200);

    pinMode(LED_PIN, OUTPUT);
    digitalWrite(LED_PIN, HIGH); // LED OFF (active low)

    // Czekaj na polaczenie USB
    while (!Serial) {
        delay(10);
    }

    Serial.println("STM32_LED_READY");
}

void loop() {
    if (Serial.available() > 0) {
        char cmd = Serial.read();

        switch (cmd) {
            case '1':
                digitalWrite(LED_PIN, LOW);  // LED ON
                Serial.println("LED:ON");
                break;

            case '0':
                digitalWrite(LED_PIN, HIGH); // LED OFF
                Serial.println("LED:OFF");
                break;

            case '?':
                if (digitalRead(LED_PIN) == LOW) {
                    Serial.println("LED:ON");
                } else {
                    Serial.println("LED:OFF");
                }
                break;

            case 't':
            case 'T':
                // Toggle
                if (digitalRead(LED_PIN) == LOW) {
                    digitalWrite(LED_PIN, HIGH);
                    Serial.println("LED:OFF");
                } else {
                    digitalWrite(LED_PIN, LOW);
                    Serial.println("LED:ON");
                }
                break;

            case 'p':
            case 'P':
                // Ping
                Serial.println("PONG");
                break;

            case '\n':
            case '\r':
                break;

            default:
                Serial.println("ERR:UNKNOWN");
                break;
        }
    }
}
