@echo off
echo ===================================================
echo Compilando PadelAnalytics Java Prototype (TP3)...
echo ===================================================
if not exist bin mkdir bin
javac -encoding UTF-8 -d bin src/Main.java src/db/*.java src/model/*.java src/exception/*.java src/ui/*.java

if %errorlevel% neq 0 (
    echo.
    echo [ERROR] Hubo un error al compilar el proyecto. Verifique la instalacion de su JDK.
    pause
    exit /b %errorlevel%
)

echo.
echo ===================================================
echo Ejecutando PadelAnalytics Java Prototype...
echo ===================================================
java -Dfile.encoding=UTF-8 -cp bin Main
pause
