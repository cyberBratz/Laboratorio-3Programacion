package Model;
import java.util.Random; // Numero random para el identificador
public abstract class Pacientes {
    private String nombre;
    private int edad;
    private boolean alergia;
    private int Id;
    

    public Pacientes(String nombre, int edad, boolean alergia ){
        Random random = new Random();
        this.nombre = nombre;
        this.edad = edad; 
        this.alergia = alergia;
        this.Id = random.nextInt(9000) + 1000;
    }
    /**
     * Crea y deveulve una copia del objeto.
     * 
     * @return una nueva instancia de Pacientes con los mismo valores.
     */

	public abstract Pacientes copia(); //cada categoria  hija lo implementará

    public  double calcularGrauUrgencia(){
        return edad / 20.0;
         
    }

    public String getNom(){
        return nombre;
    }

    public int getEdad(){
        return edad;
    }

    public boolean getAlergia(){
        return alergia;
    }

    public double getGrauUrgencia(){
        return calcularGrauUrgencia();
    }

    public int getId(){
        return Id;
    }



    protected String formatBooleano(boolean valor) {
        return valor ? "Sí" : "No";
    }
    
    public String toString(){
        String text = "Id: " + getId() + "\n\t Nombre: " + getNom() + "\n\t Edad: " + getEdad() + 
                    "\n\t Grado de urgencia: " +String.format("%.2f", getGrauUrgencia()) + "\n\t Tiene alguna alergia? : " + formatBooleano(getAlergia());


        
        return text;
    }
}
