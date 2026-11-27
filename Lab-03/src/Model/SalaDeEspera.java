package Model;

import java.io.Serializable;
import java.text.Normalizer;
import java.util.Locale;

/**
 * Lista propia, basada en una tabla, para gestionar los 30 puestos de urgencias.
 */
public class SalaDeEspera implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final int CAPACIDAD_MAXIMA = 30;

    private final Pacientes[] pacientes;
    private int numeroPacientes;

    /**
     * Crea una sala de espera vacia.
     */
    public SalaDeEspera() {
        pacientes = new Pacientes[CAPACIDAD_MAXIMA];
        numeroPacientes = 0;
    }

    /**
     * Añade una copia del paciente en la primera posicion libre.
     *
     * @param paciente paciente que se añade
     * @throws SalaLlenaException si la sala ya tiene 30 pacientes
     */
    public void anadirPaciente(Pacientes paciente) throws SalaLlenaException {
        if (paciente == null) {
            throw new IllegalArgumentException("El paciente no puede ser null.");
        }
        if (estaLlena()) {
            throw new SalaLlenaException();
        }
        pacientes[numeroPacientes] = paciente.copia();
        numeroPacientes++;
    }

    /**
     * Devuelve el numero de pacientes de la lista.
     *
     * @return cantidad de pacientes
     */
    public int getNumeroPacientes() {
        return numeroPacientes;
    }

    /**
     * Mantiene compatibilidad con el nombre usado en la primera version.
     *
     * @return cantidad de pacientes
     */
    public int getMidaLlista() {
        return getNumeroPacientes();
    }

    /**
     * Indica si la sala no contiene pacientes.
     *
     * @return true si esta vacia
     */
    public boolean estaVacia() {
        return numeroPacientes == 0;
    }

    /**
     * Indica si se han ocupado las 30 plazas.
     *
     * @return true si esta llena
     */
    public boolean estaLlena() {
        return numeroPacientes == pacientes.length;
    }

    /**
     * Asigna el grado calculado al paciente que ha pasado por triaje.
     *
     * @param id identificador del paciente
     * @return copia del paciente actualizado
     * @throws PacienteNoEncontradoException si no existe ese identificador
     */
    public Pacientes asignarGrauUrgencia(int id) throws PacienteNoEncontradoException {
        int posicion = buscarPosicion(id);
        if (posicion < 0) {
            throw new PacienteNoEncontradoException(id);
        }
        pacientes[posicion].asignarGrauUrgencia();
        return pacientes[posicion].copia();
    }

    /**
     * Suma el mismo incremento a todos los pacientes de la lista.
     *
     * @param puntos incremento no negativo
     */
    public void incrementarUrgenciaTodos(double puntos) {
        if (Double.isNaN(puntos) || Double.isInfinite(puntos) || puntos < 0.0) {
            throw new IllegalArgumentException("El incremento debe ser un numero no negativo.");
        }
        for (int i = 0; i < numeroPacientes; i++) {
            pacientes[i].incrementarUrgencia(puntos);
        }
    }

    /**
     * Devuelve una copia del paciente mas urgente sin retirarlo.
     *
     * @return copia del paciente mas urgente
     * @throws SalaVaciaException si no hay pacientes
     */
    public Pacientes consultarMasUrgente() throws SalaVaciaException {
        if (estaVacia()) {
            throw new SalaVaciaException();
        }
        return pacientes[posicionMasUrgente()].copia();
    }

    /**
     * Retira y devuelve una copia del paciente mas urgente.
     *
     * @return paciente retirado
     * @throws SalaVaciaException si no hay pacientes
     */
    public Pacientes retirarMasUrgente() throws SalaVaciaException {
        if (estaVacia()) {
            throw new SalaVaciaException();
        }
        int posicion = posicionMasUrgente();
        Pacientes retirado = pacientes[posicion].copia();
        for (int i = posicion; i < numeroPacientes - 1; i++) {
            pacientes[i] = pacientes[i + 1];
        }
        pacientes[numeroPacientes - 1] = null;
        numeroPacientes--;
        return retirado;
    }

    /**
     * Cuenta los pacientes de una especialidad, ignorando mayusculas y acentos.
     *
     * @param especialidad especialidad que se consulta
     * @return cantidad de pacientes
     */
    public int contarPorEspecialidad(String especialidad) {
        String buscada = normalizar(especialidad);
        int cantidad = 0;
        for (int i = 0; i < numeroPacientes; i++) {
            if (normalizar(pacientes[i].getEspecialidad()).equals(buscada)) {
                cantidad++;
            }
        }
        return cantidad;
    }

    /**
     * Devuelve la mayor urgencia de una especialidad.
     *
     * @param especialidad especialidad que se consulta
     * @return grado de urgencia maximo
     * @throws NoHayPacientesException si no hay pacientes de esa especialidad
     */
    public double urgenciaMaximaPorEspecialidad(String especialidad)
            throws NoHayPacientesException {
        String buscada = normalizar(especialidad);
        boolean encontrado = false;
        double maximo = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < numeroPacientes; i++) {
            if (normalizar(pacientes[i].getEspecialidad()).equals(buscada)) {
                maximo = Math.max(maximo, pacientes[i].getGrauUrgencia());
                encontrado = true;
            }
        }
        if (!encontrado) {
            throw new NoHayPacientesException(especialidad);
        }
        return maximo;
    }

    /**
     * Cuenta los pacientes que han declarado alergias.
     *
     * @return cantidad de pacientes con alergias
     */
    public int contarPacientesConAlergias() {
        int cantidad = 0;
        for (int i = 0; i < numeroPacientes; i++) {
            if (pacientes[i].getAlergia()) {
                cantidad++;
            }
        }
        return cantidad;
    }

    /**
     * Cuenta las pacientes con diabetes gestacional.
     *
     * @return cantidad de pacientes con diabetes gestacional
     */
    public int contarDiabetesGestacional() {
        int cantidad = 0;
        for (int i = 0; i < numeroPacientes; i++) {
            if (pacientes[i] instanceof Ginecologia
                    && ((Ginecologia) pacientes[i]).isDiabetesGestacional()) {
                cantidad++;
            }
        }
        return cantidad;
    }

    /**
     * Cuenta los pacientes de cardiologia que superan los minutos indicados.
     *
     * @param minutos limite de minutos (comparacion estricta)
     * @return cantidad de pacientes que superan el limite
     */
    public int contarCardiologiaConMasDeMinutos(int minutos) {
        if (minutos < 0) {
            throw new IllegalArgumentException("Los minutos no pueden ser negativos.");
        }
        int cantidad = 0;
        for (int i = 0; i < numeroPacientes; i++) {
            if (pacientes[i] instanceof Cardiologia
                    && ((Cardiologia) pacientes[i]).getMinutosPrimerSintoma() > minutos) {
                cantidad++;
            }
        }
        return cantidad;
    }

    /**
     * Devuelve copias de todos los pacientes, en orden de llegada.
     *
     * @return array independiente con los pacientes actuales
     */
    public Pacientes[] obtenerPacientes() {
        Pacientes[] copia = new Pacientes[numeroPacientes];
        for (int i = 0; i < numeroPacientes; i++) {
            copia[i] = pacientes[i].copia();
        }
        return copia;
    }

    /**
     * Actualiza el generador de identificadores tras deserializar la sala.
     */
    void actualizarSecuenciaIds() {
        for (int i = 0; i < numeroPacientes; i++) {
            Pacientes.actualizarSecuenciaIds(pacientes[i].getId());
        }
    }

    private int buscarPosicion(int id) {
        for (int i = 0; i < numeroPacientes; i++) {
            if (pacientes[i].getId() == id) {
                return i;
            }
        }
        return -1;
    }

    private int posicionMasUrgente() {
        int posicion = 0;
        for (int i = 1; i < numeroPacientes; i++) {
            if (pacientes[i].getGrauUrgencia() > pacientes[posicion].getGrauUrgencia()) {
                posicion = i;
            }
        }
        return posicion;
    }

    private static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        return Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }

    @Override
    public String toString() {
        if (estaVacia()) {
            return "La sala de espera esta vacia.";
        }
        StringBuilder texto = new StringBuilder();
        for (int i = 0; i < numeroPacientes; i++) {
            texto.append("\nPosicion ").append(i + 1).append(":\n")
                    .append(pacientes[i]).append('\n');
        }
        return texto.toString();
    }
}
