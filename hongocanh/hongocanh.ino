
#include "src/middle/ble_manager.h"
#include "src/middle/sensor.h"
#include "src/hardware/hardware.h"

void setup() {
  Serial.begin(115200);
  ble_setup();
  relay_init();
}

void loop() {
  ble_control();
}