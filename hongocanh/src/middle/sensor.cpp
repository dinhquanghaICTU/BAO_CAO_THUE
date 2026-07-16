#include "sensor.h"
#include <DHT.h>

#define DHT_PIN  4
#define DHT_TYPE DHT11

static DHT dht(DHT_PIN, DHT_TYPE);

static float temperature = 0.0f;
static float humidity = 0.0f;

bool sensor_setup(void) {
  dht.begin();

  Serial.println("DHT11 initialized");
  return true;
}

bool sensor_read(void) {
  float newHumidity = dht.readHumidity();
  float newTemperature = dht.readTemperature();

  if (isnan(newHumidity) || isnan(newTemperature)) {
    Serial.println("Khong doc duoc DHT11");
    return false;
  }

  humidity = newHumidity;
  temperature = newTemperature;

  return true;
}

float sensor_get_temperature(void) {
  return temperature;
}

float sensor_get_humidity(void) {
  return humidity;
}