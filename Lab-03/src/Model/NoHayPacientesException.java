package Model;

/**
 * Excepcion que indica que una consulta no encontro pacientes de esa especialidad.
 */
public class NoHayPacientesException extends Exception {
    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepcion para una consulta sin resultados.
     *
     * @param especialidad especialidad consultada
     */
    public NoHayPacientesException(String especialidad) {
        super("No hay pacientes de la especialidad " + especialidad + ".");
    }
}
