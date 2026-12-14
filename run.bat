@echo off
chcp 65001 >nul
setlocal
if not exist build mkdir build
set "JAVA_LIST=build\java_files.txt"
if exist "%JAVA_LIST%" del "%JAVA_LIST%"
for /r "src\main\java" %%f in (*.java) do echo "%%f">>"%JAVA_LIST%"
javac -encoding UTF-8 -d build @"%JAVA_LIST%"
if errorlevel 1 exit /b 1
del "%JAVA_LIST%"
java -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -Dfile.encoding=UTF-8 -cp build ru.vsu.university.Main %*
