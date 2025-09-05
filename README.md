# WSDL to Java Generator

Generador de clases Java desde archivos WSDL usando Apache CXF.

## 🚀 Uso

### Aplicación CLI
```bash
./wsdl-to-java.sh
```

### Maven directo
```bash
mvn clean generate-sources
```

## 📁 Estructura

```
src/
├── main/
│   ├── java/com/example/wsdlgenerator/cli/
│   │   └── WsdlCliApp.java
│   └── resources/wsdl/
│       └── *.wsdl
└── target/generated-sources/cxf/
```