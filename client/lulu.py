import threading
import sounddevice as sd
import soundfile as sf
import numpy as np
import requests
import base64
import queue
import wave
import io
import time
import json
import os
import math
import random
import board
import busio
import digitalio
from PIL import Image, ImageDraw, ImageFont
from adafruit_rgb_display import st7735
import RPi.GPIO as GPIO

SERVER_URL      = "https://khim298-sever-lulu.hf.space/process-audio"
SERVER_TTS_URL  = "https://khim298-sever-lulu.hf.space/tts"

#SERVER_URL      = "https://frowsy-royce-mopishly.ngrok-free.dev/process-audio"
#SERVER_TTS_URL  = "https://frowsy-royce-mopishly.ngrok-free.dev/tts"


SAMPLE_RATE  = 44100
DEVICE_IN    = "hw:2,0"
DEVICE_OUT   = None
THRESHOLD    = 0.17892
SILENCE_TIME = 1.5
MAX_RECORD   = 10
FILE_PATH    = os.path.expanduser("~/Documents/devices.json")

WAKE_WORDS = [
    "lulu ơi",
    "lulu ui",
    "lu lu ơi",
    "lulu",
    "lu lu",
    "LÙ ƠI",
    "lù ơi",
    "luôn ơi",
    "lu ơi",
    "lũ ơi",
    "alo ơi",
    "luu ơi",
    "lu lo ơi",
]

IDLE_TIMEOUT = 30.0

GPIO.setmode(GPIO.BCM)
GPIO.setup(18, GPIO.OUT)
GPIO.output(18, GPIO.HIGH)

spi   = busio.SPI(clock=board.SCK, MOSI=board.MOSI)
cs    = digitalio.DigitalInOut(board.CE0)
dc    = digitalio.DigitalInOut(board.D23)
reset = digitalio.DigitalInOut(board.D24)
reset.direction = digitalio.Direction.OUTPUT
reset.value = False; time.sleep(0.5)
reset.value = True;  time.sleep(0.5)

disp = st7735.ST7735R(
    spi, cs=cs, dc=dc, rst=reset,
    width=128, height=160, rotation=270,
    x_offset=0, y_offset=0, bgr=True,
    baudrate=4000000
)
WIDTH, HEIGHT = 160, 128

SEA_BLUE   = (0, 191, 255)
YELLOW     = (255, 220, 50)
WHITE      = (255, 255, 255)
BG_COLOR   = (5, 5, 20)
WAVE_COLOR = (0, 255, 200)
BLACK      = (0, 0, 0)

image = Image.new("RGB", (WIDTH, HEIGHT), BG_COLOR)
draw  = ImageDraw.Draw(image)

try:
    font       = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", 20)
    font_label = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", 15)
    font_text  = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf", 13)
except IOError:
    font = font_label = font_text = ImageFont.load_default()

lcd_state     = "off"
response_text = ""
state_lock    = threading.Lock()

def set_lcd(state, text=None):
    global lcd_state, response_text
    with state_lock:
        lcd_state = state
        if text is not None:
            response_text = text

def draw_off():
    draw.rectangle((0, 0, WIDTH, HEIGHT), fill=BLACK)

blink_until = 0
next_blink  = time.time() + 2
x_text      = WIDTH
text_scroll = "Tôi tên là Lulu"
def draw_yen():
    global blink_until, next_blink, x_text
    current_time = time.time()

    if current_time > next_blink:
        blink_until = current_time + 0.12
        next_blink  = current_time + random.uniform(1.5, 4)
    is_blinking = current_time < blink_until

    draw.rectangle((0, 0, WIDTH, HEIGHT), fill="black")
    draw.line((65, 85, 95, 85), fill=SEA_BLUE, width=5)

    if is_blinking:
        draw.line((25, 40, 65, 40), fill=SEA_BLUE, width=5)
        draw.line((95, 40, 135, 40), fill=SEA_BLUE, width=5)
    else:
        draw.ellipse((25, 20, 65, 60), outline=SEA_BLUE, width=5)
        draw.ellipse((95, 20, 135, 60), outline=SEA_BLUE, width=5)

    draw.text((x_text, 100), text_scroll, font=font, fill=SEA_BLUE)
    x_text -= 4
    tw = draw.textlength(text_scroll, font=font)
    if x_text < -tw:
        x_text = WIDTH

def draw_nghe(t):
    draw.rectangle((0, 0, WIDTH, HEIGHT), fill="black")
    cx, cy = 80, 52

    draw.rectangle((cx-38, cy-16, cx-18, cy+16), fill=SEA_BLUE)
    draw.polygon([(cx-18,cy-16),(cx+10,cy-30),(cx+10,cy+30),(cx-18,cy+16)], fill=SEA_BLUE)

    for dist, a_min, a_max, phase in [(22,0.4,1.0,0.0),(36,0.2,0.8,0.5),(50,0.1,0.6,1.0)]:
        alpha = a_min + (a_max - a_min) * ((math.sin(t * 6 + phase) + 1) / 2)
        color = (int(WAVE_COLOR[0]*alpha), int(WAVE_COLOR[1]*alpha), int(WAVE_COLOR[2]*alpha))
        draw.arc((cx+10+dist-30, cy-dist, cx+10+dist+10, cy+dist),
                 start=-70, end=70, fill=color, width=3)

    pulse = (math.sin(t * 6) + 1) / 2
    label = "Đang nghe..."
    bbox  = draw.textbbox((0,0), label, font=font_label)
    tx    = (WIDTH - (bbox[2]-bbox[0])) // 2
    a     = int(180 + 75 * pulse)
    draw.text((tx, HEIGHT-28), label, font=font_label, fill=(0, a, min(255, a+55)))

def wrap_text(text, fnt, max_width):
    words = text.split()
    lines, line = [], ""
    for word in words:
        test = (line + " " + word).strip()
        if draw.textlength(test, font=fnt) <= max_width:
            line = test
        else:
            if line:
                lines.append(line)
            line = word
    if line:
        lines.append(line)
    return lines

def draw_noi(t, resp):
    draw.rectangle((0, 0, WIDTH, HEIGHT), fill=BG_COLOR)

    BX1, BY1, BX2, BY2 = 4, 4, WIDTH-4, HEIGHT-36
    draw.rounded_rectangle((BX1,BY1,BX2,BY2), radius=8,
                            fill=(10,25,60), outline=SEA_BLUE, width=2)
    draw.text((BX1+8, BY1+6), "Lu lu:", font=font_label, fill=YELLOW)
    draw.line((BX1+4, BY1+26, BX2-4, BY1+26), fill=SEA_BLUE, width=1)

    for i, line in enumerate(wrap_text(resp, font_text, (BX2-BX1)-16)):
        y = BY1 + 32 + i * 17
        if y + 17 > BY2 - 4:
            break
        draw.text((BX1+8, y), line, font=font_text, fill=WHITE)

    start_x = (WIDTH - (10*10 + 9*5)) // 2
    for i in range(10):
        phase = i * 0.6
        h     = int(8 + 18 * ((math.sin(t*8+phase)+1)/2))
        a     = 0.5 + 0.5 * ((math.sin(t*8+phase)+1)/2)
        color = (int(SEA_BLUE[0]*a), int(SEA_BLUE[1]*a), int(SEA_BLUE[2]*a))
        x     = start_x + i * 15
        draw.rectangle((x, HEIGHT-8-h, x+9, HEIGHT-8), fill=color)
def lcd_thread():
    t = 0.0
    while True:
        with state_lock:
            state = lcd_state
            resp  = response_text

        if state == "off":
            draw_off()
        elif state == "yen":
            draw_yen()
        elif state == "nghe":
            draw_nghe(t)
        elif state == "noi":
            draw_noi(t, resp)

        disp.image(image)
        t += 0.04
        time.sleep(0.03)

q_audio = queue.Queue()

def callback(indata, frames, time_info, status):
    q_audio.put(indata.copy())

def load_devices():
    with open(FILE_PATH, "r") as f:
        return json.load(f)

def save_devices(data):
    with open(FILE_PATH, "w") as f:
        json.dump(data, f, indent=4)

def control_device(dev_ids, state: bool):
    if not os.path.exists(FILE_PATH):
        print(f"  [WARN] Không tìm thấy {FILE_PATH}")
        return
    devices = load_devices()
    for dev_id in dev_ids:
        if dev_id in devices:
            devices[dev_id]["state"] = state
            print(f"  {dev_id} ({devices[dev_id]['name']}): {'ON' if state else 'OFF'}")
    save_devices(devices)

DEVICES = {
    "đèn": {
        "phòng khách": "DL003",
        "phòng ngủ": "DL004"
    },
    "quạt": {
        "phòng khách": "DF001"
    }
}

LOCATION_SYNONYMS = {
    "phòng khách": ["phòng khách",
    "phòng khác", "phòng kháck", "phong khach", "phong khách",
    "phong khác", "phòng kach", "phòng khac",
    "A","1", "trước nhà", "ngoài phòng"],

    "phòng ngủ": ["phòng ngủ",
    "phòng ngu", "phòng ngú", "phòng ngụ", "phong ngu", "phong ngủ",
    "B","2", "sau nhà", "trong phòng"]
}

ACTION_SYNONYMS = {
    True:  ["bật", "mở", "bat", "mo"],
    False: ["tắt", "đóng", "tat", "dong"]
}
def get_intent(cmd):
    for state, keywords in ACTION_SYNONYMS.items():
        if any(k in cmd for k in keywords):
            return state
    return None

def find_device(cmd):
    # Kiểm tra có loại thiết bị nào trong lệnh không
    matched_type = None
    for device_type in DEVICES:
        if device_type in cmd:
            matched_type = device_type
            break

    # Không tìm thấy bất kỳ thiết bị nào trong hệ thống
    if matched_type is None:
        return None, None, None  # None đặc biệt = thiết bị không tồn tại

    locations = DEVICES[matched_type]

    # Bật/tắt tất cả thiết bị cùng loại
    if any(k in cmd for k in ["tất cả", "hết", "all", "toàn bộ"]):
        return matched_type, None, list(locations.values())

    # Tìm vị trí cụ thể
    words = cmd.split()
    for location, device_id in locations.items():
        for keyword in LOCATION_SYNONYMS.get(location, []):
            if len(keyword) <= 2:
                # Keyword ngắn (A, B, 1, 2): kiểm tra từng từ để tránh khớp nhầm
                if keyword in words:
                    return matched_type, location, [device_id]
            else:
                # Keyword dài (phòng khách, trong phòng...): kiểm tra substring
                if keyword in cmd:
                    return matched_type, location, [device_id]

    # Chỉ nói tên thiết bị, không kèm vị trí → bật/tắt tất cả
    return matched_type, None, list(locations.values())

def parse_command(command: str):
    cmd = command.lower()

    intent = get_intent(cmd)
    device_type, location, device_ids = find_device(cmd)

    if intent is None:
        print(f"  Không hiểu hành động: {command}")
        return "Bạn muốn bật hay tắt?"

    if device_ids is None:
        print(f"  Thiết bị không có trong hệ thống: {command}")
        return "Thiết bị này không có trong hệ thống"

    if not device_ids:
        print(f"  Không tìm thấy thiết bị: {command}")
        return "Không tìm thấy thiết bị"

    control_device(device_ids, intent)

    action = "bật" if intent else "tắt"

    if location:
        return f"Đã {action} {device_type} {location}"
    else:
        return f"Đã {action} tất cả {device_type}"

def is_wake_word(text: str) -> bool:
    text_lower = text.lower().strip()
    return any(w in text_lower for w in WAKE_WORDS)

def call_tts_direct(text: str):
    try:
        r = requests.post(
            SERVER_TTS_URL,
            json={"text": text},
            timeout=15
        )
        r.raise_for_status()
        return r.json().get("audio")
    except Exception as e:
        print(f"  [TTS] Lỗi gọi server TTS: {e}")
        return None

def record_vad():
    print("Đang chờ âm thanh...")
    recording    = False
    audio        = []
    silence_start = None
    record_start  = None

    with sd.InputStream(device=DEVICE_IN, samplerate=SAMPLE_RATE,
                        channels=1, callback=callback):
        while True:
            data   = q_audio.get()
            volume = np.linalg.norm(data) / len(data)

            if volume > THRESHOLD:
                if not recording:
                    print("Bắt đầu ghi...")
                    set_lcd("nghe")
                    recording    = True
                    record_start = time.time()
                silence_start = None
                audio.append(data)

            elif recording:
                audio.append(data)
                if silence_start is None:
                    silence_start = time.time()
                if time.time() - silence_start > SILENCE_TIME:
                    print("Im lặng → dừng ghi"); break
                if time.time() - record_start > MAX_RECORD:
                    print("Quá thời gian → dừng ghi"); break
    print("Gửi lên server...")
    audio = np.concatenate(audio)
    buf   = io.BytesIO()
    with wave.open(buf, 'wb') as wf:
        wf.setnchannels(1)
        wf.setsampwidth(2)
        wf.setframerate(SAMPLE_RATE)
        wf.writeframes((audio * 32767).astype(np.int16).tobytes())
    return buf.getvalue()

def send(audio_bytes):
    r = requests.post(
        SERVER_URL,
        files={"file": ("audio.wav", audio_bytes, "audio/wav")},
        timeout=30
    )
    r.raise_for_status()
    return r.json()
def play_and_wait(audio_b64):
    try:
        data, sr = sf.read(io.BytesIO(base64.b64decode(audio_b64)), dtype='float32')
        print("Phát phản hồi...")
        sd.play(data, sr, device=DEVICE_OUT)
        sd.wait()
    except Exception as e:
        print("Lỗi phát audio:", e)
def handle(res):
    print("\n" + "-"*40)
    t    = res.get("type")
    resp = ""

    if t == "control":
        print("[ĐIỀU KHIỂN]")
        resp = parse_command(res.get("command", ""))
    elif t == "search":
        print("[TÌM KIẾM]")
        print("Hỏi     :", res.get("query"))
        resp = res.get("answer", "")
        print("Trả lời :", resp)
    elif t == "error":
        resp = res.get("text", "Có lỗi xảy ra")
    else:
        resp = res.get("text", "")
    print("-"*40)
    set_lcd("noi", text=resp)
    if res.get("audio"):
        play_and_wait(res["audio"])
    time.sleep(5.0)

if __name__ == "__main__":
    t = threading.Thread(target=lcd_thread, daemon=True)
    t.start()
    active          = False
    last_active_time = 0.0
    print("=" * 40)
    print("Hệ thống Lulu khởi động.")
    print("Đang chờ wake word: 'lulu ơi'...")
    print("=" * 40)

    try:
        while True:

            if active and IDLE_TIMEOUT > 0:
                if time.time() - last_active_time > IDLE_TIMEOUT:
                    print(f"\n[TIMEOUT] {IDLE_TIMEOUT}s không có lệnh → về idle")
                    active = False
                    set_lcd("off")

            if not active:
                set_lcd("off")

            audio_bytes = record_vad()

            try:
                res = send(audio_bytes)

                stt_text = (
                    res.get("original") or
                    res.get("query")    or
                    ""
                ).strip()
                print(f"[STT] '{stt_text}'")

                if not active:
                    if is_wake_word(stt_text):
                        print(f"[WAKE] Wake word phát hiện: '{stt_text}'")
                        active           = True
                        last_active_time = time.time()

                        set_lcd("yen")

                        audio_b64 = call_tts_direct(
                            "Xin chào, tôi tên là Lulu, tôi có thể giúp gì cho bạn?"
                        )
                        if audio_b64:
                            set_lcd("noi", text="Xin chào! Tôi có thể giúp gì?")
                            play_and_wait(audio_b64)

                        set_lcd("yen")
                        print("[ACTIVE] Sẵn sàng nhận lệnh...")
                    else:
                        print(f"[IDLE] Bỏ qua: '{stt_text}'")
                        set_lcd("off")

                else:
                    last_active_time = time.time()
                    handle(res)
                    set_lcd("yen")

            except Exception as e:
                print(f"Lỗi kết nối/xử lý: {e}")
                if active:
                    set_lcd("yen")
                else:
                    set_lcd("off")

            print("\nSẵn sàng nghe tiếp...\n")

    except KeyboardInterrupt:
        print("\nThoát chương trình.")
    finally:
        GPIO.cleanup()
