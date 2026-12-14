# Как загрузить на GitHub (sellanty)

В Moodle преподаватель ждёт **только ссылку на репозиторий**. В GitHub нужно загружать **содержимое ZIP**, а не сам архив.

## Способ 1: через сайт, без дополнительного ПО

1. Откройте https://github.com/new и войдите в аккаунт `sellanty`.
2. Создайте новый репозиторий, например `university-information-system-lab10`. Лучше публичный, если преподаватель должен открыть его без авторизации.
3. Нажмите **uploading an existing file** / **Add file → Upload files** и перенесите содержимое распакованного архива (всю структуру каталогов).
4. Нажмите **Commit changes**. Убедитесь, что на GitHub отображаются папки `src`, `models`, `screenshots` и файл `README.md`.
5. Проверьте раздел Actions: при публичном репозитории запустится `Validate Java & UML`, который компилирует код и проверяет согласованность UML.
6. В Moodle отправьте **только** ссылку `https://github.com/sellanty/university-information-system-lab10` (если используете именно это имя).

## Способ 2: git из терминала

```bash
git init
git branch -M main
git add .
git commit -m "ЛР10: университетская ИС, UML и реинжиниринг"
git remote add origin https://github.com/sellanty/university-information-system-lab10.git
git push -u origin main
```

Нужен заранее созданный пустой репозиторий на сайте GitHub. Не добавляйте `target/`, `.idea/` и `build/` — они исключены через `.gitignore`.
