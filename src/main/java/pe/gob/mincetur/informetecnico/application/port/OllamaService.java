package pe.gob.mincetur.informetecnico.application.port;

import pe.gob.mincetur.informetecnico.domain.model.AnalisisIA;

import java.util.List;

/**
 * Puerto (Interface) para el servicio de análisis con Ollama.
 * Define las operaciones de análisis de IA sin conocer la implementación HTTP.
 */
public interface OllamaService {

    /**
     * Analiza el contenido de una reunión (transcripción + imágenes) usando Ollama.
     *
     * @param transcripcion El texto de la transcripción
     * @param imagenesBase64 Lista de imágenes en formato base64
     * @return El análisis generado por la IA
     */
    AnalisisIA analizarReunion(String transcripcion, List<String> imagenesBase64);

    /**
     * Genera un prompt estructurado para enviar a Ollama.
     *
     * @param transcripcion El texto de la transcripción
     * @param contextoImagenes Descripción del contexto de las imágenes
     * @return El prompt formateado
     */
    String generarPrompt(String transcripcion, String contextoImagenes);

    /**
     * Verifica si el servicio Ollama está disponible.
     *
     * @return true si está disponible, false en caso contrario
     */
    boolean verificarDisponibilidad();
}
