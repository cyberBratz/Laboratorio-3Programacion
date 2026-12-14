package Model;
import Model.Pacientes;
public class Cardiologia extends Pacientes {
    private final static double PUNTOS_EXTRA = 0.1;
    private double minutosPrimerSintoma;
    
    public Cardiologia(String nombre, int edad, boolean alergia, double minutosPrimerSintoma){
        super(nombre, edad, alergia);
        this.minutosPrimerSintoma = minutosPrimerSintoma;
    }

    public double getMinutosPrimerSintomas(){
        return minutosPrimerSintoma;
    }

    public Pacientes copia(){
        return new Cardiologia(getNom(), getEdad(), getAlergia(), this.minutosPrimerSintoma);
    }

    public double calcularGrauUrgencia() {
        double puntos = (minutosPrimerSintoma / 5) * PUNTOS_EXTRA;

        double grau = super.calcularGrauUrgencia() + puntos;
        return grau;
    }

    public String getEspecialitat() {
        return "Cardiologia";
    }
    public String toString(){
            return super.toString() +"\n\t Especialidad: "+ getEspecialitat() + "\n\t Minutos desde el primer sintoma: " + getMinutosPrimerSintomas();
    }
}
