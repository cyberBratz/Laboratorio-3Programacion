package Model;

/**
 * Paciente de la especialidad de cardiologia.
 */
public class Cardiologia extends Pacientes {
    private static final long serialVersionUID = 1L;
    private static final double PUNTOS_POR_CADA_CINCO_MINUTOS = 0.1;

    private final int minutosPrimerSintoma;

    /**
     * Crea un paciente de cardiologia.
     *
     * @param nombre nombre del paciente
     * @param edad edad en años
     * @param alergia indica si tiene alergias
     * @param minutosPrimerSintoma minutos desde el inicio de los sintomas
     */
    public Cardiologia(String nombre, int edad, boolean alergia, int minutosPrimerSintoma) {
        super(nombre, edad, alergia);
        if (minutosPrimerSintoma < 0) {
            throw new IllegalArgumentException("Los minutos no pueden ser negativos.");
        }
        this.minutosPrimerSintoma = minutosPrimerSintoma;
    }

    private Cardiologia(Cardiologia original) {
        super(original);
        this.minutosPrimerSintoma = original.minutosPrimerSintoma;
    }

    @Override
    public Pacientes copia() {
        return new Cardiologia(this);
    }

    /**
     * Devuelve los minutos desde el inicio de los sintomas.
     *
     * @return minutos transcurridos
     */
    public int getMinutosPrimerSintoma() {
        return minutosPrimerSintoma;
    }

    @Override
    public double calcularGrauUrgencia() {
        double puntosExtra = (minutosPrimerSintoma / 5) * PUNTOS_POR_CADA_CINCO_MINUTOS;
        return limitarGrauUrgencia(
                getEdad() / 20.0 + puntosExtra + getIncrementoUrgencia());
    }

    @Override
    public String getEspecialidad() {
        return "Cardiologia";
    }

    @Override
    public String toString() {
        return super.toString()
                + "\nMinutos desde el inicio de los sintomas: " + minutosPrimerSintoma;
    }
}
