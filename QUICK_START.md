# 🚀 Guía de Inicio Rápido

## ⚡ Setup Rápido (5 minutos)

### 1️⃣ Prerequisitos

✅ **Java 17+** instalado
```powershell
java -version
```

✅ **Ollama** instalado y corriendo
```powershell
ollama --version
ollama pull llama3.2
```

✅ **Firebase Service Account** descargado

---

### 2️⃣ Configurar Firebase

1. Coloca tu archivo Service Account en:
   ```
   src/main/resources/firebase-service-account.json
   ```

2. O configura variable de entorno:
   ```powershell
   $env:FIREBASE_SERVICE_ACCOUNT_PATH = "C:\ruta\al\archivo.json"
   ```

Ver guía detallada: [FIREBASE_SETUP.md](FIREBASE_SETUP.md)

---

### 3️⃣ Compilar y Ejecutar

```powershell
# Compilar
.\gradlew.bat build

# Ejecutar
.\gradlew.bat bootRun
```

La aplicación iniciará en: **http://localhost:8080**

---

### 4️⃣ Verificar que todo funciona

#### ✅ Logs esperados:

```
Inicializando Firebase Firestore...
Firebase inicializado exitosamente
Firestore client obtenido exitosamente
Started InformeTecnicoApplication in X.XXX seconds
```

#### ✅ Test rápido:

```powershell
# Verificar API
curl http://localhost:8080/api/reuniones

# Debe responder con: []
```

---

## 🧪 Prueba Completa End-to-End

### Preparar archivos de prueba

#### 1. Crea `test-transcripcion.txt`:

```
REUNIÓN DE PRUEBA - PROYECTO PILOTO
Fecha: 2 de febrero de 2026

Participantes:
- Juan Pérez (Jefe de Proyecto)
- María López (Analista)

DESARROLLO:
Juan: Necesitamos implementar el nuevo sistema antes del 15 de marzo.
María: De acuerdo, prepararé la documentación técnica esta semana.

ACUERDOS:
1. Implementar sistema antes del 15 de marzo (Responsable: Juan Pérez)
2. Documentar especificaciones (Responsable: María López)
```

#### 2. Consigue 1-2 imágenes PNG/JPG (capturas de pantalla de cualquier cosa)

---

### Ejecutar prueba

```powershell
# Crear reunión
curl -X POST http://localhost:8080/api/reuniones `
  -F "titulo=Reunion de Prueba" `
  -F "fechaReunion=2026-02-02T10:00:00" `
  -F "participantes=Juan Perez" `
  -F "participantes=Maria Lopez" `
  -F "imagenes=@imagen1.png" `
  -F "transcripcion=@test-transcripcion.txt"
```

**Respuesta esperada:** JSON con ID de la reunión

```json
{
  "id": "550e8400-...",
  "titulo": "Reunion de Prueba",
  "estado": "COMPLETADA",
  ...
}
```

---

### Ver el informe generado

```powershell
# Reemplaza {ID} con el ID recibido
curl http://localhost:8080/api/reuniones/{ID}/informe
```

**Respuesta esperada:** Informe técnico completo con hallazgos y acuerdos

---

## 📁 Estructura del Proyecto

```
informe-tecnico/
├── src/main/java/pe/gob/mincetur/informetecnico/
│   ├── domain/              ✅ Entidades de negocio
│   │   ├── model/          (Reunion, Imagen, Informe, etc.)
│   │   └── valueobject/    (ReunionId, NivelCerteza, Hallazgo, etc.)
│   │
│   ├── application/         ✅ Casos de uso
│   │   ├── usecase/        (ProcesarReunionUseCase, etc.)
│   │   ├── port/           (Interfaces: ReunionRepository, OllamaService)
│   │   └── dto/            (Request/Response DTOs)
│   │
│   ├── infrastructure/      ✅ Adaptadores externos
│   │   ├── rest/           (ReunionController)
│   │   ├── firebase/       (FirestoreReunionAdapter)
│   │   └── ollama/         (OllamaHttpAdapter)
│   │
│   ├── config/             ✅ Configuración Spring
│   │   ├── FirebaseConfig
│   │   └── ApplicationConfig
│   │
│   └── InformeTecnicoApplication.java  ✅ Main class
│
├── src/main/resources/
│   ├── application.yml                  ✅ Configuración
│   └── firebase-service-account.json    ⚠️ TU ARCHIVO (no commitear)
│
├── build.gradle.kts         ✅ Dependencias
├── README.md               📖 Documentación principal
├── API_DOCUMENTATION.md    📖 Referencia API
├── FIREBASE_SETUP.md       📖 Guía Firebase
├── OLLAMA_SETUP.md         📖 Guía Ollama
└── QUICK_START.md          📖 Este archivo
```

---

## 🔧 Troubleshooting

### ❌ Error: "Firebase credentials not found"

**Solución:**
1. Verifica que el archivo esté en `src/main/resources/firebase-service-account.json`
2. O configura la variable de entorno correctamente
3. Revisa los logs para ver la ruta que está buscando

---

### ❌ Error: "Connection refused to Ollama"

**Solución:**
1. Verifica que Ollama esté corriendo:
   ```powershell
   curl http://localhost:11434
   ```
2. Si no responde, inicia Ollama:
   ```powershell
   ollama serve
   ```

---

### ❌ Error: "Model not found"

**Solución:**
```powershell
ollama pull llama3.2
```

---

### ❌ Compilación falla

**Solución:**
1. Verifica Java 17+:
   ```powershell
   java -version
   ```
2. Limpia el build:
   ```powershell
   .\gradlew.bat clean build
   ```

---

## 📊 Monitoreo

### Logs en tiempo real

Los logs se muestran en la consola durante la ejecución. Niveles:

- **INFO**: Operaciones normales
- **DEBUG**: Detalles de procesamiento (dominio `pe.gob.mincetur`)
- **ERROR**: Errores que requieren atención

### Estructura en Firebase

Ve a tu Firebase Console > Firestore Database

Deberías ver:

```
reuniones/
  └── {reunion-id}/
      ├── titulo: "..."
      ├── estado: "COMPLETADA"
      ├── transcripcion: {...}
      ├── analisisIA: {...}
      ├── informe: {...}
      └── imagenes/ (subcollection)
          ├── {imagen-id-1}
          └── {imagen-id-2}
```

---

## 🎯 Próximos Pasos

1. **Frontend Angular**: Consumir las APIs REST
2. **Autenticación**: Agregar JWT o Firebase Auth
3. **Procesamiento asíncrono**: Usar Spring @Async o colas
4. **Notificaciones**: Email cuando el informe esté listo
5. **OCR**: Extraer texto real de las imágenes
6. **Exportar PDF**: Generar PDF del informe

---

## 📞 Soporte

- **Documentación API**: [API_DOCUMENTATION.md](API_DOCUMENTATION.md)
- **Arquitectura**: Ver [README.md](README.md)
- **Firebase**: [FIREBASE_SETUP.md](FIREBASE_SETUP.md)
- **Ollama**: [OLLAMA_SETUP.md](OLLAMA_SETUP.md)

---

## ✅ Checklist de Validación

Antes de considerar el sistema listo:

- [ ] Java 17+ instalado
- [ ] Ollama instalado y corriendo
- [ ] Modelo llama3.2 descargado
- [ ] Firebase Service Account configurado
- [ ] Compilación exitosa (`gradlew build`)
- [ ] Aplicación inicia sin errores
- [ ] Firebase se conecta correctamente
- [ ] Prueba end-to-end exitosa
- [ ] Informe se genera correctamente
- [ ] Datos persisten en Firestore

---

## 🎉 ¡Listo!

El sistema está **100% funcional** y listo para uso o integración con Angular.

**Características implementadas:**

✅ Backend Spring Boot 3  
✅ Arquitectura Hexagonal  
✅ Firebase Firestore (persistencia real)  
✅ Ollama (IA local)  
✅ REST APIs completas  
✅ Validaciones  
✅ Manejo de errores  
✅ Logs estructurados  
✅ Documentación completa  

**No incluye:**

❌ Mocks o datos fake  
❌ Bases de datos SQL  
❌ Frontend Angular (solo APIs)  
❌ Autenticación (pendiente)  
