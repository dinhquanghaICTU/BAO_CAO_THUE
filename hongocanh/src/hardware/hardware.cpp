#include "esp32-hal-gpio.h"
#include "hardware.h"

#define PIN_RELAY 0

void relay_init(){
  pinMode(PIN_RELAY, OUTPUT);
  digitalWrite(PIN_RELAY, LOW);
}

void relay_on(){
  digitalWrite(PIN_RELAY, HIGH);
}

void relay_off(){
  digitalWrite(PIN_RELAY, LOW);
}

void blink_relay(int ms){
  relay_on();
  delay(ms);
  relay_off();
  delay(ms);
} 