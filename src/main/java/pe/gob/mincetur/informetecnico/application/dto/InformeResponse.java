package pe.gob.mincetur.informetecnico.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO para responder con el informe completo generado.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InformeResponse {
    private String contenido;
    private List<HallazgoDto> hallazgos;
    private List<AcuerdoDto> acuerdos;
    private List<String> compromisos;
    private LocalDateTime fechaGeneracion;
    private String conclusion;
    private List<String> recomendaciones;
}
