# Sistema de Informes Técnicos - MINCETUR

Sistema backend Spring Boot 3 para procesamiento automático de actas de reuniones técnicas mediante IA (Ollama) con persistencia en Firebase Firestore.

## 🏗️ Arquitectura

**Hexagonal Architecture (Ports & Adapters)**

```
src/main/java/pe/gob/mincetur/informetecnico/
├── domain/              # Lógica de negocio pura
│   ├── model/          # Entidades de dominio
│   └── valueobject/    # Objetos de valor
├── application/        # Casos de uso
│   ├── usecase/       # Implementación de casos de uso
│   ├── port/          # Interfaces (puertos)
│   └── dto/           # DTOs de aplicación
├── infrastructure/    # Adaptadores externos
│   ├── rest/         # Controladores REST
│   ├── firebase/     # Adaptador Firebase Firestore
│   └── ollama/       # Adaptador Ollama AI
└── config/           # Configuración Spring
```

## 🚀 Tecnologías

- **Java 17**
- **Spring Boot 3.2.2**
- **Gradle Kotlin DSL**
- **Firebase Admin SDK 9.2.0**
- **Ollama** (IA local vía HTTP)
- **WebFlux WebClient** (cliente HTTP reactivo)

## 📋 Prerrequisitos

1. **JDK 17+** instalado
2. **Ollama** instalado y corriendo localmente (`http://localhost:11434`)
3. **Firebase Service Account JSON** descargado desde Firebase Console

## ⚙️ Configuración

### 1. Firebase Service Account

1. Descarga el archivo JSON desde Firebase Console
2. Guárdalo en `src/main/resources/firebase-service-account.json`
3. O configura la variable de entorno: `FIREBASE_SERVICE_ACCOUNT_PATH`

### 2. Variables de Entorno (Opcional)

```bash
FIREBASE_SERVICE_ACCOUNT_PATH=ruta/al/archivo.json
FIREBASE_DATABASE_URL=https://tu-proyecto.firebaseio.com
OLLAMA_BASE_URL=http://localhost:11434
OLLAMA_MODEL=llama3.2
```

## 🏃 Ejecución

### Windows (PowerShell)

```powershell
# Compilar
.\gradlew.bat build

# Ejecutar
.\gradlew.bat bootRun
```

### Linux/Mac

```bash
# Compilar
./gradlew build

# Ejecutar
./gradlew bootRun
```

## 📡 API REST

### Endpoints Principales

#### Cargar Nueva Reunión
```http
POST /api/reuniones
Content-Type: multipart/form-data

- imagenes: List<MultipartFile> (capturas de pantalla)
- transcripcion: MultipartFile (archivo .txt)
- metadata: JSON { titulo, fecha, participantes }
```

#### Obtener Reunión
```http
GET /api/reuniones/{id}
```

#### Obtener Informe Generado
```http
GET /api/reuniones/{id}/informe
```

## 🔥 Estructura Firebase

```
reuniones/{reunionId}
├── metadata (map)
│   ├── titulo
│   ├── fecha
│   ├── participantes
│   └── estado
├── transcripcion (map)
│   └── contenido
├── imagenes (subcollection)
│   └── {imagenId}
│       ├── nombre
│       ├── base64Data
│       └── orden
├── analisisIA (map)
│   ├── promptEnviado
│   ├── respuestaOllama
│   ├── fechaAnalisis
│   └── modelo
└── informe (map)
    ├── contenido
    ├── hallazgos (array)
    ├── acuerdos (array)
    ├── compromisos (array)
    └── fechaGeneracion
```

## 🤖 Integración Ollama

El sistema envía a Ollama:
- Texto de la transcripción (con preprocesamiento automático de WEBVTT)
- Contexto extraído de imágenes
- Prompt estructurado con instrucciones claras

Ollama responde con JSON estructurado clasificando:
- **Certeza ALTA**: Datos explícitos en transcripción
- **Certeza MEDIA**: Inferencias de imagen + texto
- **Certeza BAJA**: Inferencias contextuales

> 📚 **Ver:** [WEBVTT_PREPROCESSING.md](WEBVTT_PREPROCESSING.md) para detalles sobre el soporte de subtítulos WEBVTT

## 📝 Notas de Producción

✅ **Implementado:**
- Inicialización real de Firebase desde código
- Creación dinámica de collections y subcollections
- Integración HTTP con Ollama
- Validación de entrada
- Manejo de errores
- Logging estructurado

❌ **NO incluye:**
- Mocks o datos de prueba
- Bases de datos SQL
- Persistencia local

## 🔒 Seguridad

⚠️ **IMPORTANTE**: 
- **NUNCA** commitear `firebase-service-account.json`
- Usar variables de entorno en producción
- Revisar `.gitignore`

## 📄 Licencia

Uso interno - MINCETUR
