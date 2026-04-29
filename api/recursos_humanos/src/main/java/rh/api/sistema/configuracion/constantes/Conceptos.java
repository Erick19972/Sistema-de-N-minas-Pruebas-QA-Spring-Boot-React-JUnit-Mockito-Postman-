package rh.api.sistema.configuracion.constantes;

public enum Conceptos {
    SUELDO          ("01", 1L),
    INASISTENCIA    ("58", 368L)
    ;

    private final String clave;
    private final Long id;

    // Constructor del enum
    Conceptos(String clave, Long id) {
        this.clave = clave;
        this.id = id;
    }

    // Getters
    public String getClave() {
        return clave;
    }

    public Long getId() {
        return id;
    }

    // Búsqueda por clave
    public static Conceptos fromClave(String clave) {
        for (Conceptos c : values()) {
            if (c.getClave().equals(clave)) {
                return c;
            }
        }
        throw new IllegalArgumentException("Clave no válida: " + clave);
    }

    // Búsqueda por id
    public static Conceptos fromId(Long id) {
        for (Conceptos c : values()) {
            if (c.getId() == id) {
                return c;
            }
        }
        throw new IllegalArgumentException("Id no válido: " + id);
    }
}
