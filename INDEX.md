# 📚 Índice de Documentación

## Bienvenido al Sistema de Informes Técnicos con IA

Este proyecto implementa un backend completo Spring Boot 3 con Arquitectura Hexagonal para procesar reuniones técnicas, analizar contenido con IA (Ollama), y generar informes formales almacenados en Firebase Firestore.

---

## 🚀 Comenzar Aquí

### Para usuarios nuevos:
1. 📖 **[README.md](README.md)** - Vista general del proyecto
2. ⚡ **[QUICK_START.md](QUICK_START.md)** - Guía de inicio rápido (5 minutos)
3. 🔥 **[FIREBASE_SETUP.md](FIREBASE_SETUP.md)** - Configurar Firebase
4. 🤖 **[OLLAMA_SETUP.md](OLLAMA_SETUP.md)** - Configurar Ollama

### Para desarrolladores:
1. 📊 **[PROJECT_SUMMARY.md](PROJECT_SUMMARY.md)** - Resumen técnico completo
2. 📡 **[API_DOCUMENTATION.md](API_DOCUMENTATION.md)** - Referencia API REST
3. 🧪 **[test-data/](test-data/)** - Archivos de prueba y scripts

---

## 📖 Documentación Detallada

### [README.md](README.md)
**Qué contiene:**
- Descripción del proyecto
- Arquitectura general
- Stack tecnológico
- Requisitos del sistema
- Comandos básicos de ejecución
- Estructura de Firebase

**Cuándo leerlo:** Primero, para entender el proyecto

---

### [QUICK_START.md](QUICK_START.md)
**Qué contiene:**
- Setup rápido en 5 minutos
- Pasos mínimos para ejecutar
- Prueba end-to-end
- Troubleshooting común
- Checklist de validación

**Cuándo leerlo:** Cuando quieras ejecutar el proyecto rápidamente

---

### [PROJECT_SUMMARY.md](PROJECT_SUMMARY.md)
**Qué contiene:**
- Estructura completa del código
- Arquitectura hexagonal explicada
- Diagrama de capas
- Checklist de implementación
- Métricas del proyecto
- Roadmap de mejoras

**Cuándo leerlo:** Para entender la arquitectura y extensiones

---

### [API_DOCUMENTATION.md](API_DOCUMENTATION.md)
**Qué contiene:**
- Todos los endpoints REST
- Request/Response examples
- Códigos de error
- Ejemplos con cURL
- Ejemplos con Postman
- Límites y configuración

**Cuándo leerlo:** Para integrar con el frontend o testing

---

### [FIREBASE_SETUP.md](FIREBASE_SETUP.md)
**Qué contiene:**
- Crear proyecto en Firebase Console
- Habilitar Firestore
- Descargar Service Account
- Configuración en el proyecto
- Reglas de seguridad
- Troubleshooting Firebase

**Cuándo leerlo:** Antes de ejecutar por primera vez

---

### [OLLAMA_SETUP.md](OLLAMA_SETUP.md)
**Qué contiene:**
- Instalación de Ollama
- Descargar modelos (llama3.2)
- Configuración en el proyecto
- Uso en el sistema
- Troubleshooting Ollama
- Requisitos de hardware

**Cuándo leerlo:** Antes de ejecutar por primera vez

---

### [WEBVTT_PREPROCESSING.md](WEBVTT_PREPROCESSING.md)
**Qué contiene:**
- Soporte automático para formato WEBVTT
- Limpieza de subtítulos (timestamps, IDs)
- Ejemplos de transformación
- Flujo de procesamiento
- Métricas de rendimiento
- Logging y debugging

**Cuándo leerlo:** Si usas transcripciones de Zoom/Teams o tienes errores de JSON

---

## 🗂️ Estructura del Proyecto

```
informe-tecnico/
│
├── 📖 DOCUMENTACIÓN (ESTÁS AQUÍ)
│   ├── INDEX.md                    ← Este archivo
│   ├── README.md                   ← Empieza aquí
│   ├── QUICK_START.md              ← Guía rápida
│   ├── PROJECT_SUMMARY.md          ← Resumen técnico
│   ├── API_DOCUMENTATION.md        ← Referencia API
│   ├── FIREBASE_SETUP.md           ← Setup Firebase
│   └── OLLAMA_SETUP.md             ← Setup Ollama
│
├── 💻 CÓDIGO FUENTE
│   └── src/main/java/pe/gob/mincetur/informetecnico/
│       ├── domain/                 ← Entidades de negocio
│       ├── application/            ← Casos de uso
│       ├── infrastructure/         ← Adaptadores
│       ├── config/                 ← Configuración
│       └── InformeTecnicoApplication.java
│
├── ⚙️ CONFIGURACIÓN
│   ├── build.gradle.kts            ← Dependencias
│   ├── settings.gradle.kts
│   └── src/main/resources/
│       ├── application.yml         ← Configuración principal
│       └── firebase-service-account.json (no commitear)
│
├── 🧪 PRUEBAS
│   └── test-data/
│       ├── sample-transcripcion.txt   ← Datos de prueba
│       ├── test-api.ps1               ← Script automatizado
│       └── test-simple.ps1            ← Script simple
│
└── 🛠️ BUILD
    ├── gradlew.bat                 ← Gradle Windows
    ├── gradlew                     ← Gradle Linux/Mac
    └── gradle/wrapper/
```

---

## 🎯 Rutas de Aprendizaje

### 👨‍💼 Soy Project Manager / Stakeholder
**Tu ruta:**
1. [README.md](README.md) - Entender qué hace el sistema
2. [QUICK_START.md](QUICK_START.md) - Ver una demo funcionando
3. [API_DOCUMENTATION.md](API_DOCUMENTATION.md) - Entender las capacidades

---

### 👨‍💻 Soy Desarrollador Backend
**Tu ruta:**
1. [README.md](README.md) - Contexto general
2. [QUICK_START.md](QUICK_START.md) - Setup inicial
3. [PROJECT_SUMMARY.md](PROJECT_SUMMARY.md) - Arquitectura detallada
4. [API_DOCUMENTATION.md](API_DOCUMENTATION.md) - Endpoints
5. Explorar código en `src/`

---

### 👨‍🎨 Soy Desarrollador Frontend
**Tu ruta:**
1. [README.md](README.md) - Entender el backend
2. [API_DOCUMENTATION.md](API_DOCUMENTATION.md) - Integración REST
3. Probar con `test-data/test-api.ps1`
4. Consumir endpoints desde Angular

---

### 🔧 Soy DevOps / SysAdmin
**Tu ruta:**
1. [README.md](README.md) - Stack tecnológico
2. [FIREBASE_SETUP.md](FIREBASE_SETUP.md) - Firebase
3. [OLLAMA_SETUP.md](OLLAMA_SETUP.md) - Ollama
4. [PROJECT_SUMMARY.md](PROJECT_SUMMARY.md) - Arquitectura
5. Revisar `application.yml` para configuración

---

### 🧪 Soy QA / Tester
**Tu ruta:**
1. [QUICK_START.md](QUICK_START.md) - Setup
2. [API_DOCUMENTATION.md](API_DOCUMENTATION.md) - Casos de prueba
3. Ejecutar `test-data/test-api.ps1`
4. Revisar respuestas en Postman

---

## 🔍 Búsqueda Rápida

### ¿Cómo ejecutar el proyecto?
→ [QUICK_START.md](QUICK_START.md) - Sección "Setup Rápido"

### ¿Cómo configurar Firebase?
→ [FIREBASE_SETUP.md](FIREBASE_SETUP.md)

### ¿Cómo instalar Ollama?
→ [OLLAMA_SETUP.md](OLLAMA_SETUP.md)

### ¿Cuáles son los endpoints disponibles?
→ [API_DOCUMENTATION.md](API_DOCUMENTATION.md) - Sección "Endpoints"

### ¿Cómo probar el API?
→ [API_DOCUMENTATION.md](API_DOCUMENTATION.md) - Sección "Ejemplos con cURL"  
→ `test-data/test-api.ps1`

### ¿Cuál es la arquitectura del proyecto?
→ [PROJECT_SUMMARY.md](PROJECT_SUMMARY.md) - Sección "Arquitectura"

### ¿Cómo se estructura el código?
→ [PROJECT_SUMMARY.md](PROJECT_SUMMARY.md) - Sección "Estructura"

### ¿Qué tecnologías se usan?
→ [README.md](README.md) - Sección "Tecnologías"  
→ `build.gradle.kts`

### ¿Cómo funciona Firebase?
→ [README.md](README.md) - Sección "Estructura Firebase"  
→ [FIREBASE_SETUP.md](FIREBASE_SETUP.md)

### ¿Problemas comunes?
→ [QUICK_START.md](QUICK_START.md) - Sección "Troubleshooting"  
→ [FIREBASE_SETUP.md](FIREBASE_SETUP.md) - Sección "Troubleshooting"  
→ [OLLAMA_SETUP.md](OLLAMA_SETUP.md) - Sección "Troubleshooting"

---

## 📋 Checklist Inicial

Antes de comenzar, asegúrate de tener:

- [ ] Java 17+ instalado
- [ ] Ollama instalado
- [ ] Modelo llama3.2 descargado
- [ ] Firebase proyecto creado
- [ ] Service Account descargado
- [ ] Leído [QUICK_START.md](QUICK_START.md)

---

## 🆘 ¿Necesitas Ayuda?

### Paso 1: Busca en la documentación
Usa la **Búsqueda Rápida** arriba para encontrar tu respuesta

### Paso 2: Revisa Troubleshooting
- [QUICK_START.md](QUICK_START.md#troubleshooting)
- [FIREBASE_SETUP.md](FIREBASE_SETUP.md#troubleshooting)
- [OLLAMA_SETUP.md](OLLAMA_SETUP.md#troubleshooting)

### Paso 3: Verifica logs
Los logs de la aplicación contienen información detallada de errores

---

## 🎓 Recursos Adicionales

### Documentación Externa
- **Spring Boot**: https://spring.io/projects/spring-boot
- **Firebase**: https://firebase.google.com/docs
- **Ollama**: https://ollama.ai
- **Gradle**: https://gradle.org

### Arquitectura
- **Hexagonal Architecture**: https://alistair.cockburn.us/hexagonal-architecture/
- **DDD**: https://martinfowler.com/tags/domain%20driven%20design.html

---

## ✨ Siguiente Paso

**¿Primera vez aquí?**  
👉 Comienza con [QUICK_START.md](QUICK_START.md)

**¿Ya configuraste todo?**  
👉 Ejecuta: `.\gradlew.bat bootRun`

**¿Quieres integrar con frontend?**  
👉 Lee [API_DOCUMENTATION.md](API_DOCUMENTATION.md)

---

## 📊 Mapa del Proyecto

```
┌─────────────────────────────────────────────────────────┐
│                   EMPEZAR AQUÍ                          │
│                                                         │
│  1. README.md         ← Vista general                  │
│  2. QUICK_START.md    ← Setup rápido                   │
│  3. Ejecutar app      ← gradlew bootRun               │
│  4. Probar API        ← test-data/test-api.ps1        │
└─────────────────────────────────────────────────────────┘
                            │
        ┌───────────────────┼───────────────────┐
        ▼                   ▼                   ▼
┌──────────────┐   ┌─────────────────┐   ┌──────────────┐
│   Firebase   │   │     Ollama      │   │  Código      │
│   Setup      │   │     Setup       │   │  Fuente      │
│              │   │                 │   │              │
│ FIREBASE_    │   │ OLLAMA_         │   │ PROJECT_     │
│ SETUP.md     │   │ SETUP.md        │   │ SUMMARY.md   │
└──────────────┘   └─────────────────┘   └──────────────┘
        │                   │                   │
        └───────────────────┼───────────────────┘
                            ▼
                  ┌─────────────────┐
                  │   Integración   │
                  │   Frontend      │
                  │                 │
                  │ API_            │
                  │ DOCUMENTATION   │
                  └─────────────────┘
```

---

**¡Bienvenido al proyecto! 🎉**

*Sistema de Informes Técnicos con IA - MINCETUR*  
*Versión 1.0.0 - Febrero 2026*
