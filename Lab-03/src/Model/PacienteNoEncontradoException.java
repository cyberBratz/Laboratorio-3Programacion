package Model;

/**
 * Excepcion que indica que no existe un paciente con el identificador solicitado.
 */
public class PacienteNoEncontradoException extends Exception {
    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepcion para un identificador inexistente.
     *
     * @param id identificador buscado
     */
    public PacienteNoEncontradoException(int id) {
        super("No hay ningun paciente con el identificador " + id + ".");
    }
}
