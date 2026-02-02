package pe.gob.mincetur.informetecnico.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO para representar un acuerdo/compromiso en las respuestas.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AcuerdoDto {
    private String descripcion;
    private String responsable;
    private LocalDate fechaCompromiso;
    private String certeza; // "ALTA", "MEDIA", "BAJA"
    private String estado;
}
