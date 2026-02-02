package pe.gob.mincetur.informetecnico.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entidad de dominio que representa el análisis realizado por la IA (Ollama).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalisisIA {
    private String promptEnviado;
    private String respuestaRaw;
    private String modelo;
    private LocalDateTime fechaAnalisis;
    private Integer tokensUtilizados;
    private Long tiempoProcesamientoMs;
    private Boolean exitoso;
    private String errorMensaje;

    public void validate() {
        if (promptEnviado == null || promptEnviado.isBlank()) {
            throw new IllegalArgumentException("El prompt enviado no puede estar vacío");
        }
        if (modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException("El modelo de IA utilizado debe especificarse");
        }
    }

    public boolean fueExitoso() {
        return Boolean.TRUE.equals(exitoso) && respuestaRaw != null && !respuestaRaw.isBlank();
    }

    public void marcarComoExitoso() {
        this.exitoso = true;
        this.fechaAnalisis = LocalDateTime.now();
    }

    public void marcarComoFallido(String mensaje) {
        this.exitoso = false;
        this.errorMensaje = mensaje;
        this.fechaAnalisis = LocalDateTime.now();
    }
}
