#ifndef __BLE_MANAGER_H__
#define __BLE_MANAGER_H__

#include <Arduino.h>

void ble_setup();
void ble_control();
void handle_write(const String& txt);

void ble_notify_sensor(float temperature, float humidity);
void ble_notify_relay(bool relayOn);

#endif //__BLE_MANAGER_H__
