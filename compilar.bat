@echo off
rem Compila el proyecto (y las pruebas) en la carpeta out
if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java pruebas\*.java > fuentes.txt
javac -encoding UTF-8 -d out @fuentes.txt
del fuentes.txt
if errorlevel 1 (echo ERROR de compilacion) else (echo Compilado correctamente en out\)
