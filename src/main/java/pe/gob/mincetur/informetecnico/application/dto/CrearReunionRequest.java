package pe.gob.mincetur.informetecnico.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO para recibir los datos de una nueva reunión desde el cliente.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrearReunionRequest {

    @NotBlank(message = "El título es obligatorio")
    private String titulo;

    @NotNull(message = "La fecha de la reunión es obligatoria")
    private LocalDateTime fechaReunion;

    private List<String> participantes;
}
