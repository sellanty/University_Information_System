# Университетская информационная система — ЛР №10

**Предмет:** Проектирование информационных систем / UML-моделирование и реинжиниринг.  
**Студент:** Иванов Александр Сергеевич, группа 9.  
**Предметная область:** работа **научно-педагогического состава** университета: учебная нагрузка и научные проекты.

## Что реализовано

Java-приложение с консольным интерфейсом и хранением данных в памяти. Методист управляет преподавателями, дисциплинами и учебной нагрузкой; заведующий кафедрой согласует назначения, регистрирует научные проекты и добавляет участников; преподаватель просматривает свою нагрузку и научную деятельность. Доступны два отчёта: учебная нагрузка и научные проекты кафедры. **16 из 16 заявленных Use Cases реализованы** на уровне Java-сервисов и меню.

## Подтверждение выполнения

| Работа программы | Самопроверка | Научные проекты |
|---|---|---|
| ![Демонстрационный запуск](screenshots/application-demo-v2.png) | ![34 проверки](screenshots/test-run-terminal.png) | ![Меню с научными проектами](screenshots/science-menu-terminal.png) |

**Компиляция JDK 21 и запуск готового JAR:** ![Компиляция Java](screenshots/compilation-terminal.png)

Изображения — **снимки реального консольного запуска под Linux/X11** (в демонстрационной среде). Для перепроверки сохранены исходные лог-файлы в `screenshots/logs/` и скрипты запуска. Научные проекты, отчёты и операции действительно работают: см. код и тесты.

## Быстрый запуск

Нужна только **Java 21+**. Для просмотра UML специальных программ не требуется: откройте [галерею диаграмм](docs/index.html) в браузере.

**Windows:**

```bat
run.bat --demo
```

**Linux / macOS:**

```bash
./run.sh --demo
```

**Готовый Java-архив:**

```bash
java -Dstdout.encoding=UTF-8 -Dfile.encoding=UTF-8 -jar dist/university-system.jar --demo
```

Уберите `--demo`, чтобы открыть интерактивное меню. При открытии в IntelliJ IDEA рекомендуется выбрать **File → Open → pom.xml**, затем нажать **Load Maven Project** и выбрать JDK 21, чтобы импорты не подсвечивались красным.

## UML-диаграммы

| UML-диаграмма | Реализованный сценарий | Ссылка |
|---|---|---|
| Use Case | UC01–UC16, три актора, **одна** граница системы | [PNG](models/rendered/01-use-case.png) |
| Class | классы учёта нагрузки и научных проектов | [PNG](models/rendered/02-class.png) |
| Sequence | UC06 — назначить учебную нагрузку | [PNG](models/rendered/03-sequence-assign.png) |
| Sequence | UC08 — согласовать назначение | [PNG](models/rendered/04-sequence-approve.png) |
| Activity | UC06 — назначить нагрузку | [PNG](models/rendered/05-activity-assign.png) |
| State | UC06/08/09/10 — состояния учебного назначения | [PNG](models/rendered/06-state-assignment.png) |
| Reverse engineering | Java → UML: восстановленные типы | [PNG](models/rendered/07-reverse-java.png) |
| Sequence | UC12 — создать научный проект | [PNG](models/rendered/08-sequence-research-create.png) |
| Sequence | UC13 — добавить участника проекта | [PNG](models/rendered/09-sequence-research-member.png) |
| Activity | UC13 — проверки назначения в проект | [PNG](models/rendered/10-activity-research-member.png) |

**Исходные UML-модели** в `models/source/*.puml` можно редактировать. [Функциональные требования](docs/use-cases.md), [текстовый анализ](docs/text-analysis.md), [схема трассировки 16 UC](docs/traceability.csv) и [реинжиниринг](docs/reengineering.md) прилагаются.

## Реинжиниринг до/после

Моделирование выполнено альтернативным инструментом **PlantUML**, а не Visual Paradigm: разрешено текстом лабораторной. Формат `.vpp` не создавался и не имитируется. Скрипт `tools/reverse_engineer.py` анализирует **настоящие исходники Java**, извлекает классы, поля и публичные методы и создаёт `models/reverse-engineered/reverse-from-java.puml`. Сохранена и исходная модель до расширения `before-research.puml`: сравнение показывает семь новых типов. Это **однонаправленный reverse engineering Java → UML**, а не полноценный round-trip. Подробнее — [docs/reengineering.md](docs/reengineering.md).

## Проверки

```bash
./test.sh                         # Java, 34 автономных проверки
python tools/check_consistency.py # 16 Use Cases, методы и UML-переходы
python tools/reverse_engineer.py  # Java → PlantUML
```

Папка `.github/workflows/` содержит автоматический запуск проверок после публикации. Структура проекта:

```text
src/main/java/ru/vsu/university/   Исходный код Java (domain/repository/service/ui)
src/test/java/                    34 автономные проверки
models/source/                   UML-источники (*.puml)
models/rendered/                 PNG и SVG
models/reverse-engineered/       Java → UML; состояния до/после
docs/                            Сценарии, трассировка, анализ, галерея
screenshots/                     Скриншоты реальных запусков и логи
dist/                            Готовый JAR
pom.xml                          Maven-проект для IntelliJ
run.bat / run.sh / test.sh        Локальный запуск без Visual Paradigm
```

**Ограничения:** данные временные (in-memory); роли выбираются в учебном интерфейсе, без аутентификации. В модели нет студентов, оценок, расписания и авторизации — именно эти функции в Use Case не заявлены.

## Сдача

Опубликовать **все файлы проекта** в репозитории GitHub `sellanty` и отправить в Moodle **только ссылку**. [Инструкция без установки Git](docs/publish-to-github.md).
