#!/bin/bash
cd "$(dirname "$0")"

echo "Compilando aplicación..."
mvn clean package -q

echo "Copiando a escritorio..."
cp target/wsdl2java-gui.jar ~/Desktop/WSDL2Java.jar

echo "✅ App actualizada en ~/Desktop/WSDL2Java.jar"