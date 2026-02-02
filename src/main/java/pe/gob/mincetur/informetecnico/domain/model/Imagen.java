package pe.gob.mincetur.informetecnico.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad de dominio que representa una imagen capturada durante la reunión.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Imagen {
    private String id;
    private String nombre;
    private String base64Data;
    private int orden;
    private String contentType;
    private Long tamanioBytes;

    public void validate() {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la imagen no puede estar vacío");
        }
        if (base64Data == null || base64Data.isBlank()) {
            throw new IllegalArgumentException("Los datos de la imagen no pueden estar vacíos");
        }
    }

    public boolean esValida() {
        return nombre != null && !nombre.isBlank() &&
               base64Data != null && !base64Data.isBlank();
    }
}
