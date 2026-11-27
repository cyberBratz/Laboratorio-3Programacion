package Model;

/**
 * Paciente de la especialidad de traumatologia.
 */
public class Traumatologia extends Pacientes {
    private static final long serialVersionUID = 1L;

    private final String zonaLesion;

    /**
     * Crea un paciente de traumatologia.
     *
     * @param nombre nombre del paciente
     * @param edad edad en años
     * @param alergia indica si tiene alergias
     * @param zonaLesion zona del cuerpo lesionada
     */
    public Traumatologia(String nombre, int edad, boolean alergia, String zonaLesion) {
        super(nombre, edad, alergia);
        if (zonaLesion == null || zonaLesion.trim().isEmpty()) {
            throw new IllegalArgumentException("La zona de la lesion no puede estar vacia.");
        }
        this.zonaLesion = zonaLesion.trim();
    }

    private Traumatologia(Traumatologia original) {
        super(original);
        this.zonaLesion = original.zonaLesion;
    }

    @Override
    public Pacientes copia() {
        return new Traumatologia(this);
    }

    /**
     * Devuelve la zona de la lesion.
     *
     * @return zona lesionada
     */
    public String getZonaLesion() {
        return zonaLesion;
    }

    @Override
    public double calcularGrauUrgencia() {
        return limitarGrauUrgencia(getEdad() / 20.0 + getIncrementoUrgencia());
    }

    @Override
    public String getEspecialidad() {
        return "Traumatologia";
    }

    @Override
    public String toString() {
        return super.toString() + "\nZona de lesion: " + zonaLesion;
    }
}
