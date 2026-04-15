import pandas as pd
import mysql.connector
from sklearn.ensemble import RandomForestClassifier
import sys
import warnings

warnings.filterwarnings("ignore")

import sys
sys.stdout.reconfigure(encoding='utf-8')

if len(sys.argv) < 2:
    print("No reg_no provided")
    exit()

reg = sys.argv[1].strip()
print("ML script running for reg:", reg)

conn = mysql.connector.connect(
    host="localhost",
    user="root",
    password="admin",
    database="online_exam_db"
)

query = """
SELECT reg_no, aptitude_score, technical_score, analytical_skill
FROM exam_results
"""
data = pd.read_sql(query, conn)

print("Total records loaded:", len(data))

data["total"] = (
    data["aptitude_score"] +
    data["technical_score"] +
    data["analytical_skill"]
)

def performance_category(score):
    if score <= 10:
        return 0
    elif score <= 18:
        return 1
    elif score <= 24:
        return 2
    else:
        return 3

data["performance"] = data["total"].apply(performance_category)

X = data[['aptitude_score', 'technical_score', 'analytical_skill']]
y = data['performance']

model = RandomForestClassifier()
model.fit(X, y)

print("DB reg_no values:", data['reg_no'].tolist())
print("Searching for:", reg)

data['reg_no'] = data['reg_no'].astype(str).str.strip()
reg = str(reg).strip()

print("CLEANED DB reg_no:", data['reg_no'].tolist())
print("TYPE:", type(data['reg_no'].iloc[0]))
print("SEARCHING:", reg, type(reg))

student = data[data['reg_no'] == reg]

print("Student found:")
print(student)
if student.empty:
    print("Student not found in DB")
    conn.close()
    exit()

features = student[['aptitude_score', 'technical_score', 'analytical_skill']]
prediction = model.predict(features)

labels = ["Poor", "Average", "Good", "Excellent"]
result = labels[prediction[0]]

proba = model.predict_proba(features)
confidence = round(max(proba[0]) * 100, 2)

scores = {
    "Aptitude": int(student["aptitude_score"].values[0]),
    "Technical": int(student["technical_score"].values[0]),
    "Analytical": int(student["analytical_skill"].values[0])
}

weak_area = min(scores, key=scores.get)
strong_area = max(scores, key=scores.get)

total_score = int(student["total"].values[0])

print("Prediction:", result)
print("Strong Area:", strong_area)
print("Weak Area:", weak_area)
print("Confidence:", confidence)

cursor = conn.cursor()

cursor.execute("""
UPDATE exam_results
SET performance=%s,
    weak_area=%s,
    strong_area=%s,
    total_score=%s,
    confidence=%s
WHERE reg_no=%s
ORDER BY id DESC
LIMIT 1
""", (
    result,
    weak_area,
    strong_area,
    total_score,
    confidence,
    reg
))
conn.commit()

print("Database updated successfully!")

cursor.close()
conn.close()
