import sounddevice as sd
import numpy as np
import time

DEVICE_IN   = 1
SAMPLE_RATE = 44100

print("Đo tiếng ồn nền trong 5 giây, giữ im lặng...")

volumes = []

def callback(indata, frames, time_info, status):
    volume = np.linalg.norm(indata) / len(indata)
    volumes.append(volume)
    print(f"  Volume: {volume:.5f}")

with sd.InputStream(device=DEVICE_IN, samplerate=SAMPLE_RATE, channels=1, callback=callback):
    time.sleep(5)

print(f"\nTrung bình : {np.mean(volumes):.5f}")
print(f"Cao nhất   : {np.max(volumes):.5f}")
print(f"\n=> Đặt THRESHOLD = {np.max(volumes) * 1.5:.5f}")
