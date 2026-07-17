


#include "ble_manager.h"
#include <Arduino.h>
#include <BLEDevice.h>
#include <BLEServer.h>
#include <BLEUtils.h>
#include <BLE2902.h>
#include "src/middle/sensor.h"

#include "src/hardware/hardware.h"

BLEServer *pServer = NULL;
BLECharacteristic *pTxCharacteristic;
bool deviceConnected = false;
bool oldDeviceConnected = false;
uint8_t txValue = 0;


unsigned long previousSensorTime = 0;

#define SERVICE_UUID           "6E400001-B5A3-F393-E0A9-E50E24DCCA9E"  
#define CHARACTERISTIC_UUID_RX "6E400002-B5A3-F393-E0A9-E50E24DCCA9E"
#define CHARACTERISTIC_UUID_TX "6E400003-B5A3-F393-E0A9-E50E24DCCA9E"

class MyServerCallbacks : public BLEServerCallbacks {
  void onConnect(BLEServer *pServer) {
    // Serial.println("==========================================");
    deviceConnected = true;
    Serial.println("Device connected");
  };

  void onDisconnect(BLEServer *pServer) {
    deviceConnected = false;
    Serial.println("Device disconnected");
  }
};

class MyCallbacks : public BLECharacteristicCallbacks {
  void onWrite(BLECharacteristic *pCharacteristic) {
    String rxValue = pCharacteristic->getValue();

    if (rxValue.length() > 0) {
      
      
      for (int i = 0; i < rxValue.length(); i++) {
        Serial.print(rxValue[i]);
      }

      rxValue.trim();
      handle_write(rxValue);
    //  Serial.println(rxValue);
      Serial.println();
      
    }
  }
};



void ble_setup(){
  BLEDevice::init("NGOC_ANH_BLE");

  
  pServer = BLEDevice::createServer();
  pServer->setCallbacks(new MyServerCallbacks());

  
  BLEService *pService = pServer->createService(SERVICE_UUID);

  
  pTxCharacteristic = pService->createCharacteristic(CHARACTERISTIC_UUID_TX, BLECharacteristic::PROPERTY_NOTIFY);

  
  pTxCharacteristic->addDescriptor(new BLE2902());

  BLECharacteristic *pRxCharacteristic = pService->createCharacteristic(CHARACTERISTIC_UUID_RX, BLECharacteristic::PROPERTY_WRITE);

  pRxCharacteristic->setCallbacks(new MyCallbacks());

  
  pService->start();

  
  pServer->getAdvertising()->start();
  Serial.println("lan dau phat quang ba cho client ket noi");
}



void ble_control(){
  if (!deviceConnected && oldDeviceConnected) {
    delay(500);                   
    pServer->startAdvertising();  
    Serial.println("ban quang ba lai sau khi ngat ket noi ");
    oldDeviceConnected = false;
  }
  
  if (deviceConnected && !oldDeviceConnected) {
    
    oldDeviceConnected = true;
  }
  if (button_control()) {
    bool relayOn = relay_is_on();
    Serial.printf("Button toggled relay: %s\r\n", relayOn ? "ON" : "OFF");
    ble_notify_relay(relayOn);
  }
  if (millis() - previousSensorTime >= 2000) {
    previousSensorTime = millis();

    if (sensor_read()) {
      float temperature = sensor_get_temperature();
      float humidity = sensor_get_humidity();

      Serial.printf(
        "Nhiet do: %.1f C, Do am: %.1f %%\r\n",
        temperature,
        humidity
      );

      // pTxCharacteristic->setValue("RELAY_OFF");
      // pTxCharacteristic->notify();

      ble_notify_sensor(temperature, humidity);
    }
  }
}


void handle_write(const String& txt) {
  if (txt == "RELAY_ON") {
    relay_on();
    ble_notify_relay(true);
  } else if (txt == "RELAY_OFF") {
    relay_off();
    ble_notify_relay(false);
  } else {
    Serial.printf(
      "Chuoi khong hop le: %s\r\n",
      txt.c_str()
    );
  }
}

void ble_notify_relay(bool relayOn) {
  if (!deviceConnected || pTxCharacteristic == nullptr) {
    return;
  }

  const char *message = relayOn ? "RELAY_ON" : "RELAY_OFF";
  pTxCharacteristic->setValue(message);
  pTxCharacteristic->notify();

  Serial.printf("BLE relay notify: %s\r\n", message);
}


void ble_notify_sensor(float temperature, float humidity) {
  if (!deviceConnected || pTxCharacteristic == nullptr) {
    return;
  }

  char data[64];

  snprintf(
    data,
    sizeof(data),
    "{\"temperature\":%.1f,\"humidity\":%.1f}",
    temperature,
    humidity
  );

  pTxCharacteristic->setValue(data);
  pTxCharacteristic->notify();

  Serial.print("BLE sent: ");
  Serial.println(data);
}
