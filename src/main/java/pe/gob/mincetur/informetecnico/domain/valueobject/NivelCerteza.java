package pe.gob.mincetur.informetecnico.domain.valueobject;

/**
 * Nivel de certeza de la información analizada por la IA.
 * Define qué tan confiable es un dato extraído.
 */
public enum NivelCerteza {
    /**
     * Información explícita en la transcripción textual
     */
    ALTA("Dato explícito en transcripción"),

    /**
     * Inferencia basada en imagen + texto
     */
    MEDIA("Inferencia con contexto imagen/texto"),

    /**
     * Inferencia contextual o supuesta
     */
    BAJA("Inferencia contextual");

    private final String descripcion;

    NivelCerteza(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
