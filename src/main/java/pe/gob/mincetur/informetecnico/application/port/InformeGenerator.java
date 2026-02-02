package pe.gob.mincetur.informetecnico.application.port;

import pe.gob.mincetur.informetecnico.domain.model.Informe;

/**
 * Puerto (Interface) para el servicio generador de informes.
 * Define las operaciones de generación de informes formales.
 */
public interface InformeGenerator {

    /**
     * Genera un informe técnico formal a partir del análisis de IA.
     *
     * @param analisisRaw La respuesta raw de Ollama
     * @param tituloReunion El título de la reunión
     * @param fecha La fecha de la reunión
     * @return El informe generado y estructurado
     */
    Informe generarInforme(String analisisRaw, String tituloReunion, String fecha);

    /**
     * Parsea la respuesta JSON de Ollama a un objeto estructurado.
     *
     * @param respuestaJson La respuesta en formato JSON
     * @return El informe parseado
     */
    Informe parsearRespuestaOllama(String respuestaJson);
}
