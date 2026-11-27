package Model;

/**
 * Paciente de la especialidad de ginecologia.
 */
public class Ginecologia extends Pacientes {
    private static final long serialVersionUID = 1L;
    private static final double PUNTOS_PRIMER_HIJO = 0.3;
    private static final double PUNTOS_DIABETES = 0.5;

    private final boolean primerHijo;
    private final boolean diabetesGestacional;

    /**
     * Crea una paciente de ginecologia.
     *
     * @param nombre nombre de la paciente
     * @param edad edad en años
     * @param alergia indica si tiene alergias
     * @param primerHijo indica si es su primer hijo
     * @param diabetesGestacional indica si tiene diabetes gestacional
     */
    public Ginecologia(String nombre, int edad, boolean alergia,
                       boolean primerHijo, boolean diabetesGestacional) {
        super(nombre, edad, alergia);
        this.primerHijo = primerHijo;
        this.diabetesGestacional = diabetesGestacional;
    }

    private Ginecologia(Ginecologia original) {
        super(original);
        this.primerHijo = original.primerHijo;
        this.diabetesGestacional = original.diabetesGestacional;
    }

    @Override
    public Pacientes copia() {
        return new Ginecologia(this);
    }

    /**
     * Indica si es el primer hijo.
     *
     * @return true si es el primer hijo
     */
    public boolean isPrimerHijo() {
        return primerHijo;
    }

    /**
     * Indica si hay diabetes gestacional.
     *
     * @return true si tiene diabetes gestacional
     */
    public boolean isDiabetesGestacional() {
        return diabetesGestacional;
    }

    @Override
    public double calcularGrauUrgencia() {
        double grado = getEdad() / 20.0;
        if (primerHijo) {
            grado += PUNTOS_PRIMER_HIJO;
        }
        if (diabetesGestacional) {
            grado += PUNTOS_DIABETES;
        }
        return limitarGrauUrgencia(grado + getIncrementoUrgencia());
    }

    @Override
    public String getEspecialidad() {
        return "Ginecologia";
    }

    @Override
    public String toString() {
        return super.toString()
                + "\nPrimer hijo: " + formatBooleano(primerHijo)
                + "\nDiabetes gestacional: " + formatBooleano(diabetesGestacional);
    }
}
