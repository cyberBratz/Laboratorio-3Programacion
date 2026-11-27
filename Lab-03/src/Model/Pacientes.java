package Model;

import java.io.Serializable;
import java.util.Locale;

/**
 * Informacion comun a todos los pacientes de urgencias.
 *
 * @serial La clase y sus subclases se guardan en el fichero serializado de la sala.
 */
public abstract class Pacientes implements Serializable {
    private static final long serialVersionUID = 1L;
    private static int ultimoId = 999;

    private final String nombre;
    private final int edad;
    private final boolean alergia;
    private final int id;
    private double incrementoUrgencia;
    private boolean triado;

    /**
     * Crea un paciente y le asigna un identificador nuevo.
     *
     * @param nombre nombre del paciente
     * @param edad edad en años, no negativa
     * @param alergia indica si tiene alergias a medicamentos
     */
    protected Pacientes(String nombre, int edad, boolean alergia) {
        validarNombreEdad(nombre, edad);
        this.nombre = nombre.trim();
        this.edad = edad;
        this.alergia = alergia;
        this.id = nuevoId();
        this.incrementoUrgencia = 0.0;
        this.triado = false;
    }

    /**
     * Copia los datos comunes manteniendo el identificador y el estado del paciente.
     *
     * @param original paciente que se copia
     */
    protected Pacientes(Pacientes original) {
        this.nombre = original.nombre;
        this.edad = original.edad;
        this.alergia = original.alergia;
        this.id = original.id;
        this.incrementoUrgencia = original.incrementoUrgencia;
        this.triado = original.triado;
    }

    private static void validarNombreEdad(String nombre, int edad) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacio.");
        }
        if (edad < 0) {
            throw new IllegalArgumentException("La edad no puede ser negativa.");
        }
    }

    private static synchronized int nuevoId() {
        if (ultimoId == Integer.MAX_VALUE) {
            throw new IllegalStateException("No se pueden generar mas identificadores.");
        }
        return ++ultimoId;
    }

    static synchronized void actualizarSecuenciaIds(int id) {
        if (id > ultimoId) {
            ultimoId = id;
        }
    }

    /**
     * Crea una copia independiente de los datos del paciente.
     *
     * @return copia con el mismo identificador
     */
    public abstract Pacientes copia();

    /**
     * Calcula la urgencia a partir de la edad, los datos especificos y los incrementos.
     *
     * @return grado de urgencia
     */
    public abstract double calcularGrauUrgencia();

    /**
     * Devuelve la especialidad del paciente.
     *
     * @return nombre de la especialidad
     */
    public abstract String getEspecialidad();

    /**
     * Marca al paciente como atendido por el personal de triaje.
     */
    public void asignarGrauUrgencia() {
        triado = true;
    }

    /**
     * Aumenta la urgencia por el paso del tiempo.
     *
     * @param puntos cantidad no negativa que se suma
     */
    public void incrementarUrgencia(double puntos) {
        if (Double.isNaN(puntos) || Double.isInfinite(puntos) || puntos < 0.0) {
            throw new IllegalArgumentException("El incremento debe ser un numero no negativo.");
        }
        incrementoUrgencia += puntos;
    }

    /**
     * Devuelve el nombre del paciente.
     *
     * @return nombre
     */
    public String getNom() {
        return nombre;
    }

    /**
     * Devuelve la edad del paciente.
     *
     * @return edad
     */
    public int getEdad() {
        return edad;
    }

    /**
     * Indica si el paciente tiene alergias.
     *
     * @return true si tiene alergia
     */
    public boolean getAlergia() {
        return alergia;
    }

    /**
     * Devuelve el identificador estable del paciente.
     *
     * @return identificador
     */
    public int getId() {
        return id;
    }

    /**
     * Devuelve el grado de urgencia calculado.
     *
     * @return grado de urgencia
     */
    public double getGrauUrgencia() {
        return calcularGrauUrgencia();
    }

    /**
     * Indica si el paciente ya ha pasado por triaje.
     *
     * @return true si ya se ha realizado el triaje
     */
    public boolean isTriado() {
        return triado;
    }

    /**
     * Devuelve los puntos acumulados por incremento de urgencia.
     *
     * @return puntos adicionales
     */
    protected double getIncrementoUrgencia() {
        return incrementoUrgencia;
    }

    /**
     * Limita el grado calculado al rango definido para la practica.
     *
     * @param grado grado calculado antes de aplicar el limite
     * @return grado en el rango 0..5
     */
    protected double limitarGrauUrgencia(double grado) {
        return Math.min(5.0, Math.max(0.0, grado));
    }

    /**
     * Formatea un valor booleano para mostrarlo a la persona usuaria.
     *
     * @param valor valor que se quiere mostrar
     * @return "Si" o "No"
     */
    protected String formatBooleano(boolean valor) {
        return valor ? "Si" : "No";
    }

    @Override
    public String toString() {
        return "Id: " + id
                + "\nNombre: " + nombre
                + "\nEdad: " + edad
                + "\nEspecialidad: " + getEspecialidad()
                + "\nGrado de urgencia: " + String.format(Locale.ROOT, "%.2f", getGrauUrgencia())
                + "\nAlergias: " + formatBooleano(alergia)
                + "\nTriaje realizado: " + formatBooleano(triado);
    }
}
