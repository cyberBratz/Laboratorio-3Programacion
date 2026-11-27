package Model;
import Model.Pacientes;
public class Traumatologia extends Pacientes {
    private String zonaLesion;

    public  Traumatologia (String nombre, int edad, boolean alergia,String zonaLesion){
        super(nombre, edad, alergia);
        this.zonaLesion = zonaLesion;
    }

    public  String getZonaLesion(){
        return zonaLesion;
    }
    public Pacientes copia(){
        return new Traumatologia(getNom(), getEdad(), getAlergia(), this.zonaLesion);
    }
    public double calcularGrauUrgencia() {
        double grau = getEdad() / 20.0;
      
        return grau;
    }

    
    public String toString() {
        return super.toString() + 
               "\n\tEspecialidad: Traumatologia" + 
               "\n\tZona de lesión: " + zonaLesion ;
    }
}
