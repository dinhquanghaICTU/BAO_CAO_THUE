#ifndef __SENSOR_H__
#define __SENSOR_H__ 



#include <Arduino.h>

bool sensor_setup(void);
bool sensor_read(void);

float sensor_get_temperature(void);
float sensor_get_humidity(void);


#endif // __SENSOR_H__