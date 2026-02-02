# Configuración de Firebase

## 📋 Pasos para configurar Firebase

### 1. Crear proyecto en Firebase Console

1. Ve a [Firebase Console](https://console.firebase.google.com/)
2. Haz clic en "Agregar proyecto"
3. Sigue los pasos de configuración

### 2. Habilitar Firestore

1. En tu proyecto Firebase, ve a "Firestore Database"
2. Haz clic en "Crear base de datos"
3. Selecciona modo de producción o prueba
4. Elige la ubicación (preferiblemente cerca de tu servidor)

### 3. Descargar Service Account

1. Ve a Configuración del proyecto (ícono de engranaje)
2. Pestaña "Cuentas de servicio"
3. Haz clic en "Generar nueva clave privada"
4. Se descargará un archivo JSON

### 4. Configurar en el proyecto

**Opción A: Archivo en resources (Desarrollo)**

1. Renombra el archivo descargado a `firebase-service-account.json`
2. Colócalo en `src/main/resources/`
3. ⚠️ Asegúrate de que `.gitignore` lo excluya

**Opción B: Variable de entorno (Producción)**

```bash
# Windows PowerShell
$env:FIREBASE_SERVICE_ACCOUNT_PATH = "C:\ruta\al\archivo\firebase-service-account.json"
$env:FIREBASE_DATABASE_URL = "https://tu-proyecto-id.firebaseio.com"

# Linux/Mac
export FIREBASE_SERVICE_ACCOUNT_PATH="/ruta/al/archivo/firebase-service-account.json"
export FIREBASE_DATABASE_URL="https://tu-proyecto-id.firebaseio.com"
```

### 5. Verificar configuración

El archivo debe tener esta estructura:

```json
{
  "type": "service_account",
  "project_id": "tu-proyecto-id",
  "private_key_id": "...",
  "private_key": "-----BEGIN PRIVATE KEY-----\n...\n-----END PRIVATE KEY-----\n",
  "client_email": "firebase-adminsdk-xxxxx@tu-proyecto-id.iam.gserviceaccount.com",
  ...
}
```

### 6. Reglas de Firestore (Opcional)

Para desarrollo, puedes usar reglas permisivas:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if true; // Solo para desarrollo
    }
  }
}
```

Para producción, configura reglas más restrictivas según tus necesidades.

## 🔒 Seguridad

⚠️ **IMPORTANTE:**

- **NUNCA** commitear el archivo Service Account a Git
- Usar variables de entorno en producción
- Rotar las claves periódicamente
- Configurar reglas de seguridad en Firestore
- Limitar permisos de la cuenta de servicio

## 🧪 Probar conexión

Al iniciar la aplicación, deberías ver en los logs:

```
Inicializando Firebase Firestore...
Firebase inicializado exitosamente
Firestore client obtenido exitosamente
```

Si hay errores, revisa:

1. Que el archivo JSON esté en la ruta correcta
2. Que el formato del JSON sea válido
3. Que Firebase esté habilitado en tu proyecto
4. Los logs de error para más detalles
