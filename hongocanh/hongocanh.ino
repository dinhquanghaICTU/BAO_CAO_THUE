
#include "src/middle/ble_manager.h"
#include "src/middle/sensor.h"
#include "src/hardware/hardware.h"
#include "src/middle/sensor.h"

void setup() {
  Serial.begin(115200);
  ble_setup();
  relay_init();
  sensor_setup();
}

void loop() {
  ble_control();
}