import threading
import serial
import json
import os
import asyncio
from bleak import BleakClient
import bluetooth
import traceback
import subprocess
import os
import time
# =============================
# DEVICE STORAGE
# =============================

class DeviceStorage:
    def __init__(self, file_path):
        self.file_path = file_path
        self._ensure_file()

    def _ensure_file(self):
        if not os.path.exists(self.file_path):
            with open(self.file_path, "w") as f:
                json.dump({}, f)

    def _read(self):
        if not os.path.exists(self.file_path):
            return {}
        try:
            with open(self.file_path, "r") as f:
                content = f.read().strip()
                if not content:   # file rỗng
                    return {}
                return json.loads(content)
        except json.JSONDecodeError:
            # File chưa hợp lệ (đang ghi dở, dữ liệu lỗi)
            print("File JSON chưa hợp lệ, trả về rỗng")
            return {}


    def _write(self, data):
        with open(self.file_path, "w") as f:
            json.dump(data, f, indent=4)

    def add_device(self, device):
        data = self._read()
        device_id = device["deviceId"]

        if device_id in data:
            return False

        data[device_id] = device
        self._write(data)
        return True

    def update_state(self, device_id, new_state):
        data = self._read()

        if device_id not in data:
            return False

        data[device_id]["state"] = new_state
        self._write(data)
        return True

    def remove_device(self, device_id):
        data = self._read()

        if device_id not in data:
            return False

        # Xoá thiết bị khỏi dict
        del data[device_id]

        # Ghi lại file JSON
        self._write(data)
        return True

    def update_name(self, device_id, new_name):
        data = self._read()

        if device_id not in data:
            return False

        data[device_id]["name"] = new_name
        self._write(data)
        return True
    def get_all_devices(self):
        return self._read()

# =============================
# BLE CONTROL
# =============================

  

# =============================
# MAIN
# =============================

class BluetoothServer:

    UUID = "00001101-0000-1000-8000-00805F9B34FB"

    def __init__(self):
        self.server = None
        self.client = None

    def create_socket(self):

        self.server = bluetooth.BluetoothSocket(bluetooth.RFCOMM)
        self.server.bind(("", bluetooth.PORT_ANY))
        self.server.listen(1)

        bluetooth.advertise_service(
            self.server,
            "VoiceAssist",
            service_id=self.UUID,
            service_classes=[self.UUID, bluetooth.SERIAL_PORT_CLASS],
            profiles=[bluetooth.SERIAL_PORT_PROFILE]
        )

        print("Bluetooth server started")

    def accept_client(self):

        self.client, addr = self.server.accept()
        print("Connected:", addr)

    def handle_client(self):

        data = self.client.recv(1024)
        print(data)

        if not data:
            print("Android disconnected")
            return

        line = data.decode().strip()

        print("Receive:", line)

        request = json.loads(line)
        return request
    
    def response(self, res):
        self.client.send((json.dumps(res)+"\n").encode())
    

    
    def close_client(self):

        if self.client:
            try:
                self.client.close()
            except:
                pass

            self.client = None


ble_devices = {}

storage = DeviceStorage("devices.json")

devices = storage.get_all_devices()


print("Danh sách device:")
for d in devices.values():
    print(d["name"], d["state"])

def main():

    server = BluetoothServer()

    server.create_socket()
    try:
        while True:
            try:

                print("Waiting connection...")

                server.accept_client()

                request = server.handle_client()
                

                if request.get("cmd") == "checkState":
                    print("Đã nhận lệnh checkState")
                    try:
                        devices = storage.get_all_devices()
                        print(devices)
                        res = {
                            "state": True,
                            "devices": devices
                        }
                    except Exception as e:
                        print(e)
                        res = {
                            "state": False,
                            "message": "Lỗi đọc dữ liệu"
                        }

                    print("Đã gửi phản hồi")
                    server.response(res)

                elif request.get("cmd") == "sendWifi":
                    ssid = request.get('ssid')
                    password = request.get('password')
                    
                    print(f"id {ssid} pass {password}")

                    try:
                        # Trả response TRƯỚC
                        res = {"status": "ok", "message": f"Đang đổi WiFi: {ssid}"}
                        server.response(res)
                        print("Đã gửi phản hồi")
                        time.sleep(1)

                        # Bước 1: Scan WiFi trước
                        print("Đang scan WiFi...")
                        subprocess.run(
                            ['sudo', 'nmcli', 'device', 'wifi', 'rescan'],
                            capture_output=True
                        )
                        time.sleep(3)  # Chờ scan xong

                        # Bước 2: Kiểm tra có thấy ssid không
                        scan = subprocess.run(
                            ['sudo', 'nmcli', 'device', 'wifi', 'list'],
                            capture_output=True, text=True
                        )
                        print(f"WiFi xung quanh:\n{scan.stdout}")

                        if ssid not in scan.stdout:
                            print(f"❌ Không tìm thấy WiFi: {ssid}")
                        else:
                            # Bước 3: Xóa profile cũ nếu có
                            subprocess.run(
                                ['sudo', 'nmcli', 'connection', 'delete', ssid],
                                capture_output=True
                            )

                            # Bước 4: Kết nối
                            result = subprocess.run([
                                'sudo', 'nmcli', 'device', 'wifi', 'connect', ssid,
                                'password', password
                            ], capture_output=True, text=True, timeout=30)

                            if result.returncode == 0:
                                print(f"✅ Đã kết nối WiFi: {ssid}")
                            else:
                                print(f"❌ Lỗi kết nối: {result.stderr}")

                    except Exception as e:
                        print(f"Lỗi: {e}")

                elif request.get("cmd") == "control":
                    print("Đã nhận lệnh control")

                    device_id = request.get("deviceId")
                    new_state = request.get("state")

                    if device_id is None or new_state is None:
                        res = {"status": "error", "message": "Thiếu deviceId hoặc state"}
                        server.response(res)
                        continue

                    success = storage.update_state(device_id, new_state)

                    if success:
                        res = {
                            "status": "ok",
                            "deviceId": device_id,
                            "newState": new_state
                        }
                        print(f"Đã cập nhật device {device_id} = {new_state}")
                    else:
                        res = {
                            "status": "error",
                            "message": "Không tìm thấy device"
                        }

                    try:
                        server.response(res)
                    except Exception as e:
                        print("Client disconnected:", e)
                elif request.get("cmd") == "addDevice":

                    device_info = request.get("device")

                    if not device_info:
                        res = {"status": "error", "message": "Thiếu thông tin device"}
                        server.response(res)
                        continue

                    success = storage.add_device(device_info)

                    if success:
                        res = {"status": "ok", "deviceId": device_info["deviceId"]}
                        print(f"Đã thêm device: {device_info['name']} (ID: {device_info['deviceId']})")
                    else:
                        res = {"status": "error", "message": "Device đã tồn tại"}
                    server.response(res)
                elif(request.get("cmd") == "removeDevice"):

                    device_id = request.get("deviceId")

                    if not device_id:
                        res = {"status": "error", "message": "Thiếu deviceId"}
                        server.response(res)
                        continue

                    success = storage.remove_device(device_id)

                    if success:
                        res = {"status": "ok", "deviceId": device_id}
                        print(f"Đã xoá device ID: {device_id}")
                    else:
                        res = {"status": "error", "message": "Không tìm thấy device"}
                    server.response(res)
                elif request.get("cmd") == "updateName":

                    device_id = request.get("id")
                    new_name = request.get("newName")

                    if not device_id or not new_name:
                        res = {"status": "error", "message": "Thiếu deviceId hoặc newName"}
                        server.response(res)
                        continue

                    success = storage.update_name(device_id, new_name)

                    if success:
                        res = {
                            "status": "ok",
                            "deviceId": device_id,
                            "newName": new_name
                        }
                        print(f"Đã cập nhật tên device {device_id} = {new_name}")
                    else:
                        res = {
                            "status": "error",
                            "message": "Không tìm thấy device"
                        }
                    server.response(res)
            except Exception as e:
                print("Connection error:", e)
            finally:
                server.close_client()
           
                
    except KeyboardInterrupt:  
        server.close_client()
        print("dong ketnoi")
     

if __name__ == "__main__":
    main()


   