package pe.gob.mincetur.informetecnico.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO para responder con los datos de una reunión.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReunionResponse {
    private String id;
    private String titulo;
    private LocalDateTime fechaReunion;
    private List<String> participantes;
    private String estado;
    private Integer cantidadImagenes;
    private Boolean tieneTranscripcion;
    private Boolean tieneAnalisis;
    private Boolean tieneInforme;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
}
