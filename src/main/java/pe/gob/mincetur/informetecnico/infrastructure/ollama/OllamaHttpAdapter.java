package pe.gob.mincetur.informetecnico.infrastructure.ollama;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import pe.gob.mincetur.informetecnico.application.port.OllamaService;
import pe.gob.mincetur.informetecnico.domain.model.AnalisisIA;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Adaptador HTTP para integración con Ollama.
 * Implementa el puerto OllamaService usando WebClient.
 */
@Slf4j
@Service
public class OllamaHttpAdapter implements OllamaService {

    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    @Value("${ollama.model}")
    private String modelo;

    @Value("${ollama.temperature}")
    private double temperature;

    @Value("${ollama.max-tokens}")
    private int maxTokens;

    @Value("${ollama.timeout}")
    private long timeoutMs;

    public OllamaHttpAdapter(
            @Value("${ollama.base-url}") String baseUrl,
            ObjectMapper objectMapper) {
        this.webClient = WebClient.builder()
            .baseUrl(baseUrl)
            .build();
        this.objectMapper = objectMapper;
    }

    @Override
    public AnalisisIA analizarReunion(String transcripcion, List<String> imagenesBase64) {
        log.info("Iniciando análisis con Ollama - Modelo: {}", modelo);

        long startTime = System.currentTimeMillis();

        try {
            // Preprocesar transcripción para limpiar formato WEBVTT
            String transcripcionLimpia = limpiarTranscripcionVTT(transcripcion);
            log.debug("Transcripción preprocesada: {} caracteres originales -> {} caracteres limpios",
                    transcripcion.length(), transcripcionLimpia.length());

            // Generar prompt estructurado
            String contextoImagenes = generarContextoImagenes(imagenesBase64);
            String prompt = generarPrompt(transcripcionLimpia, contextoImagenes);

            log.debug("Prompt generado con {} caracteres", prompt.length());

            // Construir request para Ollama
            Map<String, Object> request = construirRequest(prompt);

            // Llamar a Ollama API
            String respuesta = llamarOllamaAPI(request);

            long processingTime = System.currentTimeMillis() - startTime;

            // Construir resultado exitoso
            AnalisisIA analisis = AnalisisIA.builder()
                .promptEnviado(prompt)
                .respuestaRaw(respuesta)
                .modelo(modelo)
                .fechaAnalisis(LocalDateTime.now())
                .tiempoProcesamientoMs(processingTime)
                .exitoso(true)
                .build();

            log.info("Análisis completado en {} ms", processingTime);
            return analisis;

        } catch (Exception e) {
            log.error("Error en análisis con Ollama: {}", e.getMessage(), e);

            long processingTime = System.currentTimeMillis() - startTime;

            // Construir resultado fallido
            AnalisisIA analisis = AnalisisIA.builder()
                .promptEnviado("Error antes de enviar")
                .modelo(modelo)
                .fechaAnalisis(LocalDateTime.now())
                .tiempoProcesamientoMs(processingTime)
                .exitoso(false)
                .errorMensaje(e.getMessage())
                .build();

            return analisis;
        }
    }

    @Override
    public String generarPrompt(String transcripcion, String contextoImagenes) {
        StringBuilder prompt = new StringBuilder();

        prompt.append("# INSTRUCCIONES PARA ANÁLISIS DE REUNIÓN TÉCNICA\n\n");

        prompt.append("Eres un asistente experto en análisis de reuniones técnicas. ");
        prompt.append("Tu tarea es analizar la siguiente información y generar un informe estructurado en formato JSON.\n\n");

        prompt.append("## REGLAS ESTRICTAS:\n");
        prompt.append("1. NO INVENTAR información que no esté presente\n");
        prompt.append("2. Extraer SOLO acuerdos y compromisos EXPLÍCITOS\n");
        prompt.append("3. Clasificar cada hallazgo con nivel de certeza:\n");
        prompt.append("   - ALTA: Dato explícito en transcripción\n");
        prompt.append("   - MEDIA: Inferencia con imagen + texto\n");
        prompt.append("   - BAJA: Inferencia contextual\n");
        prompt.append("4. Declarar ausencia de datos si no existen\n");
        prompt.append("5. Responder ÚNICAMENTE en formato JSON válido\n\n");

        prompt.append("## FORMATO DE RESPUESTA ESPERADO:\n");
        prompt.append("```json\n");
        prompt.append("{\n");
        prompt.append("  \"hallazgos\": [\n");
        prompt.append("    {\n");
        prompt.append("      \"descripcion\": \"Descripción del hallazgo\",\n");
        prompt.append("      \"certeza\": \"ALTA|MEDIA|BAJA\",\n");
        prompt.append("      \"categoria\": \"técnico|administrativo|legal\",\n");
        prompt.append("      \"fuente\": \"transcripción|imagen|inferencia\"\n");
        prompt.append("    }\n");
        prompt.append("  ],\n");
        prompt.append("  \"acuerdos\": [\n");
        prompt.append("    {\n");
        prompt.append("      \"descripcion\": \"Descripción del acuerdo\",\n");
        prompt.append("      \"responsable\": \"Nombre del responsable o null\",\n");
        prompt.append("      \"fechaCompromiso\": \"YYYY-MM-DD o null\",\n");
        prompt.append("      \"certeza\": \"ALTA|MEDIA|BAJA\",\n");
        prompt.append("      \"estado\": \"pendiente\"\n");
        prompt.append("    }\n");
        prompt.append("  ],\n");
        prompt.append("  \"compromisos\": [\"Lista de compromisos identificados\"],\n");
        prompt.append("  \"conclusion\": \"Resumen ejecutivo de la reunión\",\n");
        prompt.append("  \"recomendaciones\": [\"Lista de recomendaciones\"]\n");
        prompt.append("}\n");
        prompt.append("```\n\n");

        prompt.append("## DATOS A ANALIZAR:\n\n");

        prompt.append("### TRANSCRIPCIÓN:\n");
        prompt.append("```\n");
        prompt.append(transcripcion);
        prompt.append("\n```\n\n");

        if (contextoImagenes != null && !contextoImagenes.isBlank()) {
            prompt.append("### CONTEXTO DE IMÁGENES:\n");
            prompt.append(contextoImagenes);
            prompt.append("\n\n");
        }

        prompt.append("## TU ANÁLISIS EN JSON:\n");

        return prompt.toString();
    }

    @Override
    public boolean verificarDisponibilidad() {
        try {
            log.debug("Verificando disponibilidad de Ollama...");

            webClient.get()
                .uri("/")
                .retrieve()
                .bodyToMono(String.class)
                .timeout(Duration.ofSeconds(5))
                .block();

            log.info("Ollama está disponible");
            return true;

        } catch (Exception e) {
            log.error("Ollama no está disponible: {}", e.getMessage());
            return false;
        }
    }

    // ========== MÉTODOS PRIVADOS ==========

    private String generarContextoImagenes(List<String> imagenesBase64) {
        if (imagenesBase64 == null || imagenesBase64.isEmpty()) {
            return "No hay imágenes disponibles para análisis.";
        }

        StringBuilder contexto = new StringBuilder();
        contexto.append(String.format("Se proporcionaron %d imágenes de la reunión.\n", imagenesBase64.size()));
        contexto.append("(Análisis visual no implementado en esta versión. ");
        contexto.append("Se recomienda describir manualmente el contenido de las imágenes en la transcripción)\n");

        return contexto.toString();
    }

    private Map<String, Object> construirRequest(String prompt) {
        Map<String, Object> request = new HashMap<>();
        request.put("model", modelo);
        request.put("prompt", prompt);
        request.put("stream", false);

        // Opciones adicionales
        Map<String, Object> options = new HashMap<>();
        options.put("temperature", temperature);
        options.put("num_predict", maxTokens);
        request.put("options", options);

        return request;
    }

    private String llamarOllamaAPI(Map<String, Object> request) {
        try {
            log.debug("Llamando a Ollama API: {}/api/generate", webClient.toString());

            String response = webClient.post()
                .uri("/api/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(String.class)
                .timeout(Duration.ofMillis(timeoutMs))
                .block();

            if (response == null) {
                throw new RuntimeException("Respuesta nula de Ollama");
            }

            // Extraer el campo "response" del JSON de Ollama
            JsonNode responseNode = objectMapper.readTree(response);
            String generatedText = responseNode.get("response").asText();

            log.debug("Respuesta recibida: {} caracteres", generatedText.length());

            // Intentar limpiar y extraer JSON válido
            return extraerJSON(generatedText);

        } catch (WebClientResponseException e) {
            log.error("Error HTTP de Ollama: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("Error HTTP de Ollama: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Error llamando a Ollama: {}", e.getMessage(), e);
            throw new RuntimeException("Error en comunicación con Ollama: " + e.getMessage(), e);
        }
    }

    /**
     * Limpia la transcripción si está en formato WEBVTT.
     * Extrae únicamente el texto de diálogo, eliminando timestamps, IDs y metadatos.
     *
     * @param transcripcion El texto original (puede ser WEBVTT o texto plano)
     * @return El texto limpio con solo el contenido del diálogo
     */
    private String limpiarTranscripcionVTT(String transcripcion) {
        if (transcripcion == null || transcripcion.isBlank()) {
            return transcripcion;
        }

        String textoTrimmed = transcripcion.trim();

        // Verificar si es formato WEBVTT
        if (!textoTrimmed.startsWith("WEBVTT")) {
            log.debug("La transcripción no está en formato WEBVTT, se usa tal cual");
            return transcripcion;
        }

        log.info("Detectado formato WEBVTT, iniciando limpieza...");

        StringBuilder textoLimpio = new StringBuilder();
        String[] lineas = transcripcion.split("\\r?\\n");

        int lineasProcesadas = 0;
        int lineasTexto = 0;

        for (String linea : lineas) {
            String lineaTrimmed = linea.trim();

            // Ignorar líneas vacías
            if (lineaTrimmed.isEmpty()) {
                continue;
            }

            // Ignorar header WEBVTT
            if (lineaTrimmed.startsWith("WEBVTT")) {
                continue;
            }

            // Ignorar timestamps (formato: 00:00:00.000 --> 00:00:00.000)
            if (lineaTrimmed.contains("-->")) {
                continue;
            }

            // Ignorar IDs de cue (UUID con guiones o números)
            // Formato: 2f5974e8-6546-41a8-a727-e7cfbc204bdc-0
            if (lineaTrimmed.matches("^[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12}-\\d+$")) {
                continue;
            }

            // Si llegamos aquí, es texto de diálogo
            textoLimpio.append(lineaTrimmed).append(" ");
            lineasTexto++;
            lineasProcesadas++;
        }

        String resultado = textoLimpio.toString().trim();

        log.info("WEBVTT limpiado: {} líneas procesadas, {} líneas de texto extraídas, {} caracteres finales",
                lineasProcesadas, lineasTexto, resultado.length());

        return resultado;
    }

    /**
     * Extrae el JSON válido de la respuesta de Ollama.
     * Ollama a veces devuelve texto adicional antes o después del JSON.
     */
    private String extraerJSON(String texto) {
        try {
            // Buscar inicio y fin de JSON
            int inicioJSON = texto.indexOf("{");
            int finJSON = texto.lastIndexOf("}");

            if (inicioJSON >= 0 && finJSON > inicioJSON) {
                String jsonExtraido = texto.substring(inicioJSON, finJSON + 1);

                // Validar que sea JSON válido
                objectMapper.readTree(jsonExtraido);

                return jsonExtraido;
            }

            // Si no se encontró JSON, devolver texto original
            log.warn("No se pudo extraer JSON válido, devolviendo texto completo");
            return texto;

        } catch (Exception e) {
            log.warn("Error extrayendo JSON: {}", e.getMessage());
            return texto;
        }
    }
}
