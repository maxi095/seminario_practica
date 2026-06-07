#!/bin/bash

echo "==================================================="
echo "Compilando PadelAnalytics Java Prototype (TP3)..."
echo "==================================================="
mkdir -p bin
javac -encoding UTF-8 -d bin src/Main.java src/db/*.java src/model/*.java src/exception/*.java src/ui/*.java

if [ $? -ne 0 ]; then
    echo ""
    echo "[ERROR] Hubo un error al compilar el proyecto."
    exit 1
fi

echo ""
echo "==================================================="
echo "Ejecutando PadelAnalytics Java Prototype..."
echo "==================================================="
java -Dfile.encoding=UTF-8 -cp bin Main
