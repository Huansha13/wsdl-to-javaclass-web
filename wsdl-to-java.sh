#!/bin/bash
cd "$(dirname "$0")"

echo "Compilando proyecto..."
mvn clean compile -q

echo "Ejecutando aplicación CLI..."
java -cp target/classes:$(mvn dependency:build-classpath -q -Dmdep.outputFile=/dev/stdout) \
     com.example.wsdlgenerator.cli.WsdlCliApp