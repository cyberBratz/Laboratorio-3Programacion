package Excepciones;

/**
 * Excepción que indica que el usuario ha introducido por teclado un dato
 * no válido (letras donde se esperaba un número, número fuera de rango,
 * texto vacío o con números donde se esperaban letras...).
 */
public class EntradaInvalidaException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepción con un mensaje explicando el problema.
     *
     * @param mensaje descripción del error, pensada para mostrarse al usuario
     */
    public EntradaInvalidaException(String mensaje) {
        super(mensaje);
    }
}
