import cv2
from ultralytics import YOLO
import mysql.connector
import os
import time

start_file = "D:\\JavaProject\\start_proctor.txt"
stop_file = "D:\\JavaProject\\stop_proctor.txt"

try:
    conn = mysql.connector.connect(
        host="localhost",
        user="root",
        password="admin",
        database="online_exam_db"
    )
    cursor = conn.cursor()
    print("Connected to MySQL")
except Exception as e:
    print("DB Error:", e)
    exit()

model = YOLO("D:\\JavaProject\\yolov8s.pt")
print("Model Loaded")

print("Waiting for exam start...")

last_logged_time = 0
cooldown = 5
current_reg_no = "unknown"

while True:

    if not os.path.exists(start_file):
        time.sleep(1)
        continue

    print("Exam Started")

    if os.path.exists(stop_file):
        os.remove(stop_file)

    try:
        with open(start_file, "r") as f:
            current_reg_no = f.read().strip()
            if current_reg_no == "":
                current_reg_no = "unknown"
    except Exception:
        current_reg_no = "unknown"

    try:
        os.remove(start_file)
    except Exception:
        pass

    cap = cv2.VideoCapture(0)
    if not cap.isOpened():
        print("Camera not detected!")
        time.sleep(1)
        continue

    print("Camera Started")
    start_time = time.time()

    while True:

        if os.path.exists(stop_file):
            if time.time() - start_time >= 1:
                print("Exam Stopped")
                try:
                    os.remove(stop_file)
                except Exception:
                    pass
                break

        ret, frame = cap.read()
        if not ret:
            continue

        frame = cv2.resize(frame, (640, 480))
        results = model(frame, verbose=False)

        phone_detected = False
        phone_conf = 0

        for r in results:
            for box in r.boxes:
                cls = int(box.cls[0])
                conf = float(box.conf[0])
                label = model.names[cls]

                if "phone" in label.lower() and conf > 0.4:
                    phone_detected = True
                    phone_conf = conf

        current_time = time.time()

        if phone_detected and (current_time - last_logged_time > cooldown):
            print(f"CHEATING: Mobile ({phone_conf:.2f})")
            try:
                cursor.execute(
                    "INSERT INTO cheating_log (reg_no, event_type) VALUES (%s, %s)",
                    (current_reg_no, "Mobile Usage")
                )
                conn.commit()
                last_logged_time = current_time
            except Exception as e:
                print("DB Error:", e)

    cap.release()
    cv2.destroyAllWindows()
    print("Camera Closed")
