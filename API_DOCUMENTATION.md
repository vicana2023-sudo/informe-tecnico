# API REST Documentation

## Base URL

```
http://localhost:8080/api
```

---

## 📋 Endpoints

### 1. Crear nueva reunión

**POST** `/reuniones`

Carga una nueva reunión con imágenes y transcripción para análisis.

#### Request

**Content-Type:** `multipart/form-data`

| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| titulo | String | ✅ | Título de la reunión |
| fechaReunion | String (ISO DateTime) | ✅ | Fecha y hora de la reunión |
| participantes | List<String> | ❌ | Lista de participantes |
| imagenes | List<MultipartFile> | ✅ | Capturas de pantalla (mín. 1) |
| transcripcion | MultipartFile | ✅ | Archivo .txt con transcripción |

#### 📝 Formato de Transcripción

El archivo de transcripción debe ser un archivo `.txt` y puede estar en dos formatos:

**1. Texto plano (recomendado):**
```
Juan Pérez: Buenos días, iniciamos la reunión técnica del proyecto X...

María García: Confirmo que entregaremos el documento el 20 de enero...

ACUERDO: Se aprobó el presupuesto de S/ 50,000

Pedro López: Me comprometo a enviar los planos arquitectónicos...
```

**2. Formato WEBVTT (subtítulos - soportado automáticamente):**
```
WEBVTT
2f5974e8-6546-41a8-a727-e7cfbc204bdc-0
00:00:02.120 --> 00:00:05.350
Buenos días, iniciamos la reunión...
```

> ⚙️ **Nota Técnica:** Si el archivo está en formato WEBVTT (subtítulos de Zoom, Teams, etc.), el sistema automáticamente limpiará los timestamps, IDs y metadatos, extrayendo solo el contenido del diálogo. Ver [WEBVTT_PREPROCESSING.md](WEBVTT_PREPROCESSING.md) para más detalles.

**Recomendaciones para mejores resultados:**
- ✅ Incluir nombres de participantes
- ✅ Marcar explícitamente **ACUERDOS** y **COMPROMISOS**
- ✅ Mencionar fechas de compromisos
- ✅ Identificar responsables de cada tarea
- ✅ Incluir contexto técnico o administrativo relevante

#### Ejemplo con cURL (PowerShell)

```powershell
curl -X POST http://localhost:8080/api/reuniones `
  -F "titulo=Reunion de Coordinacion TI" `
  -F "fechaReunion=2026-02-02T10:00:00" `
  -F "participantes=Juan Perez" `
  -F "participantes=Maria Lopez" `
  -F "imagenes=@imagen1.png" `
  -F "imagenes=@imagen2.png" `
  -F "transcripcion=@transcripcion.txt"
```

#### Response (201 Created)

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "titulo": "Reunion de Coordinacion TI",
  "fechaReunion": "2026-02-02T10:00:00",
  "participantes": ["Juan Perez", "Maria Lopez"],
  "estado": "COMPLETADA",
  "cantidadImagenes": 2,
  "tieneTranscripcion": true,
  "tieneAnalisis": true,
  "tieneInforme": true,
  "fechaCreacion": "2026-02-02T10:05:00",
  "fechaActualizacion": "2026-02-02T10:07:00"
}
```

---

### 2. Obtener reunión por ID

**GET** `/reuniones/{id}`

Obtiene los datos completos de una reunión.

#### Request

```
GET /reuniones/550e8400-e29b-41d4-a716-446655440000
```

#### Ejemplo con cURL

```powershell
curl http://localhost:8080/api/reuniones/550e8400-e29b-41d4-a716-446655440000
```

#### Response (200 OK)

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "titulo": "Reunion de Coordinacion TI",
  "fechaReunion": "2026-02-02T10:00:00",
  "participantes": ["Juan Perez", "Maria Lopez"],
  "estado": "COMPLETADA",
  "cantidadImagenes": 2,
  "tieneTranscripcion": true,
  "tieneAnalisis": true,
  "tieneInforme": true,
  "fechaCreacion": "2026-02-02T10:05:00",
  "fechaActualizacion": "2026-02-02T10:07:00"
}
```

#### Response (404 Not Found)

```json
{
  "mensaje": "Reunión no encontrada con ID: 550e8400-e29b-41d4-a716-446655440000",
  "codigo": "NOT_FOUND",
  "timestamp": "2026-02-02T10:10:00",
  "path": "/api/reuniones/550e8400-e29b-41d4-a716-446655440000"
}
```

---

### 3. Listar reuniones

**GET** `/reuniones`

Lista todas las reuniones o filtradas por estado.

#### Request Parameters

| Parámetro | Tipo | Requerido | Descripción |
|-----------|------|-----------|-------------|
| estado | String | ❌ | Filtrar por estado: CARGADA, EN_PROCESO, ANALIZADA, COMPLETADA, ERROR |

#### Ejemplos con cURL

```powershell
# Listar todas
curl http://localhost:8080/api/reuniones

# Filtrar por estado
curl "http://localhost:8080/api/reuniones?estado=COMPLETADA"
```

#### Response (200 OK)

```json
[
  {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "titulo": "Reunion de Coordinacion TI",
    "fechaReunion": "2026-02-02T10:00:00",
    "estado": "COMPLETADA",
    "cantidadImagenes": 2,
    "tieneTranscripcion": true,
    "tieneAnalisis": true,
    "tieneInforme": true,
    "fechaCreacion": "2026-02-02T10:05:00",
    "fechaActualizacion": "2026-02-02T10:07:00"
  },
  {
    "id": "660f9511-f39c-52e5-b827-557766551111",
    "titulo": "Reunion Mensual",
    "fechaReunion": "2026-02-01T15:00:00",
    "estado": "EN_PROCESO",
    "cantidadImagenes": 3,
    "tieneTranscripcion": true,
    "tieneAnalisis": false,
    "tieneInforme": false,
    "fechaCreacion": "2026-02-01T15:05:00",
    "fechaActualizacion": "2026-02-01T15:06:00"
  }
]
```

---

### 4. Obtener informe de reunión

**GET** `/reuniones/{id}/informe`

Obtiene el informe técnico generado para una reunión.

#### Request

```
GET /reuniones/550e8400-e29b-41d4-a716-446655440000/informe
```

#### Ejemplo con cURL

```powershell
curl http://localhost:8080/api/reuniones/550e8400-e29b-41d4-a716-446655440000/informe
```

#### Response (200 OK)

```json
{
  "contenido": "═══════════════════════════════════════════════════════\n           INFORME TÉCNICO DE REUNIÓN\n═══════════════════════════════════════════════════════\n\n...",
  "hallazgos": [
    {
      "descripcion": "Se discutió la implementación del nuevo sistema de gestión documental",
      "certeza": "ALTA",
      "categoria": "técnico",
      "fuente": "transcripción"
    },
    {
      "descripcion": "Necesidad de actualización de servidores",
      "certeza": "MEDIA",
      "categoria": "infraestructura",
      "fuente": "imagen + texto"
    }
  ],
  "acuerdos": [
    {
      "descripcion": "Implementar el sistema antes del 15 de marzo",
      "responsable": "Juan Perez",
      "fechaCompromiso": "2026-03-15",
      "certeza": "ALTA",
      "estado": "pendiente"
    }
  ],
  "compromisos": [
    "Presentar propuesta técnica la próxima semana",
    "Coordinar con el área de infraestructura"
  ],
  "fechaGeneracion": "2026-02-02T10:07:00",
  "conclusion": "La reunión fue productiva y se establecieron compromisos claros para avanzar con el proyecto.",
  "recomendaciones": [
    "Realizar seguimiento semanal de los avances",
    "Documentar todas las decisiones técnicas"
  ]
}
```

#### Response (404 Not Found)

Si la reunión no existe o no tiene informe generado:

```json
{
  "mensaje": "Reunión no encontrada con ID: ...",
  "codigo": "NOT_FOUND",
  "timestamp": "2026-02-02T10:10:00",
  "path": "/api/reuniones/.../informe"
}
```

---

## 🔧 Estados de Reunión

| Estado | Descripción |
|--------|-------------|
| **CARGADA** | Reunión creada, datos iniciales guardados |
| **EN_PROCESO** | Análisis de IA en progreso |
| **ANALIZADA** | Análisis completado, pendiente generación de informe |
| **COMPLETADA** | Informe generado exitosamente |
| **ERROR** | Error durante el procesamiento |

---

## 🚨 Códigos de Error

### 400 Bad Request

```json
{
  "mensaje": "Error de validación: El título es obligatorio",
  "codigo": "VALIDATION_ERROR",
  "timestamp": "2026-02-02T10:10:00",
  "path": "/api/reuniones"
}
```

### 404 Not Found

```json
{
  "mensaje": "Reunión no encontrada con ID: ...",
  "codigo": "NOT_FOUND",
  "timestamp": "2026-02-02T10:10:00",
  "path": "/api/reuniones/..."
}
```

### 413 Payload Too Large

```json
{
  "mensaje": "El tamaño del archivo excede el límite permitido",
  "codigo": "FILE_SIZE_EXCEEDED",
  "timestamp": "2026-02-02T10:10:00",
  "path": "/api/reuniones"
}
```

### 500 Internal Server Error

```json
{
  "mensaje": "Error interno del servidor: ...",
  "codigo": "INTERNAL_ERROR",
  "timestamp": "2026-02-02T10:10:00",
  "path": "/api/reuniones"
}
```

---

## 📝 Ejemplos de archivos de prueba

### transcripcion.txt

```
REUNIÓN DE COORDINACIÓN - PROYECTO SISTEMA DE GESTIÓN DOCUMENTAL
Fecha: 2 de febrero de 2026
Hora: 10:00 AM
Participantes: Juan Pérez (Jefe TI), María López (Analista), Carlos Ramírez (Desarrollador)

AGENDA:
1. Revisión del avance del proyecto
2. Definición de próximos pasos
3. Asignación de responsabilidades

DESARROLLO:

Juan: Buenos días a todos. Iniciamos la reunión para revisar el avance del proyecto del sistema de gestión documental.

María: Hemos avanzado un 60% en el análisis de requerimientos. Falta definir la integración con el sistema actual.

Juan: Perfecto. Carlos, ¿cómo va el desarrollo del módulo de carga de documentos?

Carlos: Ya está funcional, pero necesitamos actualizar los servidores antes de desplegarlo en producción.

Juan: De acuerdo. Voy a coordinar con infraestructura esta semana. María, ¿puedes presentar la propuesta de integración para la próxima reunión?

María: Sí, la tendré lista el viernes.

ACUERDOS:
- Implementar el sistema antes del 15 de marzo (Responsable: Juan Pérez)
- Presentar propuesta de integración el viernes (Responsable: María López)
- Coordinar actualización de servidores (Responsable: Juan Pérez)

FIN DE LA REUNIÓN: 11:00 AM
```

---

## 🧪 Testing con Postman

### Collection Variables

```json
{
  "base_url": "http://localhost:8080/api",
  "reunion_id": "{{reunion_id}}"
}
```

### 1. Crear Reunión

```
POST {{base_url}}/reuniones
Body: form-data
- titulo: "Reunion de Prueba"
- fechaReunion: "2026-02-02T10:00:00"
- participantes: "Juan Perez"
- participantes: "Maria Lopez"
- imagenes: [archivo]
- transcripcion: [archivo]
```

**Tests (JS):**
```javascript
pm.test("Status code is 201", function () {
    pm.response.to.have.status(201);
});

pm.test("Response has id", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData).to.have.property('id');
    pm.collectionVariables.set("reunion_id", jsonData.id);
});
```

### 2. Obtener Reunión

```
GET {{base_url}}/reuniones/{{reunion_id}}
```

### 3. Obtener Informe

```
GET {{base_url}}/reuniones/{{reunion_id}}/informe
```

---

## 🔒 CORS

El backend está configurado para aceptar peticiones desde:
- `http://localhost:4200` (Angular dev server)
- `http://localhost:8080`

Métodos permitidos: `GET`, `POST`, `PUT`, `DELETE`, `OPTIONS`

---

## 📊 Límites

| Límite | Valor |
|--------|-------|
| Tamaño máximo de archivo individual | 50 MB |
| Tamaño máximo de request | 100 MB |
| Timeout de Ollama | 5 minutos |
| Imágenes por reunión | Sin límite técnico (recomendado < 10) |
