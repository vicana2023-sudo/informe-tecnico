# Configuración de Ollama

## 📋 ¿Qué es Ollama?

Ollama es una plataforma para ejecutar modelos de lenguaje (LLMs) localmente en tu máquina. Permite usar modelos como Llama, Mistral, etc., sin necesidad de APIs externas.

## 🚀 Instalación

### Windows

1. Descarga Ollama desde: https://ollama.ai/download
2. Ejecuta el instalador
3. Ollama se ejecutará automáticamente como servicio

### Linux

```bash
curl -fsSL https://ollama.ai/install.sh | sh
```

### Mac

```bash
brew install ollama
```

## ✅ Verificar instalación

```powershell
# Windows PowerShell
ollama --version
```

Deberías ver la versión instalada.

## 📥 Descargar modelos

El sistema está configurado para usar `llama3.2`, pero puedes usar otros modelos:

```powershell
# Descargar Llama 3.2 (recomendado)
ollama pull llama3.2

# O descargar otros modelos
ollama pull llama3.1
ollama pull mistral
ollama pull codellama
```

Ver modelos disponibles: https://ollama.ai/library

## 🔧 Configurar en el proyecto

### application.yml

El sistema ya está configurado para usar Ollama en `localhost:11434`:

```yaml
ollama:
  base-url: http://localhost:11434
  model: llama3.2
  timeout: 300000  # 5 minutos
  temperature: 0.3
  max-tokens: 4096
```

### Variables de entorno (opcional)

```powershell
# Windows PowerShell
$env:OLLAMA_BASE_URL = "http://localhost:11434"
$env:OLLAMA_MODEL = "llama3.2"
```

## 🧪 Probar Ollama

### 1. Verificar que el servicio está corriendo

```powershell
curl http://localhost:11434
```

Respuesta esperada: `Ollama is running`

### 2. Probar generación de texto

```powershell
curl http://localhost:11434/api/generate -d '{
  "model": "llama3.2",
  "prompt": "¿Qué es un informe técnico?",
  "stream": false
}'
```

### 3. Listar modelos instalados

```powershell
ollama list
```

## 🎯 Uso en el sistema

El sistema usa Ollama para:

1. **Analizar transcripciones** de reuniones
2. **Extraer hallazgos** con nivel de certeza
3. **Identificar acuerdos** y compromisos
4. **Generar informes** estructurados

### Prompt enviado a Ollama

El sistema envía un prompt estructurado que incluye:

- Instrucciones claras de análisis
- Reglas de certeza (ALTA, MEDIA, BAJA)
- Formato JSON esperado
- Transcripción de la reunión
- Contexto de imágenes

### Respuesta esperada

Ollama debe responder con un JSON estructurado:

```json
{
  "hallazgos": [
    {
      "descripcion": "...",
      "certeza": "ALTA",
      "categoria": "técnico",
      "fuente": "transcripción"
    }
  ],
  "acuerdos": [
    {
      "descripcion": "...",
      "responsable": "Juan Pérez",
      "fechaCompromiso": "2026-03-15",
      "certeza": "ALTA",
      "estado": "pendiente"
    }
  ],
  "conclusion": "...",
  "recomendaciones": ["..."]
}
```

## 🔍 Troubleshooting

### Problema: "Connection refused"

**Causa:** Ollama no está corriendo

**Solución:**
```powershell
# Verificar si está corriendo
ollama serve

# O reiniciar el servicio (Windows)
Restart-Service ollama
```

### Problema: "Model not found"

**Causa:** El modelo no está descargado

**Solución:**
```powershell
ollama pull llama3.2
```

### Problema: Respuesta muy lenta

**Causas posibles:**
- Hardware insuficiente (RAM, GPU)
- Modelo muy grande
- Timeout muy corto

**Soluciones:**
- Usar un modelo más pequeño (ej: `llama3.2-small`)
- Aumentar RAM disponible
- Aumentar timeout en `application.yml`
- Usar GPU si está disponible

### Problema: Respuesta no es JSON válido

**Causa:** El modelo no siguió las instrucciones

**Solución:**
- El sistema intenta extraer el JSON de la respuesta
- Se genera un informe básico si falla el parseo
- Considera ajustar el prompt o usar un modelo más potente

## 📊 Requisitos de hardware

### Mínimo
- RAM: 8 GB
- Modelo recomendado: `llama3.2` (3B parámetros)

### Recomendado
- RAM: 16 GB+
- GPU: NVIDIA con 8GB+ VRAM (opcional)
- Modelo recomendado: `llama3.2` o `llama3.1`

### Óptimo
- RAM: 32 GB+
- GPU: NVIDIA con 16GB+ VRAM
- Modelo: `llama3.1:70b` para mejor calidad

## 🔐 Seguridad

Ollama ejecuta modelos **localmente**, lo que significa:

✅ **Ventajas:**
- No se envían datos a servicios externos
- Control total sobre la privacidad
- Sin costos por uso de API
- Funciona sin internet

⚠️ **Consideraciones:**
- Requiere hardware adecuado
- Procesamiento puede ser más lento que APIs cloud
- Mantenimiento local

## 🚦 Estado del servicio

Al iniciar la aplicación Spring Boot, deberías ver en los logs:

```
Verificando disponibilidad de Ollama...
Ollama está disponible
Iniciando análisis con Ollama - Modelo: llama3.2
```

## 📚 Recursos adicionales

- **Documentación oficial:** https://github.com/ollama/ollama
- **Modelos disponibles:** https://ollama.ai/library
- **API Reference:** https://github.com/ollama/ollama/blob/main/docs/api.md
- **Discord:** https://discord.gg/ollama
