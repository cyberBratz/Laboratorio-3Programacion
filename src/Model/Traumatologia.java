package Model;

/**
 * Paciente de traumatología. No suma puntos extra al grado de urgencia.
 */
public class Traumatologia extends Pacientes {

    private static final long serialVersionUID = 1L;

    private final String zonaLesion;

    /**
     * Crea un paciente de traumatología.
     *
     * @param nombre     nombre del paciente
     * @param edad       edad en años
     * @param alergia    true si tiene alergia a algún medicamento
     * @param zonaLesion zona del cuerpo donde tiene la lesión
     */
    public Traumatologia(String nombre, int edad, boolean alergia, String zonaLesion) {
        super(nombre, edad, alergia);
        this.zonaLesion = zonaLesion;
    }

    /** @return zona de la lesión */
    public String getZonaLesion() {
        return zonaLesion;
    }

    @Override
    public String getEspecialitat() {
        return "Traumatologia";
    }

    @Override
    public String toString() {
        return super.toString() + "\n\t Especialidad: " + getEspecialitat()
                + "\n\t Zona de lesión: " + getZonaLesion();
    }
}
