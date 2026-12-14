# Реинжиниринг: доказательство Java → UML

**Выбранное альтернативное средство:** редактируемые PlantUML-исходники и программа `tools/reverse_engineer.py` для получения модели классов из Java. Пользователь не устанавливает Visual Paradigm; преподаватель разрешает альтернативное UML-средство.

## Что сделано на практике

1. Сохранена исходная реконструкция классов **до** добавления научных проектов: `models/reverse-engineered/before-research.puml`. Это результат генератора на предыдущем состоянии проекта, а не выдуманная вручную диаграмма.
2. Java-модель расширена типами `ResearchProject`, `ProjectParticipation`, `ParticipationRole`, `ResearchProjectRepository`, `ParticipationRepository`, `ResearchProjectSummary`, `ResearchDepartmentReport`.
3. Выполнена команда `python tools/reverse_engineer.py`. Из исходного Java-кода создан новый файл `models/reverse-engineered/reverse-from-java.puml` (20 типов). При каждом запуске обновляется непосредственно по текущим `.java`.
4. Сравнение списков типов в двух моделях вычислено автоматически — см. `models/rendered/07-reverse-java.png` и `screenshots/logs/reverse-engineering.txt`.
5. Проверяется соответствие UML-диаграмм и Java-кода через `python tools/check_consistency.py`; у всех 16 UC существуют соответствующие реальные методы `ConsoleUI` и `UniversityService`, а сообщения Sequence соответствуют методам адресатов.

## Команды воспроизведения

```bash
python tools/reverse_engineer.py
python tools/check_consistency.py
./test.sh
```

Скрипт использует упрощённый синтаксический анализ исходных Java-файлов (регулярные выражения). Это **реальное однонаправленное обратное проектирование Java → PlantUML**, а не полноценное круглое редактирование модели и кода (round-trip). Мы не выдаём `.puml` за собственный формат `.vpp` и не утверждаем, что генерировали код инструментами Visual Paradigm.

В оригинальном требовании лабораторной разрешено другое средство UML-моделирования. Поэтому в репозитории сознательно **нет искусственного `.vpp`**. Полный текст UML доступен в `models/source/`, созданные изображения — в `models/rendered/`.
