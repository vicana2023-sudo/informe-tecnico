package pe.gob.mincetur.informetecnico.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para representar un hallazgo en las respuestas.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HallazgoDto {
    private String descripcion;
    private String certeza; // "ALTA", "MEDIA", "BAJA"
    private String categoria;
    private String fuente;
}
