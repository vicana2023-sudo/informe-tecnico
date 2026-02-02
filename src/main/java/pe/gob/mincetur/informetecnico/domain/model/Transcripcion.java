package pe.gob.mincetur.informetecnico.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad de dominio que representa la transcripción textual de la reunión.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Transcripcion {
    private String contenido;
    private String nombreArchivo;
    private Integer numeroLineas;
    private Integer numeroPalabras;

    public void validate() {
        if (contenido == null || contenido.isBlank()) {
            throw new IllegalArgumentException("El contenido de la transcripción no puede estar vacío");
        }
    }

    public void calcularEstadisticas() {
        if (contenido != null) {
            this.numeroLineas = contenido.split("\n").length;
            this.numeroPalabras = contenido.split("\\s+").length;
        }
    }

    public boolean esValida() {
        return contenido != null && !contenido.isBlank();
    }
}
