package Model;
import Model.Pacientes;

public class Ginecologia extends Pacientes {


    private static final double PUNTS_PRIMER_FILL = 0.3;
    private static final double PUNTS_DIABETIS = 0.5;

    private boolean primerHijo;
    private boolean diabetisGestacional;

    /**
     * Crea un paciente de ginecologia.
     *
     * @param Id codigo identificador
     * @param nombre nombre del paciente
     * @param edad edad en años
     * @param alergia true si tiene alergia a algun medicamento.
     * @param primerHijo true si és el primer hijo.
     * @param diabetisGestacional true si tiene diabetis gestacional.
     */
    public Ginecologia(String nombre, int edad, boolean alergia,
                       boolean primerHijo, boolean diabetisGestacional) {
        super(nombre, edad, alergia);
        this.primerHijo = primerHijo;
        this.diabetisGestacional = diabetisGestacional;
    }

    public Pacientes copia(){
        return new Ginecologia(getNom(), getEdad(), getAlergia(), this.primerHijo, this.diabetisGestacional);
    }
    public boolean isPrimerHijo() {
        return primerHijo;
    }

    public boolean isDiabetisGestacional() {
        return diabetisGestacional;
    }

   
    @Override
    public double calcularGrauUrgencia() {
        double grau = super.calcularGrauUrgencia();
        if (primerHijo) {
            grau += PUNTS_PRIMER_FILL;
        }
        if (diabetisGestacional) {
            grau += PUNTS_DIABETIS;
        }
        return grau;
    }

   
    public String getEspecialitat() {
        return "Ginecologia";
    }


    public String toString() {
       
        return super.toString() +"\n\t Especialidad: "+ getEspecialitat() + "\n\t Primer hijo: " + formatBooleano(isPrimerHijo())
                + "\n\t Diabetis gestacional: " + formatBooleano(isDiabetisGestacional());
    }
}