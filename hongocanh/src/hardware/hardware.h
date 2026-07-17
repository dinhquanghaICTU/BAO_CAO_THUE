#ifndef __HARDWARE_H__
#define __HARDWARE_H__


void relay_init();
void relay_on();
void relay_off();
void blink_relay(int ms);
void button_init();
bool read_button();

void relay_toggle();
bool relay_is_on();
bool button_control();

#endif //__HARDWARE_H__
