package pe.gob.mincetur.informetecnico.domain.valueobject;

import lombok.Value;

import java.io.Serializable;
import java.util.UUID;

/**
 * Value Object que representa el identificador único de una Reunión.
 * Inmutable y con validación.
 */
@Value
public class ReunionId implements Serializable {
    String value;

    private ReunionId(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("ReunionId no puede ser nulo o vacío");
        }
        this.value = value;
    }

    public static ReunionId of(String value) {
        return new ReunionId(value);
    }

    public static ReunionId generate() {
        return new ReunionId(UUID.randomUUID().toString());
    }

    @Override
    public String toString() {
        return value;
    }
}
