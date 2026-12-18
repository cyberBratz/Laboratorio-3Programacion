package Excepciones;

/**
 * Excepción que indica que no caben más pacientes en la sala de espera.
 */
public class SalaLlenaException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepción de sala llena.
     */
    public SalaLlenaException() {
        super("La sala de espera ya tiene sus 30 plazas ocupadas.");
    }
}
