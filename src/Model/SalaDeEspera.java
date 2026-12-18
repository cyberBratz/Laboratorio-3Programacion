package Model;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;

import Excepciones.FormatoFicheroException;
import Excepciones.SalaLlenaException;

/**
 * Sala de espera de urgencias: lista de pacientes Capacidad máxima de 30 pacientes.
 */
public class SalaDeEspera implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Capacidad máxima de la sala. */
    private static final int TAMAÑO_MAX = 30;

    private final Pacientes[] pacientes;
    private int numPacientes;

    /**
     * Crea una sala de espera vacía.
     */
    public SalaDeEspera() {
        this.numPacientes = 0;
        this.pacientes = new Pacientes[TAMAÑO_MAX];
    }


    /**
     * Añade un paciente al final de la sala. Se guarda una copia del objeto
     *
     * @param paciente paciente que llega a la sala
     * @throws SalaLlenaException si la sala ya tiene 30 pacientes
     */
    public void añadirPaciente(Pacientes paciente) throws SalaLlenaException {
        if (paciente == null) {
            return;
        }
        if (numPacientes >= TAMAÑO_MAX) {
            throw new SalaLlenaException();
        }
        Pacientes copia = paciente.copia();
        if (!copia.isUrgenciaAsignada()) {
            copia.asignarGradoUrgencia();
        }
        pacientes[numPacientes] = copia;
        numPacientes++;
    }

    /**
     * Devuelve el número de pacientes que hay en la sala.
     * @return número de pacientes
     */
    public int getMidaLlista() {
        return numPacientes;
    }

    /**
     * Devuelve el paciente de una posición.
     * @param pos posición (empezando en 0)
     * @return el paciente, o null si la posición no es válida
     */
    public Pacientes getPacient(int pos) {
        if (pos < 0 || pos >= numPacientes) {
            return null;
        }
        return pacientes[pos];
    }

    /**
     * Busca un paciente por su id.
     * @param id id del paciente
     * @return el paciente, o null si no está en la sala
     */
    public Pacientes buscarPorId(int id) {
        for (int i = 0; i < numPacientes; i++) {
            if (pacientes[i].getId() == id) {
                return pacientes[i];
            }
        }
        return null;
    }

    /**
     * Recalcula el grado de urgencia del paciente con ese identificador.
     * @param id identificador del paciente
     * @return true si el paciente existía, false si no se ha encontrado
     */
    public boolean asignarUrgencia(int id) {
        Pacientes p = buscarPorId(id);
        if (p == null) {
            return false;
        }
        p.asignarGradoUrgencia();
        return true;
    }

    /**
     * Suma puntos el grado de urgencia de todos los pacientes de la sala.
     * @param puntos puntos a sumar
     */
    public void incrementarUrgencia(double puntos) {
        for (int i = 0; i < numPacientes; i++) {
            pacientes[i].incrementarUrgencia(puntos);
        }
    }

    /**
     * Retira de la sala al paciente más urgente y desplaza los demás para no dejar huecos.
     * @return el paciente retirado, o null si la sala está vacía
     */
    public Pacientes extraerMasUrgente() {
        if (numPacientes == 0) {
            return null;
        }
        int posMax = 0;
        for (int i = 1; i < numPacientes; i++) {
            if (pacientes[i].getGrauUrgencia() > pacientes[posMax].getGrauUrgencia()) {
                posMax = i;
            }
        }
        Pacientes elegido = pacientes[posMax];
        for (int i = posMax; i < numPacientes - 1; i++) {
            pacientes[i] = pacientes[i + 1];
        }
        numPacientes--;
        pacientes[numPacientes] = null;
        return elegido;
    }

    // ---------------------------------------------------------------
    // Consultas
    // ---------------------------------------------------------------

    /**
     * Indica si un paciente pertenece a una especialidad.
     *
     * @param p    paciente
     * @param espe 1 Ginecologia, 2 Cardiologia, 3 Traumatologia, 4 Altres
     * @return true si pertenece a esa especialidad
     */
    private boolean perteneceA(Pacientes p, int espe) {
        return (espe == 1 && p instanceof Ginecologia)
                || (espe == 2 && p instanceof Cardiologia)
                || (espe == 3 && p instanceof Traumatologia)
                || (espe == 4 && p instanceof Altres);
    }

    /**
     * Cuenta los pacientes de una especialidad.
     *
     * @param espe 1 Ginecologia, 2 Cardiologia, 3 Traumatologia, 4 Altres
     * @return número de pacientes de esa especialidad
     */
    public int conteoEspecialidad(int espe) {
        int cont = 0;
        for (int i = 0; i < numPacientes; i++) {
            if (perteneceA(pacientes[i], espe)) {
                cont++;
            }
        }
        return cont;
    }

    /**
     * Devuelve el mayor grado de urgencia de una especialidad.
     *
     * @param especialidad 1 Ginecologia, 2 Cardiologia, 3 Traumatologia, 4 Altres
     * @return el grado más alto, o -1 si no hay pacientes de esa especialidad
     */
    public double urgenciaMaxima(int especialidad) {
        double max = -1.0;
        for (int i = 0; i < numPacientes; i++) {
            Pacientes p = pacientes[i];
            if (perteneceA(p, especialidad) && p.getGrauUrgencia() > max) {
                max = p.getGrauUrgencia();
            }
        }
        return max;
    }

    /**
     * Cuenta los pacientes con alergia a algún medicamento.
     *
     * @return número de pacientes con alergia
     */
    public int pacientesAlergia() {
        int cont = 0;
        for (int i = 0; i < numPacientes; i++) {
            if (pacientes[i].getAlergia()) {
                cont++;
            }
        }
        return cont;
    }

    /**
     * Cuenta las mujeres  con diabetes gestacional en ginecología.
     *
     * @return número de pacientes con diabetes gestacional
     */
    public int contarDiabetesGestacional() {
        int cuantos = 0;
        for (int i = 0; i < numPacientes; i++) {
            if (pacientes[i] instanceof Ginecologia
                    && ((Ginecologia) pacientes[i]).isDiabetesGestacional()) {
                cuantos++;
            }
        }
        return cuantos;
    }

    /**
     * Cuenta los pacientes de cardiología que llegaron con más de x minutos
     * desde el inicio de los síntomas.
     *
     * @param x minutos de referencia
     * @return número de pacientes que superan x minutos
     */
    public int contarCardiologiaMasDeMinutos(int x) {
        int cuantos = 0;
        for (int i = 0; i < numPacientes; i++) {
            if (pacientes[i] instanceof Cardiologia
                    && ((Cardiologia) pacientes[i]).getMinutosPrimerSintomas() > x) {
                cuantos++;
            }
        }
        return cuantos;
    }

    // ---------------------------------------------------------------
    // Ficheros
    // ---------------------------------------------------------------

    /**
     * Guarda la sala completa en un fichero serializado.
     *
     * @param ruta ruta del fichero
     * @throws IOException si hay un error al escribir
     */
    public void guardar(String ruta) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(ruta))) {
            out.writeObject(this);
        }
    }

    /**
     * Carga una sala desde un fichero serializado y actualiza el contador de
     * identificadores para que los nuevos pacientes no repitan Id.
     *
     * @param ruta ruta del fichero
     * @return la sala leída
     * @throws IOException            si el fichero no existe o no se puede leer
     * @throws ClassNotFoundException si el fichero no contiene una sala válida
     */
    public static SalaDeEspera cargar(String ruta) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(ruta))) {
            SalaDeEspera sala = (SalaDeEspera) in.readObject();
            for (int i = 0; i < sala.numPacientes; i++) {
                Pacientes.actualizarContador(sala.pacientes[i].getId());
            }
            return sala;
        }
    }

    /**
     * Añade a la sala los pacientes de un fichero de texto (ver el formato en
     * la documentación de la clase). Se detiene en la primera línea errónea;
     * los pacientes leídos antes de ella se mantienen en la sala.
     *
     * @param ruta ruta del fichero de texto
     * @throws IOException               si el fichero no existe o falla la lectura
     * @throws FormatoFicheroException   si una línea no tiene el formato correcto
     * @throws SalaLlenaException        si la sala se llena durante la carga
     */
    public void cargarDesdeTexto(String ruta)
            throws IOException, FormatoFicheroException, SalaLlenaException {
        try (BufferedReader lector = new BufferedReader(
                new InputStreamReader(new FileInputStream(ruta), StandardCharsets.UTF_8))) {
            String linea;
            int numLinea = 0;
            while ((linea = lector.readLine()) != null) {
                numLinea++;
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }
                añadirPaciente(crearDesdeLinea(linea, numLinea));
            }
        }
    }

    /**
     * Crea un paciente a partir de una línea del fichero de texto.
     *
     * @param linea    línea con los campos separados por ';'
     * @param numLinea número de línea (para los mensajes de error)
     * @return el paciente creado
     * @throws FormatoFicheroException si faltan campos o los valores no son válidos
     */
    private static Pacientes crearDesdeLinea(String linea, int numLinea) throws FormatoFicheroException {
        String[] c = linea.split(";");
        try {
            String tipo = c[0].trim().toUpperCase();
            String nombre = c[1].trim();
            int edad = Integer.parseInt(c[2].trim());
            boolean alergia = esSi(c[3]);
            switch (tipo) {
                case "G":
                    return new Ginecologia(nombre, edad, alergia, esSi(c[4]), esSi(c[5]));
                case "C":
                    return new Cardiologia(nombre, edad, alergia, Integer.parseInt(c[4].trim()));
                case "T":
                    return new Traumatologia(nombre, edad, alergia, c[4].trim());
                case "A":
                    return new Altres(nombre, edad, alergia, c[4].trim());
                default:
                    throw new FormatoFicheroException(numLinea, "tipo de paciente desconocido '" + tipo + "'");
            }
        } catch (ArrayIndexOutOfBoundsException e) {
            throw new FormatoFicheroException(numLinea, "faltan campos");
        } catch (NumberFormatException e) {
            throw new FormatoFicheroException(numLinea, "se esperaba un número entero");
        } catch (IllegalArgumentException e) {
            throw new FormatoFicheroException(numLinea, e.getMessage());
        }
    }

    /**
     * Convierte "s"/"n" a booleano.
     *
     * @param texto texto a convertir
     * @return true si es "s", false si es "n"
     * @throws IllegalArgumentException si no es ni "s" ni "n"
     */
    private static boolean esSi(String texto) {
        String t = texto.trim();
        if (t.equalsIgnoreCase("s")) {
            return true;
        }
        if (t.equalsIgnoreCase("n")) {
            return false;
        }
        throw new IllegalArgumentException("se esperaba 's' o 'n' y se ha leído '" + t + "'");
    }

    /**
     * Guarda los datos de un paciente al final de un fichero de texto
     * (se usa para registrar a los pacientes que pasan a tratamiento).
     *
     * @param paciente paciente a guardar
     * @param ruta     ruta del fichero de texto (se añade al final si ya existe)
     * @throws IOException si hay un error al escribir
     */
    public static void guardarEnTexto(Pacientes paciente, String ruta) throws IOException {
        try (PrintWriter out = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(ruta, true), StandardCharsets.UTF_8))) {
            out.println(paciente);
            out.println();
        }
    }
}
