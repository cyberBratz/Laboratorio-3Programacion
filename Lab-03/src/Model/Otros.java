package Model;

/**
 * Paciente asignado a la categoria de otras urgencias.
 */
public class Otros extends Pacientes {
    private static final long serialVersionUID = 1L;

    private final String explicacion;

    /**
     * Crea un paciente de la categoria otros.
     *
     * @param nombre nombre del paciente
     * @param edad edad en años
     * @param alergia indica si tiene alergias
     * @param explicacion breve explicacion del motivo de consulta
     */
    public Otros(String nombre, int edad, boolean alergia, String explicacion) {
        super(nombre, edad, alergia);
        if (explicacion == null || explicacion.trim().isEmpty()) {
            throw new IllegalArgumentException("La explicacion no puede estar vacia.");
        }
        this.explicacion = explicacion.trim();
    }

    private Otros(Otros original) {
        super(original);
        this.explicacion = original.explicacion;
    }

    @Override
    public Pacientes copia() {
        return new Otros(this);
    }

    /**
     * Devuelve la explicacion del motivo de consulta.
     *
     * @return texto de la explicacion
     */
    public String getExplicacion() {
        return explicacion;
    }

    @Override
    public double calcularGrauUrgencia() {
        return limitarGrauUrgencia(getEdad() / 20.0 + getIncrementoUrgencia());
    }

    @Override
    public String getEspecialidad() {
        return "Otros";
    }

    @Override
    public String toString() {
        return super.toString() + "\nMotivo de consulta: " + explicacion;
    }
}
