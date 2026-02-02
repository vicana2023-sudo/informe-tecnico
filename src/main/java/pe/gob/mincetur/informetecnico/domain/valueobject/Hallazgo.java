package pe.gob.mincetur.informetecnico.domain.valueobject;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Value;

/**
 * Value Object que representa un hallazgo encontrado en el análisis.
 */
@Value
@Builder
@AllArgsConstructor
public class Hallazgo {
    String descripcion;
    NivelCerteza certeza;
    String categoria; // ej: "técnico", "administrativo", "legal"
    String fuente; // ej: "transcripción línea 45", "imagen 2"

    public void validate() {
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripción del hallazgo no puede estar vacía");
        }
        if (certeza == null) {
            throw new IllegalArgumentException("El nivel de certeza es obligatorio");
        }
    }
}
