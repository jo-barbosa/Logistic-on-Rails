
// Raspberry Pi Pico / Pico 2W — GPIO LED Scanner for breakout boards (e.g., Freenove)
//
// What it does:
// - Iterates through a set of GPIO pins.
// - Sets each pin as OUTPUT.
// - Drives HIGH then LOW (and a second cycle LOW then HIGH) to catch active-high and active-low LEDs.
// - Prints progress to Serial so you can watch which pin lights which LED.
//
// Notes:
// - You can add/remove pins in the `pins[]` list for your specific breakout.
// - If any pin is tied to another peripheral on your setup, comment it out.
//
// Tested ranges:
// - GP2..GP22: General-purpose GPIOs
// - GP26..GP28: ADC-capable, but usable as digital outputs
// Skipped by default:
// - GP0, GP1: often used for UART; include them only if safe on your board
// - GP23–GP25: GP25 is onboard LED on classic Pico (not Pico W/2W), but some kits still use it.

const int pins[] = {
  // 0, 1, // uncomment ONLY if you’re sure these are free on your setup
  2, 3, 4, 5, 6, 7,
  8, 9, 10, 11, 12, 13,
  14//, 15, 16, 17, 18, 19,
  //20, 21, 22,
  // 23, 24, // rarely broken out / special use on some boards
  //25,       // include GP25 in case your breakout routes an LED here
  //26, 27, 28
};

const int NUM_PINS = sizeof(pins) / sizeof(pins[0]);

void setup() {
  Serial.begin(9600);
  while (!Serial) { /* wait for USB CDC Serial on Pico */ }

  Serial.println("=== Raspberry Pi Pico GPIO LED Scanner ===");
  Serial.print("Testing ");
  Serial.print(NUM_PINS);
  Serial.println(" pins");

  // Set all candidate pins to OUTPUT initially
  for (int i = 0; i < NUM_PINS; i++) {
    pinMode(pins[i], OUTPUT);
    // Start LOW to avoid accidental active-low LEDs being on constantly
    digitalWrite(pins[i], LOW);
  }

  // If your Arduino core maps LED_BUILTIN on Pico via CYW43, leave it alone.
  // We won’t touch LED_BUILTIN here to avoid conflicts.
}

void pulsePin(int gpio, bool firstHigh) {
  // First pulse sequence: firstHigh ? HIGH->LOW : LOW->HIGH
  Serial.print("GPIO ");
  Serial.print(gpio);
  Serial.println(firstHigh ? " : HIGH then LOW" : " : LOW then HIGH");

  digitalWrite(gpio, firstHigh ? HIGH : LOW);
  delay(600);
  digitalWrite(gpio, firstHigh ? LOW : HIGH);
  delay(400);

  // Short off period before the next test
  digitalWrite(gpio, LOW);
  delay(300);
}

void loop() {
  for (int i = 0; i < NUM_PINS; i++) {
    int gpio = pins[i];

    // Try active-high behavior
    pulsePin(gpio, /*firstHigh=*/true);

    // Try active-low behavior (common on some boards)
    pulsePin(gpio, /*firstHigh=*/false);

    // Spacer to distinguish LEDs visually
    Serial.println("-----------------------------");
    delay(250);
  }

  Serial.println("Cycle complete. Repeating in 2 seconds...");
  delay(2000);
}
