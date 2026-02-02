package pe.gob.mincetur.informetecnico.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pe.gob.mincetur.informetecnico.domain.valueobject.ReunionId;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Agregado raíz del dominio - Reunión Técnica.
 * Contiene toda la información relacionada con una reunión:
 * imágenes, transcripción, análisis IA e informe generado.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Reunion {
    private ReunionId id;
    private String titulo;
    private LocalDateTime fechaReunion;
    private List<String> participantes;
    private String estado; // "CARGADA", "EN_PROCESO", "ANALIZADA", "COMPLETADA", "ERROR"

    private List<Imagen> imagenes;
    private Transcripcion transcripcion;
    private AnalisisIA analisisIA;
    private Informe informe;

    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    public void validate() {
        if (id == null) {
            throw new IllegalArgumentException("El ID de la reunión es obligatorio");
        }
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("El título de la reunión es obligatorio");
        }
    }

    public void inicializarListas() {
        if (imagenes == null) {
            imagenes = new ArrayList<>();
        }
        if (participantes == null) {
            participantes = new ArrayList<>();
        }
    }

    public void agregarImagen(Imagen imagen) {
        inicializarListas();
        imagen.validate();
        this.imagenes.add(imagen);
    }

    public void establecerTranscripcion(Transcripcion transcripcion) {
        transcripcion.validate();
        transcripcion.calcularEstadisticas();
        this.transcripcion = transcripcion;
    }

    public void establecerAnalisisIA(AnalisisIA analisis) {
        analisis.validate();
        this.analisisIA = analisis;
        if (analisis.fueExitoso()) {
            this.estado = "ANALIZADA";
        } else {
            this.estado = "ERROR";
        }
        this.fechaActualizacion = LocalDateTime.now();
    }

    public void establecerInforme(Informe informe) {
        informe.validate();
        this.informe = informe;
        this.estado = "COMPLETADA";
        this.fechaActualizacion = LocalDateTime.now();
    }

    public boolean puedeSerAnalizada() {
        return transcripcion != null && transcripcion.esValida() &&
               imagenes != null && !imagenes.isEmpty() &&
               imagenes.stream().allMatch(Imagen::esValida);
    }

    public boolean estaCompleta() {
        return "COMPLETADA".equals(estado) && informe != null && informe.esCompleto();
    }

    public void marcarComoEnProceso() {
        this.estado = "EN_PROCESO";
        this.fechaActualizacion = LocalDateTime.now();
    }

    public void marcarComoError(String mensaje) {
        this.estado = "ERROR";
        this.fechaActualizacion = LocalDateTime.now();
        if (this.analisisIA != null) {
            this.analisisIA.marcarComoFallido(mensaje);
        }
    }

    public int contarImagenes() {
        return imagenes != null ? imagenes.size() : 0;
    }

    public static Reunion crear(String titulo, LocalDateTime fechaReunion, List<String> participantes) {
        Reunion reunion = new Reunion();
        reunion.setId(ReunionId.generate());
        reunion.setTitulo(titulo);
        reunion.setFechaReunion(fechaReunion);
        reunion.setParticipantes(participantes != null ? participantes : new ArrayList<>());
        reunion.setEstado("CARGADA");
        reunion.setFechaCreacion(LocalDateTime.now());
        reunion.setFechaActualizacion(LocalDateTime.now());
        reunion.inicializarListas();
        return reunion;
    }
}
