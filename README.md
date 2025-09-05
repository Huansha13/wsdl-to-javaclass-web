# WSDL to Java Generator

Aplicación de escritorio para generar clases Java desde archivos WSDL usando Apache CXF.

## 🚀 Uso

### Aplicación de Escritorio
```bash
java -jar ~/Desktop/WSDL2Java.jar
```

O doble clic en `WSDL2Java.jar` en tu escritorio.

## 📱 Características

- ✅ **Interfaz gráfica** con tabla de archivos
- ✅ **Multi-selección** de archivos WSDL
- ✅ **Progreso en tiempo real**
- ✅ **Guarda automáticamente** en Descargas
- ✅ **ZIP con nombre del archivo** (ej: `servicio1-classes.zip`)

## 🔧 Desarrollo

### Compilar la aplicación
```bash
mvn clean package
cp target/wsdl2java-gui.jar ~/Desktop/WSDL2Java.jar
```

### Modificar y recompilar
1. **Edita** `src/main/java/com/example/wsdlgenerator/swing/WsdlSwingApp.java`
2. **Compila**:
   ```bash
   bash build.sh
   ```
3. **Ejecuta** la nueva versión:
   ```bash
   java -jar ~/Desktop/WSDL2Java.jar
   ```

## 📁 Estructura

```
src/
└── main/
    ├── java/com/example/wsdlgenerator/swing/
    │   └── WsdlSwingApp.java
    └── resources/wsdl/
        └── *.wsdl
```