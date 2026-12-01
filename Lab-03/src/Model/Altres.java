package Model;
import Model.Pacientes;
public class Altres extends Pacientes {
    private String motiu;

    public Altres (String nombre, int edad, boolean alergia, String motiu){
        super(nombre, edad, alergia);
        this.motiu = motiu;
    }

    public String getMotiu(){
        return motiu;
    }

    public Pacientes copia(){
        return new Altres(getNom(),getEdad(), getAlergia(), this.motiu);
    }

    public String toString(){
        return super.toString() + "\n\t Especialitat: Altres"+
        "\n\t Motiu:" + getMotiu();
    }
}
