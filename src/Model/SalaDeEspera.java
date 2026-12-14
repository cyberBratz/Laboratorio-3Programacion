package Model;

import Excepciones.SalaLlenaException;

public class SalaDeEspera {
    Pacientes [] SalaDeEspera;
     
    private static  final int TAMAÑO_MAX = 30;
    private int numPacientes;
   

    public SalaDeEspera(){
        this.numPacientes = 0;
        this.SalaDeEspera = new Pacientes[TAMAÑO_MAX];
    }

    /**
     * Añadir un paciente a la sala de espera si no es nula y si no está llena.
     * Se guarda una copia del objeto para que no se pierda la integridad d elos datos .
     * 
     * @objecte El paciente que queremos añadir en la sala de espera.
     */
    public void añadirPaciente(Pacientes paciente) {
        
        if (paciente != null && numPacientes < TAMAÑO_MAX) {
            this.SalaDeEspera[numPacientes] = paciente.copia();
            numPacientes++;
        }else if(numPacientes < TAMAÑO_MAX){
            
        }
        
        
    }

    public int getMidaLlista(){
        return numPacientes;
    }


   public Pacientes getPacient(int pos) {
        if (numPacientes == 0 || SalaDeEspera == null) {
            return null;
        }

        for (int i = 0; i < SalaDeEspera.length; i++) {
            if (i == pos) {
                return   SalaDeEspera[i];
            }
        }

        return null; 

    }

    public int conteoEspecialidad(int espe) {
        int cont = 0;
        for (int i = 0; i < SalaDeEspera.length; i++) {
            Pacientes p = SalaDeEspera[i];
            if ((espe == 1 && p instanceof Ginecologia ) || (espe == 2 && p instanceof Cardiologia )  || (espe == 3 && p instanceof Traumatologia ) || (espe == 4 && p instanceof Altres )) {
                cont ++;
            }
        }

        return cont; 

    }

    public double urgenciaMaxima(int especialidad) {
    double max = -1.0;
    for (int i = 0; i < numPacientes; i++) {
        Pacientes p = SalaDeEspera[i];
        boolean coincide = (especialidad == 1 && p instanceof Ginecologia)
                        || (especialidad == 2 && p instanceof Cardiologia)
                        || (especialidad == 3 && p instanceof Traumatologia)
                        || (especialidad == 4 && p instanceof Altres);
        if (coincide && p.getGrauUrgencia() > max) {
            max = p.getGrauUrgencia();
        }
        }
        return max;  
    }

    public int pacientesAlergia(){
        int cont= 0; 
        for (int i = 0; i < numPacientes; i++) {
           Pacientes p = SalaDeEspera[i];
            if (p.getAlergia()) {
                cont ++;
            }
        }
        return cont;

    }

    public int contarDiabetesGestacional() {
        int cuantos = 0;
        for (int i = 0; i < numPacientes; i++) {
            if (SalaDeEspera[i] instanceof Ginecologia && ((Ginecologia) SalaDeEspera[i]).isDiabetesGestacional()) {
                cuantos++;
            }
        }
        return cuantos;
    }

    public int contarCardiologiaMasDeMinutos(double x) {
        int cuantos = 0;
        for (int i = 0; i < numPacientes; i++) {
            if (SalaDeEspera[i] instanceof Cardiologia) {
                Cardiologia c = (Cardiologia) SalaDeEspera[i];
                if (c.getMinutosPrimerSintomas() > x) {
                    cuantos++;
                }
            }
        }
        return cuantos;
    }

    public Pacientes sacarGradoUrgenciaAlto(){
        double max = -1.0;
        Pacientes pacienteUrgente = SalaDeEspera[0];
        for(int i = 0; i < numPacientes ; i++){
            Pacientes p = SalaDeEspera[i];
            if (p.getGrauUrgencia() > max){
                max = p.getGrauUrgencia();
                pacienteUrgente = p;
            }
        }
        return pacienteUrgente;
      
    }

    public void aumentarurgencia(){
        for(int i = 0; i < numPacientes ; i++){
            Pacientes p = SalaDeEspera[i];
            
        }
    }
    /**
     * Genera una representación en text de todos los pacientes que se encuentran en la sala de espera.
     * 
     * @return Un String amb el detall de cada posició i la seva cobertura, o null si està buida.
     */
    public String toString() {
        if (numPacientes == 0 || SalaDeEspera == null) {
            return null;
        }
       String text = "";

        for (int i = 0; i < numPacientes; i++) {
            if (SalaDeEspera[i] != null) {
                text += ("\nPosició " + (i+1) + ": " + SalaDeEspera[i] + "\n");
            }
        }

        return text;
    }


}
