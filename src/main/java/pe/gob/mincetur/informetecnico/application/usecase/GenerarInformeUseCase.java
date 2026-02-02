package pe.gob.mincetur.informetecnico.application.usecase;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pe.gob.mincetur.informetecnico.domain.model.Informe;
import pe.gob.mincetur.informetecnico.domain.valueobject.Acuerdo;
import pe.gob.mincetur.informetecnico.domain.valueobject.Hallazgo;
import pe.gob.mincetur.informetecnico.domain.valueobject.NivelCerteza;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Caso de uso: Generar informe técnico formal a partir del análisis de IA.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GenerarInformeUseCase {

    private final ObjectMapper objectMapper;

    /**
     * Genera un informe técnico estructurado.
     *
     * @param analisisRaw La respuesta raw de Ollama
     * @param tituloReunion El título de la reunión
     * @param fecha La fecha de la reunión
     * @return El informe generado
     */
    public Informe ejecutar(String analisisRaw, String tituloReunion, String fecha) {
        log.info("Generando informe para reunión: {}", tituloReunion);

        try {
            Informe informe = parsearAnalisisIA(analisisRaw);

            // Enriquecer el informe con formato profesional
            String contenidoFormateado = generarContenidoFormal(informe, tituloReunion, fecha);
            informe.setContenido(contenidoFormateado);
            informe.marcarComoGenerado();

            log.info("Informe generado exitosamente con {} hallazgos y {} acuerdos",
                    informe.getHallazgos().size(), informe.getAcuerdos().size());

            return informe;

        } catch (Exception e) {
            log.error("Error generando informe: {}", e.getMessage(), e);
            throw new RuntimeException("Error al generar informe: " + e.getMessage(), e);
        }
    }

    /**
     * Parsea la respuesta JSON de Ollama.
     */
    private Informe parsearAnalisisIA(String analisisRaw) {
        try {
            // Intentar parsear como JSON
            JsonNode root = objectMapper.readTree(analisisRaw);

            Informe informe = Informe.builder()
                .hallazgos(new ArrayList<>())
                .acuerdos(new ArrayList<>())
                .compromisos(new ArrayList<>())
                .recomendaciones(new ArrayList<>())
                .build();

            // Extraer hallazgos
            if (root.has("hallazgos")) {
                root.get("hallazgos").forEach(node -> {
                    Hallazgo hallazgo = Hallazgo.builder()
                        .descripcion(node.get("descripcion").asText())
                        .certeza(NivelCerteza.valueOf(node.get("certeza").asText("MEDIA")))
                        .categoria(node.has("categoria") ? node.get("categoria").asText() : "General")
                        .fuente(node.has("fuente") ? node.get("fuente").asText() : "Análisis IA")
                        .build();
                    informe.agregarHallazgo(hallazgo);
                });
            }

            // Extraer acuerdos
            if (root.has("acuerdos")) {
                root.get("acuerdos").forEach(node -> {
                    Acuerdo acuerdo = Acuerdo.builder()
                        .descripcion(node.get("descripcion").asText())
                        .responsable(node.has("responsable") ? node.get("responsable").asText() : null)
                        .fechaCompromiso(node.has("fechaCompromiso") ?
                            LocalDate.parse(node.get("fechaCompromiso").asText()) : null)
                        .certeza(NivelCerteza.valueOf(node.get("certeza").asText("MEDIA")))
                        .estado(node.has("estado") ? node.get("estado").asText() : "pendiente")
                        .build();
                    informe.agregarAcuerdo(acuerdo);
                });
            }

            // Extraer compromisos
            if (root.has("compromisos")) {
                root.get("compromisos").forEach(node ->
                    informe.getCompromisos().add(node.asText())
                );
            }

            // Extraer conclusión
            if (root.has("conclusion")) {
                informe.setConclusion(root.get("conclusion").asText());
            }

            // Extraer recomendaciones
            if (root.has("recomendaciones")) {
                root.get("recomendaciones").forEach(node ->
                    informe.getRecomendaciones().add(node.asText())
                );
            }

            return informe;

        } catch (Exception e) {
            log.warn("No se pudo parsear como JSON, generando informe básico: {}", e.getMessage());
            return generarInformeBasico(analisisRaw);
        }
    }

    /**
     * Genera un informe básico si no se pudo parsear el JSON.
     */
    private Informe generarInformeBasico(String analisisRaw) {
        Informe informe = Informe.builder()
            .hallazgos(new ArrayList<>())
            .acuerdos(new ArrayList<>())
            .compromisos(new ArrayList<>())
            .recomendaciones(new ArrayList<>())
            .build();

        // Crear un hallazgo genérico con el análisis raw
        Hallazgo hallazgo = Hallazgo.builder()
            .descripcion("Análisis generado por IA")
            .certeza(NivelCerteza.BAJA)
            .categoria("General")
            .fuente("Ollama")
            .build();

        informe.agregarHallazgo(hallazgo);
        informe.setConclusion(analisisRaw);

        return informe;
    }

    /**
     * Genera contenido formal del informe.
     */
    private String generarContenidoFormal(Informe informe, String titulo, String fecha) {
        StringBuilder sb = new StringBuilder();

        sb.append("═══════════════════════════════════════════════════════\n");
        sb.append("           INFORME TÉCNICO DE REUNIÓN\n");
        sb.append("═══════════════════════════════════════════════════════\n\n");

        sb.append("Título: ").append(titulo).append("\n");
        sb.append("Fecha: ").append(fecha).append("\n");
        sb.append("Fecha de generación: ").append(informe.getFechaGeneracion()).append("\n\n");

        sb.append("───────────────────────────────────────────────────────\n");
        sb.append("1. HALLAZGOS IDENTIFICADOS\n");
        sb.append("───────────────────────────────────────────────────────\n\n");

        if (informe.getHallazgos() != null && !informe.getHallazgos().isEmpty()) {
            int i = 1;
            for (Hallazgo h : informe.getHallazgos()) {
                sb.append(i++).append(". ").append(h.getDescripcion()).append("\n");
                sb.append("   Certeza: ").append(h.getCerteza()).append("\n");
                sb.append("   Categoría: ").append(h.getCategoria()).append("\n");
                sb.append("   Fuente: ").append(h.getFuente()).append("\n\n");
            }
        } else {
            sb.append("No se identificaron hallazgos específicos.\n\n");
        }

        sb.append("───────────────────────────────────────────────────────\n");
        sb.append("2. ACUERDOS Y COMPROMISOS\n");
        sb.append("───────────────────────────────────────────────────────\n\n");

        if (informe.getAcuerdos() != null && !informe.getAcuerdos().isEmpty()) {
            int i = 1;
            for (Acuerdo a : informe.getAcuerdos()) {
                sb.append(i++).append(". ").append(a.getDescripcion()).append("\n");
                if (a.tieneResponsable()) {
                    sb.append("   Responsable: ").append(a.getResponsable()).append("\n");
                }
                if (a.tieneFechaCompromiso()) {
                    sb.append("   Fecha compromiso: ").append(a.getFechaCompromiso()).append("\n");
                }
                sb.append("   Certeza: ").append(a.getCerteza()).append("\n");
                sb.append("   Estado: ").append(a.getEstado()).append("\n\n");
            }
        } else {
            sb.append("No se identificaron acuerdos explícitos.\n\n");
        }

        if (informe.getConclusion() != null && !informe.getConclusion().isBlank()) {
            sb.append("───────────────────────────────────────────────────────\n");
            sb.append("3. CONCLUSIÓN\n");
            sb.append("───────────────────────────────────────────────────────\n\n");
            sb.append(informe.getConclusion()).append("\n\n");
        }

        if (informe.getRecomendaciones() != null && !informe.getRecomendaciones().isEmpty()) {
            sb.append("───────────────────────────────────────────────────────\n");
            sb.append("4. RECOMENDACIONES\n");
            sb.append("───────────────────────────────────────────────────────\n\n");
            int i = 1;
            for (String rec : informe.getRecomendaciones()) {
                sb.append(i++).append(". ").append(rec).append("\n");
            }
        }

        sb.append("\n═══════════════════════════════════════════════════════\n");
        sb.append("            FIN DEL INFORME\n");
        sb.append("═══════════════════════════════════════════════════════\n");

        return sb.toString();
    }
}
