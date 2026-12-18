package Excepciones;

/**
 * Excepción que indica que una línea del fichero de texto de pacientes
 * no tiene el formato esperado.
 */
public class FormatoFicheroException extends Exception {

    private static final long serialVersionUID = 1L;

    private final int numLinea;

    /**
     * Crea la excepción indicando la línea errónea y el motivo.
     *
     * @param numLinea número de línea del fichero (empezando en 1)
     * @param motivo   descripción del error encontrado
     */
    public FormatoFicheroException(int numLinea, String motivo) {
        super("Línea " + numLinea + " con formato incorrecto: " + motivo);
        this.numLinea = numLinea;
    }

    /**
     * Devuelve el número de la línea errónea.
     *
     * @return número de línea (empezando en 1)
     */
    public int getNumLinea() {
        return numLinea;
    }
}
