import json
import time
import os
from firebase_admin import credentials, initialize_app, db

# 1. Kết nối Firebase
cred = credentials.Certificate("serviceAccountKey.json")  # file key tải từ Firebase Console
initialize_app(cred, {
    "databaseURL": "https://studio-5300533536-76185-default-rtdb.asia-southeast1.firebasedatabase.app/"
})

# 2. Hàm đọc file devices.json
def read_devices():
    if not os.path.exists("devices.json"):
        return None
    with open("devices.json", "r", encoding="utf-8") as f:
        try:
            return json.load(f)
        except json.JSONDecodeError:
            return None

# 3. Chờ cho đến khi có dữ liệu
devices = None
while devices is None or len(devices) == 0:
    devices = read_devices()
    print("Đang chờ dữ liệu trong devices.json...")
    time.sleep(1)

print("Đã có dữ liệu, bắt đầu vòng lặp chính.")

# 4. Vòng lặp chính
last_states = {dev_id: dev["state"] for dev_id, dev in devices.items()}

while True:
    devices = read_devices()
    if devices:
        for dev_id, dev in devices.items():
            current_state = dev["state"]
            if dev_id not in last_states or last_states[dev_id] != current_state:
                print(f"Thiết bị {dev_id} thay đổi state -> {current_state}")
                # Ghi lên Firebase
                db.reference(f"/data/{dev_id}").set(current_state)
                last_states[dev_id] = current_state
    time.sleep(0.5)