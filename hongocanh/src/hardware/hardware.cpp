#include "esp32-hal-gpio.h"
#include "hardware.h"

#include <Arduino.h>

#define PIN_RELAY 0
#define PIN_BUTTON 16

void relay_init(){
  pinMode(PIN_RELAY, OUTPUT);
  digitalWrite(PIN_RELAY, HIGH);
}

void relay_on(){
  digitalWrite(PIN_RELAY, LOW);
}

void relay_off(){
  
  digitalWrite(PIN_RELAY, HIGH);
}

void blink_relay(int ms){
  relay_on();
  delay(ms);
  relay_off();
  delay(ms);
} 


void button_init(){
  pinMode(PIN_BUTTON, INPUT_PULLUP);
  
}

bool read_button() {
  int pressedCount = 0;

  for (int i = 0; i < 5; i++) {
    if (digitalRead(PIN_BUTTON) == LOW) {
      pressedCount++;
    }

    delay(5);
  }

  return pressedCount >= 3;
}

bool button_control() {
  static bool previousPressed = false;

  bool currentPressed = read_button();

  // Chỉ xử lý tại thời điểm vừa nhấn xuống
  if (currentPressed && !previousPressed) {
    relay_toggle();
    previousPressed = currentPressed;
    return true;
  }

  previousPressed = currentPressed;
  return false;
}

void relay_toggle() {
  if (relay_is_on()) {
    relay_off();
  } else {
    relay_on();
  }
}

bool relay_is_on() {
  return digitalRead(PIN_RELAY) == LOW;
}
