package Model;

/**
 * Paciente de la categoría "Altres". No suma puntos extra al grado de urgencia.
 */
public class Altres extends Pacientes {

    private static final long serialVersionUID = 1L;

    private final String motiu;

    /**
     * Crea un paciente de la categoría Altres.
     *
     * @param nombre  nombre del paciente
     * @param edad    edad en años
     * @param alergia true si tiene alergia a algún medicamento
     * @param motiu   breve explicación dada por el paciente
     */
    public Altres(String nombre, int edad, boolean alergia, String motiu) {
        super(nombre, edad, alergia);
        this.motiu = motiu;
    }

    /** @return motivo de la visita */
    public String getMotiu() {
        return motiu;
    }

    @Override
    public String getEspecialitat() {
        return "Altres";
    }

    @Override
    public String toString() {
        return super.toString() + "\n\t Especialidad: " + getEspecialitat()
                + "\n\t Motivo: " + getMotiu();
    }
}
