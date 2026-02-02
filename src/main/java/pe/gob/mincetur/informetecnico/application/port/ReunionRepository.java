package pe.gob.mincetur.informetecnico.application.port;

import pe.gob.mincetur.informetecnico.domain.model.Reunion;
import pe.gob.mincetur.informetecnico.domain.valueobject.ReunionId;

import java.util.List;
import java.util.Optional;

/**
 * Puerto (Interface) para el repositorio de Reuniones.
 * Define las operaciones de persistencia sin conocer la implementación.
 */
public interface ReunionRepository {

    /**
     * Guarda una nueva reunión o actualiza una existente en Firestore.
     *
     * @param reunion La reunión a guardar
     * @return La reunión guardada con su ID
     */
    Reunion guardar(Reunion reunion);

    /**
     * Busca una reunión por su ID.
     *
     * @param id El ID de la reunión
     * @return Optional con la reunión si existe
     */
    Optional<Reunion> buscarPorId(ReunionId id);

    /**
     * Lista todas las reuniones.
     *
     * @return Lista de todas las reuniones
     */
    List<Reunion> listarTodas();

    /**
     * Lista reuniones por estado.
     *
     * @param estado El estado a filtrar
     * @return Lista de reuniones con ese estado
     */
    List<Reunion> listarPorEstado(String estado);

    /**
     * Elimina una reunión por su ID.
     *
     * @param id El ID de la reunión a eliminar
     * @return true si se eliminó, false si no existía
     */
    boolean eliminar(ReunionId id);

    /**
     * Actualiza solo el estado de una reunión.
     *
     * @param id El ID de la reunión
     * @param nuevoEstado El nuevo estado
     */
    void actualizarEstado(ReunionId id, String nuevoEstado);
}
