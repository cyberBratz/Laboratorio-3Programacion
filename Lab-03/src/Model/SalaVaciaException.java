package Model;

/**
 * Excepcion que indica que una operacion requiere pacientes y la sala esta vacia.
 */
public class SalaVaciaException extends Exception {
    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepcion de sala vacia.
     */
    public SalaVaciaException() {
        super("No hay pacientes en la sala de espera.");
    }
}
