@echo off
cd /d "%~dp0"
javac -encoding UTF-8 -d out src\cabinet\*.java src\cabinet\metier\*.java src\cabinet\donnees\*.java src\cabinet\ui\*.java || (pause & exit /b 1)
java -cp out cabinet.Main
