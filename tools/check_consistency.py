#!/usr/bin/env python3
"""Проверяет связь заявленных UML Use Cases, сообщений и методов Java-кода.

Без дополнительных зависимостей: запускать из любой директории.
"""
from pathlib import Path
import csv
import re
import sys

ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / "src/main/java/ru/vsu/university"
MODEL = ROOT / "models/source"
RENDERED = ROOT / "models/rendered"
errors = []


def require(condition, message):
    if not condition:
        errors.append(message)


def java_class(name):
    matches = list(SRC.rglob(name + ".java"))
    require(len(matches) == 1, f"Java: ожидался единственный файл {name}.java, найдено {len(matches)}")
    return matches[0].read_text(encoding="utf-8") if len(matches) == 1 else ""


def method_exists(text, name):
    return re.search(r"\bpublic\s+(?:(?:static|final)\s+)*(?:[\w<>?,.\[\] ]+\s+)?" +
                     re.escape(name) + r"\s*\(", text) is not None


uc_text = (MODEL / "01-use-case.puml").read_text(encoding="utf-8")
found_uc = re.findall(r'\busecase\s+"(UC\d+)\\n[^\"]+"\s+as\s+UC\d+', uc_text)
expected_uc = [f"UC{i:02}" for i in range(1, 17)]
require(sorted(found_uc) == expected_uc, "Use Case: ожидались UC01–UC16 без повторов")
require(uc_text.count('rectangle "Университетская информационная система"') == 1,
        "Use Case: требуется одна граница системы")

ui_text = java_class("ConsoleUI")
service_text = java_class("UniversityService")
class_diagram = (MODEL / "02-class.puml").read_text(encoding="utf-8")

with (ROOT / "docs/traceability.csv").open(encoding="utf-8", newline="") as handle:
    rows = list(csv.DictReader(handle))
require(len(rows) == 16, "Трассировка: требуется ровно 16 записей")
for row in rows:
    uid = row["UC"]
    actor = row["PrimaryActor"]
    ui_method = row["ConsoleUI_method"]
    service_method = row["UniversityService_method"]
    require(uid in found_uc, f"Трассировка: {uid} отсутствует в Use Case")
    require(f"{actor} --> {uid}" in uc_text, f"Use Case: у {uid} отсутствует связь с {actor}")
    require(method_exists(ui_text, ui_method), f"Java: нет ConsoleUI.{ui_method} для {uid}")
    require(method_exists(service_text, service_method), f"Java: нет UniversityService.{service_method} для {uid}")
    require((f"+ {service_method}(") in class_diagram,
            f"Class Diagram: нет UniversityService.{service_method} для {uid}")

# Последовательность сообщений UML: target должен быть участником и иметь соответствующий метод.
checked_calls = 0
for uml in sorted(MODEL.glob("*sequence*.puml")):
    text = uml.read_text(encoding="utf-8")
    aliases = dict(re.findall(r'^participant\s+"[^:\"]+:([^\"]+)"\s+as\s+(\w+)', text, re.M))
    target_to_class = {alias: cls for cls, alias in aliases.items()}
    for from_alias, target, method in re.findall(
            r'^\s*(\w+)\s*->\s*(\w+)\s*:\s*([A-Za-z_]\w*)\s*\(', text, re.M):
        if target not in target_to_class:
            # Цель может быть актором, но у него нет вызовов Java, их не проверяем.
            continue
        actual = target_to_class[target]
        if not method_exists(java_class(actual), method):
            errors.append(f"{uml.name}: не найден метод {actual}.{method}")
        else:
            checked_calls += 1
    expected_behavior = {'03-sequence-assign.puml':'UC06','04-sequence-approve.puml':'UC08',
                         '08-sequence-research-create.puml':'UC12','09-sequence-research-member.puml':'UC13'}
    if uml.name in expected_behavior:
        require(expected_behavior[uml.name] in text,
                f"Sequence: {uml.name} не ссылается на соответствующий UC")

state = (MODEL / "06-state-assignment.puml").read_text(encoding="utf-8")
for operation in ['approve', 'complete', 'cancel']:
    require(f"TeachingAssignment.{operation}()" in state,
            f"State: отсутствует переход TeachingAssignment.{operation}()")

for p in ['01-use-case', '02-class', '03-sequence-assign', '04-sequence-approve',
          '05-activity-assign', '06-state-assignment', '07-reverse-java',
          '08-sequence-research-create', '09-sequence-research-member', '10-activity-research-member']:
    for suffix in ["png", "svg"]:
        require((RENDERED / (p + "." + suffix)).is_file(), f"Нет визуализации: {p}.{suffix}")

# Выполненный реинжиниринг: новые классы появляются только в версии after.
old = (ROOT / "models/reverse-engineered/before-research.puml").read_text(encoding="utf-8")
new = (ROOT / "models/reverse-engineered/reverse-from-java.puml").read_text(encoding="utf-8")
def types(text):
    return set(re.findall(r'^\s*(?:class|enum)\s+(\w+)', text, re.M))
extra = {"ResearchProject", "ProjectParticipation", "ParticipationRole", "ResearchProjectRepository",
         "ParticipationRepository", "ResearchProjectSummary", "ResearchDepartmentReport"}
require(extra == (types(new) - types(old)), "Реинжиниринг: список новых классов не совпадает с исходниками")
require(len(types(new)) == len(list(SRC.rglob("*.java"))), "Реинжиниринг: не все Java-классы извлечены")

if errors:
    for item in errors:
        print("[ERROR] " + item)
    sys.exit(1)
print(f"Проверка UML ↔ Java: OK; {len(found_uc)} Use Cases, {checked_calls} вызовов методов в Sequence, "
      f"{len(types(new))} классов после реинжиниринга (+{len(extra)} новых).")
