package Model;

/**
 * Paciente de ginecología (mujeres de parto).
 */
public class Ginecologia extends Pacientes {

    private static final long serialVersionUID = 1L;

    private static final double PUNTS_PRIMER_FILL = 0.3;
    private static final double PUNTS_DIABETIS = 0.5;

    private final boolean primerHijo;
    private final boolean diabetesGestacional;

    /**
     * Crea un paciente de ginecología.
     *
     * @param nombre              nombre del paciente
     * @param edad                edad en años
     * @param alergia             true si tiene alergia a algún medicamento
     * @param primerHijo          true si es el primer hijo
     * @param diabetesGestacional true si tiene diabetes gestacional
     */
    public Ginecologia(String nombre, int edad, boolean alergia,
                       boolean primerHijo, boolean diabetesGestacional) {
        super(nombre, edad, alergia);
        this.primerHijo = primerHijo;
        this.diabetesGestacional = diabetesGestacional;
    }

    /**
     * Grado de urgencia + 0.3 si es el primer hijo y 0.5 si tiene
     * diabetes gestacional.
     *
     * @return grado de urgencia calculado
     */
    @Override
    public double calcularGrauUrgencia() {
        double grado = super.calcularGrauUrgencia();
        if (primerHijo) {
            grado += PUNTS_PRIMER_FILL;
        }
        if (diabetesGestacional) {
            grado += PUNTS_DIABETIS;
        }
        return grado;
    }

    /** @return true si es el primer hijo */
    public boolean isPrimerHijo() {
        return primerHijo;
    }

    /** @return true si tiene diabetes gestacional */
    public boolean isDiabetesGestacional() {
        return diabetesGestacional;
    }

    @Override
    public String getEspecialitat() {
        return "Ginecologia";
    }

    @Override
    public String toString() {
        return super.toString() + "\n\t Especialidad: " + getEspecialitat()
                + "\n\t Primer hijo: " + formatBooleano(isPrimerHijo())
                + "\n\t Diabetes gestacional: " + formatBooleano(isDiabetesGestacional());
    }
}
