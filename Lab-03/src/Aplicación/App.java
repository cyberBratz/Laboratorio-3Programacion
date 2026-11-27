package Aplicación;

import Model.Ginecologia;
import Model.Pacientes;
import Model.SalaDeEspera;

public class App {
    public static void main(String[] args) throws Exception {
        // System.out.println("Hello, World!");+

        //PRUEBA
        Pacientes personaPrueba = new Ginecologia("Karol", 46, false, true, false);
        Pacientes personaPrueba2 = new Ginecologia("Sebastian", 17, true, true, false);
        SalaDeEspera  lista = new SalaDeEspera();
        lista.añadirPaciente(personaPrueba);
        lista.añadirPaciente(personaPrueba2);
        System.out.println(personaPrueba.toString());
        System.out.println(lista.toString());

    }
}
