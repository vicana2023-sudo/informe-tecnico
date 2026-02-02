package pe.gob.mincetur.informetecnico.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pe.gob.mincetur.informetecnico.domain.valueobject.Acuerdo;
import pe.gob.mincetur.informetecnico.domain.valueobject.Hallazgo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad de dominio que representa el informe técnico generado.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Informe {
    private String contenido;
    private List<Hallazgo> hallazgos;
    private List<Acuerdo> acuerdos;
    private List<String> compromisos;
    private LocalDateTime fechaGeneracion;
    private String conclusion;
    private List<String> recomendaciones;

    public void validate() {
        if (contenido == null || contenido.isBlank()) {
            throw new IllegalArgumentException("El contenido del informe no puede estar vacío");
        }
    }

    public void inicializarListas() {
        if (hallazgos == null) {
            hallazgos = new ArrayList<>();
        }
        if (acuerdos == null) {
            acuerdos = new ArrayList<>();
        }
        if (compromisos == null) {
            compromisos = new ArrayList<>();
        }
        if (recomendaciones == null) {
            recomendaciones = new ArrayList<>();
        }
    }

    public void agregarHallazgo(Hallazgo hallazgo) {
        inicializarListas();
        hallazgo.validate();
        this.hallazgos.add(hallazgo);
    }

    public void agregarAcuerdo(Acuerdo acuerdo) {
        inicializarListas();
        acuerdo.validate();
        this.acuerdos.add(acuerdo);
    }

    public int contarHallazgosPorCerteza(pe.gob.mincetur.informetecnico.domain.valueobject.NivelCerteza certeza) {
        if (hallazgos == null) {
            return 0;
        }
        return (int) hallazgos.stream()
                .filter(h -> h.getCerteza() == certeza)
                .count();
    }

    public boolean esCompleto() {
        return contenido != null && !contenido.isBlank() &&
               fechaGeneracion != null;
    }

    public void marcarComoGenerado() {
        this.fechaGeneracion = LocalDateTime.now();
    }
}
