# HỒ NGỌC ANH — ESP32 Smart Home

Repository gồm hai project độc lập:

## ESP32 firmware

Thư mục: [`hongocanh/`](hongocanh/)

- Arduino/ESP32 firmware
- BLE server điều khiển relay
- Đọc cảm biến nhiệt độ và độ ẩm DHT11
- Gửi dữ liệu cảm biến qua BLE notification

Mở file `hongocanh/hongocanh.ino` bằng Arduino IDE để build và upload.

## Android application

Thư mục: [`android/HONGOCANHAPP/`](android/HONGOCANHAPP/)

- Ứng dụng Android viết bằng Kotlin và Jetpack Compose
- Dashboard nhiệt độ, độ ẩm
- Điều khiển bật/tắt quạt
- Nhấn giữ thẻ quạt để cài ngưỡng nhiệt độ tự động

Mở riêng thư mục `android/HONGOCANHAPP` bằng Android Studio.
