 package Excepciones;

/**
 * Excepcion que indica que no caben mas pacientes en la sala de espera.
 */
public class SalaLlenaException extends Exception {
    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepcion de sala llena.
     */
    public SalaLlenaException() {
        super("La sala de espera ya tiene sus 30 plazas ocupadas.");
    }
} 
