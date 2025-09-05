# Generador de Clases Java desde WSDL

Este proyecto usa Apache CXF para generar clases Java automáticamente desde archivos WSDL.

## 🚀 Uso

### Opción 1: Aplicación Web (Recomendado)
1. **Ejecuta la aplicación**:
   ```bash
   mvn spring-boot:run
   ```
2. **Abre tu navegador** en `http://localhost:8080`
3. **Sube tu archivo WSDL** y descarga el ZIP con las clases generadas

### Opción 2: Script Local
1. **Coloca todos tus archivos WSDL** en `src/main/resources/wsdl/`
2. **Ejecuta el script**:
   ```bash
   ./generate.sh
   ```

### Opción 3: Maven
1. **Coloca todos tus archivos WSDL** en `src/main/resources/wsdl/`
2. **Ejecuta**:
   ```bash
   mvn clean generate-sources
   ```

## 📁 Archivos generados

- **Aplicación Web**: Descarga ZIP automáticamente
- **Local**: `target/generated-sources/cxf/`

**El sistema detecta automáticamente todos los archivos `.wsdl` y genera las clases correspondientes.**

## 🌐 Despliegue Web

**Opciones de despliegue:**
- **Heroku**: `git push heroku main`
- **Railway**: Conecta repositorio
- **AWS Elastic Beanstalk**: Sube el JAR
- **Render**: Deploy automático

## 📂 Estructura del proyecto

```
src/
├── main/
│   ├── java/com/example/wsdlgenerator/
│   │   ├── WsdlGeneratorApplication.java
│   │   ├── WsdlController.java
│   │   └── WsdlService.java
│   └── resources/
│       ├── static/index.html
│       └── wsdl/
│           ├── servicio1.wsdl
│           └── servicio2.wsdl
└── target/generated-sources/cxf/
    ├── com/empresa/servicio1/
    └── com/empresa/servicio2/
```