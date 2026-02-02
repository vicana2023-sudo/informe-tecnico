package pe.gob.mincetur.informetecnico.application.usecase;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pe.gob.mincetur.informetecnico.application.port.ReunionRepository;
import pe.gob.mincetur.informetecnico.domain.model.Reunion;
import pe.gob.mincetur.informetecnico.domain.valueobject.ReunionId;

import java.util.List;

/**
 * Caso de uso: Consultar información de reuniones.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ConsultarReunionUseCase {

    private final ReunionRepository reunionRepository;

    /**
     * Busca una reunión por su ID.
     *
     * @param id El ID de la reunión
     * @return La reunión encontrada
     * @throws RuntimeException si no se encuentra
     */
    public Reunion buscarPorId(String id) {
        log.info("Consultando reunión con ID: {}", id);

        ReunionId reunionId = ReunionId.of(id);
        return reunionRepository.buscarPorId(reunionId)
            .orElseThrow(() -> new RuntimeException("Reunión no encontrada con ID: " + id));
    }

    /**
     * Lista todas las reuniones.
     *
     * @return Lista de todas las reuniones
     */
    public List<Reunion> listarTodas() {
        log.info("Listando todas las reuniones");
        return reunionRepository.listarTodas();
    }

    /**
     * Lista reuniones filtradas por estado.
     *
     * @param estado El estado a filtrar
     * @return Lista de reuniones con ese estado
     */
    public List<Reunion> listarPorEstado(String estado) {
        log.info("Listando reuniones con estado: {}", estado);
        return reunionRepository.listarPorEstado(estado);
    }
}
