package Model;

/**
 * Paciente de cardiología.
 */
public class Cardiologia extends Pacientes {

    private static final long serialVersionUID = 1L;

    /** Puntos extra por cada tramo completo de 5 minutos. */
    private static final double PUNTOS_EXTRA = 0.1;
    private static final int MINUTOS_POR_TRAMO = 5;

    private final int minutosPrimerSintoma;

    /**
     * Crea un paciente de cardiología.
     *
     * @param nombre               nombre del paciente
     * @param edad                 edad en años
     * @param alergia              true si tiene alergia a algún medicamento
     * @param minutosPrimerSintoma minutos desde el inicio de los síntomas (no negativo)
     * @throws IllegalArgumentException si los minutos son negativos
     */
    public Cardiologia(String nombre, int edad, boolean alergia, int minutosPrimerSintoma) {
        super(nombre, edad, alergia);
        if (minutosPrimerSintoma < 0) {
            throw new IllegalArgumentException("Los minutos no pueden ser negativos.");
        }
        this.minutosPrimerSintoma = minutosPrimerSintoma;
    }

    /**
     * Grado de urgencia + 0.1 por cada 5 minutos completos desde el inicio
     * @return grado de urgencia calculado
     */
    @Override
    public double calcularGrauUrgencia() {
        return super.calcularGrauUrgencia() + (minutosPrimerSintoma / MINUTOS_POR_TRAMO) * PUNTOS_EXTRA;
    }

    /** @return minutos desde el inicio de los síntomas */
    public int getMinutosPrimerSintomas() {
        return minutosPrimerSintoma;
    }

    @Override
    public String getEspecialitat() {
        return "Cardiologia";
    }

    @Override
    public String toString() {
        return super.toString() + "\n\t Especialidad: " + getEspecialitat()
                + "\n\t Minutos desde el primer síntoma: " + getMinutosPrimerSintomas();
    }
}
