package Model;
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
        try {
            if (paciente != null && numPacientes < TAMAÑO_MAX) {
                this.SalaDeEspera[numPacientes] = paciente.copia();
                numPacientes++;
            }
        } catch (ArrayIndexOutOfBoundsException e) { // EXCEPTION PROPIA !!!! Y VA EN EL MAIN
            // TODO: handle exception
            System.err.println("La sala de espera se encuentra llena en este momento.");
        }  
        
    }

    public int getMidaLlista(){
        return numPacientes;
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

        for (int i = 0; i < SalaDeEspera.length; i++) {
            if (SalaDeEspera[i] != null) {
                text += ("\nPosició " + (i+1) + ": " + SalaDeEspera[i] + "\n");
            }
        }

        return text;
    }


}
