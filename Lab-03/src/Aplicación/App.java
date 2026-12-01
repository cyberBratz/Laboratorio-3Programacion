package Aplicación;

import Model.Altres;
import Model.Cardiologia;
import Model.Ginecologia;
import Model.Pacientes;
import Model.SalaDeEspera;
import Model.Traumatologia;

public class App {
    public static void main(String[] args) throws Exception {
        // System.out.println("Hello, World!");+

        //PRUEBA
        Pacientes personaGinecologia = new Ginecologia("Karol", 46, false, true, false);
        Pacientes personaGinecologia2 = new Ginecologia("Sebastian", 17, true, true, false);
        Pacientes personaCadiologia = new Cardiologia("Pedro", 50, false, 22.0);
        Pacientes personaCadiologia2 = new Cardiologia("Carka", 14, false, 3.0);
        Pacientes personaTraumatologia= new Traumatologia("Dani", 56, true, "Rodilla");
        Pacientes personaAltres= new Altres("Martina", 33, true, "Tos");
        SalaDeEspera  lista = new SalaDeEspera();
        lista.añadirPaciente(personaGinecologia);
        lista.añadirPaciente(personaCadiologia);
        lista.añadirPaciente(personaGinecologia2);
        lista.añadirPaciente(personaCadiologia2);
        lista.añadirPaciente(personaTraumatologia);
        lista.añadirPaciente(personaAltres);
        
        System.out.println(lista.toString());

    }
}
