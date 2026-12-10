// STM32 Blue Pill - LED Control via USB CDC Serial
// Sterowanie dioda PC13 przez USB Serial

#define LED_PIN PC13

void setup() {
    pinMode(LED_PIN, OUTPUT);

    // Migniecie na starcie - potwierdzenie ze firmware dziala
    for (int i = 0; i < 3; i++) {
        digitalWrite(LED_PIN, LOW);  // ON
        delay(100);
        digitalWrite(LED_PIN, HIGH); // OFF
        delay(100);
    }

    Serial.begin(115200);
    // NIE czekamy na Serial - moze blokowac!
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
