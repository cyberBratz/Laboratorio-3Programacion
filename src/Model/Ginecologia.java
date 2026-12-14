package Model;
import Model.Pacientes;

public class Ginecologia extends Pacientes {


    private static final double PUNTS_PRIMER_FILL = 0.3;
    private static final double PUNTS_DIABETIS = 0.5;

    private boolean primerHijo;
    private boolean diabetesGestacional;

    /**
     * Crea un paciente de ginecologia.
     *
     * @param Id codigo identificador
     * @param nombre nombre del paciente
     * @param edad edad en años
     * @param alergia true si tiene alergia a algun medicamento.
     * @param primerHijo true si és el primer hijo.
     * @param diabetesGestacional true si tiene diabetes gestacional.
     */
    public Ginecologia(String nombre, int edad, boolean alergia,
                       boolean primerHijo, boolean diabetesGestacional) {
        super(nombre, edad, alergia);
        this.primerHijo = primerHijo;
        this.diabetesGestacional = diabetesGestacional;
    }

    public Pacientes copia(){
        return new Ginecologia(getNom(), getEdad(), getAlergia(), this.primerHijo, this.diabetesGestacional);
    }
    public boolean isPrimerHijo() {
        return primerHijo;
    }

    public boolean isDiabetesGestacional() {
        return diabetesGestacional;
    }

   
    @Override
    public double calcularGrauUrgencia() {
        double grau = super.calcularGrauUrgencia();
        if (primerHijo) {
            grau += PUNTS_PRIMER_FILL;
        }
        if (diabetesGestacional) {
            grau += PUNTS_DIABETIS;
        }
        return grau;
    }

   
    public String getEspecialitat() {
        return "Ginecologia";
    }


    public String toString() {
       
        return super.toString() +"\n\t Especialidad: "+ getEspecialitat() + "\n\t Primer hijo: " + formatBooleano(isPrimerHijo())
                + "\n\t Diabetis gestacional: " + formatBooleano(isDiabetesGestacional());
    }
}