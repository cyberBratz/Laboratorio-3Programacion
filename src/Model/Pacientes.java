package Model;

import java.io.Serializable;

/**
 * Paciente que espera en la sala de urgencias. Clase base de las cuatro
 * especialidades (Ginecología, Cardiología, Traumatología y Altres).
 */
public abstract class Pacientes implements Serializable, Cloneable {

    private static final long serialVersionUID = 1L;

    /** Para calcular el grado de urgencia base. */
    private static final double DIVISOR_EDAD = 20.0;

    /** Siguiente identificador libre. */
    private static int contadorId = 1;

    private final int id;
    private final String nombre;
    private final int edad;
    private final boolean alergia;
    /** Grado de urgencia actual (0 si no se ha asignado). */
    protected double gradoUrgencia;
    private boolean urgenciaAsignada;

    /**
     * Crea un paciente y le asigna un identificador nuevo.
     *
     * @param nombre  nombre completo (no puede estar vacío)
     * @param edad    edad en años (no puede ser negativa)
     * @param alergia true si tiene alergia a algún medicamento
     * @throws IllegalArgumentException si el nombre está vacío o la edad es negativa
     */
    public Pacientes(String nombre, int edad, boolean alergia) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío.");
        }
        if (edad < 0) {
            throw new IllegalArgumentException("La edad no puede ser negativa.");
        }
        this.nombre = nombre.trim();
        this.edad = edad;
        this.alergia = alergia;
        this.id = contadorId++;
        this.gradoUrgencia = 0;
        this.urgenciaAsignada = false;
    }

    /**
     * Crea y devuelve una copia del paciente con los mismos valores
     * @return nueva instancia con los mismos datos
     */
    public Pacientes copia() {
        try {
            return (Pacientes) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e); // no puede ocurrir: implementamos Cloneable
        }
    }

    /**
     * Calcula el grado de urgencia 
     * @return grado de urgencia calculado 
     */
    public double calcularGrauUrgencia() {
        return edad / DIVISOR_EDAD;
    }

    /**
     * Asigna el grado de urgencia calculado (momento del triaje).
     */
    public void asignarGradoUrgencia() {
        this.gradoUrgencia = calcularGrauUrgencia();
        this.urgenciaAsignada = true;
    }

    /**
     * Suma puntos al grado de urgencia actual.
     *
     * @param puntos puntos a sumar
     */
    public void incrementarUrgencia(double puntos) {
        this.gradoUrgencia += puntos;
    }

    /**
     * Devuelve el nombre de la especialidad del paciente.
     *
     * @return nombre de la especialidad
     */
    public abstract String getEspecialitat();

    /**
     * Actualiza el contador de identificadores para que el siguiente paciente
     * creado no repita un identificador ya existente.
     *
     * @param idMaximo mayor identificador existente
     */
    public static void actualizarContador(int idMaximo) {
        if (idMaximo >= contadorId) {
            contadorId = idMaximo + 1;
        }
    }

    /** @return identificador del paciente */
    public int getId() {
        return id;
    }

    /** @return nombre del paciente */
    public String getNom() {
        return nombre;
    }

    /** @return edad del paciente */
    public int getEdad() {
        return edad;
    }

    /** @return true si tiene alergia a algún medicamento */
    public boolean getAlergia() {
        return alergia;
    }

    /** @return grado de urgencia actual */
    public double getGrauUrgencia() {
        return gradoUrgencia;
    }

    /** @return true si ya se le ha asignado el grado de urgencia */
    public boolean isUrgenciaAsignada() {
        return urgenciaAsignada;
    }

    /**
     * Convierte un booleano a texto.
     *
     * @param valor valor a convertir
     * @return "Sí" o "No"
     */
    protected String formatBooleano(boolean valor) {
        return valor ? "Sí" : "No";
    }

    /**
     * Texto con los datos de los pacientes.
     *
     * @return datos del paciente
     */
    @Override
    public String toString() {
        String urgencia = urgenciaAsignada ? String.format("%.2f", gradoUrgencia) : "pendiente de asignar";
        return "Id: " + getId()
                + "\n\t Nombre: " + getNom()
                + "\n\t Edad: " + getEdad()
                + "\n\t Grado de urgencia: " + urgencia
                + "\n\t Tiene alguna alergia? : " + formatBooleano(getAlergia());
    }
}
