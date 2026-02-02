package pe.gob.mincetur.informetecnico.domain.valueobject;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;

/**
 * Value Object que representa un acuerdo o compromiso alcanzado en la reunión.
 */
@Value
@Builder
@AllArgsConstructor
public class Acuerdo {
    String descripcion;
    String responsable;
    LocalDate fechaCompromiso;
    NivelCerteza certeza;
    String estado; // ej: "pendiente", "en_progreso", "completado"

    public void validate() {
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripción del acuerdo no puede estar vacía");
        }
        if (certeza == null) {
            throw new IllegalArgumentException("El nivel de certeza es obligatorio");
        }
    }

    public boolean tieneResponsable() {
        return responsable != null && !responsable.isBlank();
    }

    public boolean tieneFechaCompromiso() {
        return fechaCompromiso != null;
    }
}
