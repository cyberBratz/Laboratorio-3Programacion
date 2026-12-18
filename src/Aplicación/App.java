package Aplicación;

import java.io.EOFException;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InvalidClassException;
import java.io.StreamCorruptedException;
import java.util.NoSuchElementException;
import java.util.Scanner;

import Excepciones.EntradaInvalidaException;
import Excepciones.FormatoFicheroException;
import Excepciones.SalaLlenaException;
import Model.Altres;
import Model.Cardiologia;
import Model.Ginecologia;
import Model.Pacientes;
import Model.SalaDeEspera;
import Model.Traumatologia;

/**
 * Programa principal: gestión de la sala de espera de urgencias.
 * Esta clase solo se ocupa de la entrada/salida con el usuario; la lógica
 * está en las clases del paquete Model.
 */
public class App {

    /** Edad máxima aceptada al introducir un paciente. */
    private static final int EDAD_MAXIMA = 120;

    /** Fichero de texto con los pacientes de prueba. */
    private static final String FICHERO_PACIENTES = "pacientes.txt";
    /** Fichero serializado donde se guarda la sala. */
    private static final String FICHERO_SALA = "sala.dat";
    /** Fichero de texto donde se guardan los pacientes atendidos. */
    private static final String FICHERO_ATENDIDOS = "atendidos.txt";

    // Scanner para toda la aplicación
    private static Scanner teclat = new Scanner(System.in);
    private static SalaDeEspera lista = new SalaDeEspera();

    /**
     * Punto de entrada: muestra el menú principal hasta que el usuario sale.
     *
     * @param args no se usan
     */
    public static void main(String[] args) {
        try {
            ejecutarMenu();
        } catch (NoSuchElementException e) {
            System.out.println("\nSe ha cerrado la entrada de datos. Fin del programa.");
        }
        teclat.close();
    }

    /** Bucle del menú principal. */
    private static void ejecutarMenu() {
        int opcion;
        do {
            menuPrincipal();
            opcion = leerEntero();

            switch (opcion) {
                case 1:
                    System.out.println("\n\t ---------- 1. Anadir un paciente. ---------");
                    anadirPaciente();
                    break;
                case 2:
                    System.out.println("\n\t ---------- 2. Asignar el grado de urgencia ---------");
                    asignarUrgencia();
                    break;
                case 3:
                    System.out.println("\n\t ---------- 3. Incrementar la urgencia de todos. ---------");
                    incrementarUrgencia();
                    break;
                case 4:
                    System.out.println("\n\t ---------- 4. Atender y retirar al paciente mas urgente ---------");
                    pacienteConUrgencia();
                    break;
                case 5:
                    System.out.println("\n\t ---------- 5. Guardar la sala. ---------");
                    guardarSala();
                    break;
                case 6:
                    System.out.println("\n\t ---------- 6. Cargar la sala. ---------");
                    cargarSala();
                    break;
                case 7:
                    System.out.println("\n\t ---------- 7. Cargar pacientes desde un fichero de texto. ---------");
                    cargarDesdeFichero();
                    break;
                case 8:
                    System.out.println("\n\t ---------- 8. Mostrar todos los pacientes ---------");
                    mostrarLista();
                    break;
                case 9:
                    System.out.println("\n\t ---------- 9. Consultas. ---------");
                    menuConsultas();
                    break;
                case 0:
                    System.out.println("Hasta pronto.");
                    break;
                default:
                    System.out.println("Opción no válida.");
                    break;
            }
        } while (opcion != 0);
    }

    // =====================================================================
    // 2. MENÚS
    // =====================================================================

    /** Muestra el menú principal. */
    private static void menuPrincipal() {
        System.out.println("---------------- Menú Principal ----------------");
        System.out.println("\t 1. Anadir un paciente");
        System.out.println("\t 2. Asignar el grado de urgencia");
        System.out.println("\t 3. Incrementar la urgencia de todos");
        System.out.println("\t 4. Atender y retirar al paciente mas urgente");
        System.out.println("\t 5. Guardar la sala");
        System.out.println("\t 6. Cargar la sala");
        System.out.println("\t 7. Cargar pacientes desde un fichero de texto");
        System.out.println("\t 8. Mostrar todos los pacientes");
        System.out.println("\t 9. Consultas");
        System.out.println("\t 0. Salir");
        System.out.println("Escoge una opción: ");
    }

    /** Muestra el menú de categorías (especialidades). */
    private static void menuCategorias() {
        System.out.println("---------------- Menú Categorias ----------------");
        System.out.println("\t 1. Ginecologia.");
        System.out.println("\t 2. Cardiologia.");
        System.out.println("\t 3. Traumatologia.");
        System.out.println("\t 4. Altres.");
        System.out.println("A que grupo pertenece el paciente: ");
    }

    /** Muestra el menú de consultas. */
    private static void menuConsultasOpciones() {
        System.out.println("---------------- Menú Consultas ----------------");
        System.out.println("\t 1. ¿Cuántos pacientes tengo de una cierta especialidad?");
        System.out.println("\t 2. ¿Cuál es el grado de urgencia más alto de una cierta especialidad?");
        System.out.println("\t 3. ¿Cuántos pacientes con alergias hay en la sala?");
        System.out.println("\t 4. ¿Cuántas mujeres hay con diabetes gestacional?");
        System.out.println("\t 5. ¿Cuántos pacientes hay de cardiología que hayan llegado con más de x minutos\n"
                + "\t    desde el inicio de los síntomas?");
        System.out.println("\t 0. Volver");
        System.out.println("Escoge una opción: ");
    }

    // =====================================================================
    // 3. ACCIONES DEL MENÚ PRINCIPAL
    // =====================================================================

    /** Pide por teclado los datos de un paciente y lo añade a la sala. */
    private static void anadirPaciente() {
        System.out.println("Introduce el nombre completo del paciente.");
        String nombre = leerSoloLetras("El nombre");
        System.out.println("Introduce la edad del paciente.");
        int edad = leerEntero(0, EDAD_MAXIMA);
        System.out.println("Tiene alguna alergia? s/n: ");
        boolean alergia = teclat.nextLine().equalsIgnoreCase("s");

        System.out.println("Indica la categoria en la que te encuentras: ");
        menuCategorias();
        int clase = leerEntero(1, 4);

        Pacientes nuevoPaciente = null;
        try {
            switch (clase) {
                case 1:
                    System.out.println("\n Preguntas especificas de Ginecologia");
                    System.out.println("\n\t Primer hijo? s/n: ");
                    boolean primerHijo = teclat.nextLine().equalsIgnoreCase("s");

                    System.out.println("\n\t Tiene diabetes gestacional? s/n: ");
                    boolean diabetesGestacional = teclat.nextLine().equalsIgnoreCase("s");

                    nuevoPaciente = new Ginecologia(nombre, edad, alergia, primerHijo, diabetesGestacional);
                    break;
                case 2:
                    System.out.println("\n Preguntas específicas de Cardiologia");
                    System.out.println("\n\t Introduce los minutos pasados desde el primer sintoma: ");
                    int minutos = leerEnteroNoNegativo();
                    nuevoPaciente = new Cardiologia(nombre, edad, alergia, minutos);
                    break;
                case 3:
                    System.out.println("\n\t Preguntas específicas de Traumatologia:");
                    System.out.println("Introduce la zona de la lesión: ");
                    String zonaLesion = leerSoloLetras("La zona de la lesión");
                    nuevoPaciente = new Traumatologia(nombre, edad, alergia, zonaLesion);
                    break;
                case 4:
                    System.out.println("Introduce los sintomas del paciente: ");
                    String sintomas = leerTextoConLetras("Los síntomas");
                    nuevoPaciente = new Altres(nombre, edad, alergia, sintomas);
                    break;
                default:
                    System.out.println("Categoría no válida. No se ha añadido el paciente.");
                    return;
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Datos no válidos: " + e.getMessage() + " No se ha añadido el paciente.");
            return;
        }

        if (anadirASala(nuevoPaciente)) {
            Pacientes añadido = lista.getPacient(lista.getMidaLlista() - 1);
            System.out.println("Paciente añadido. Su Id es: " + añadido.getId()
                    + " y su grado de urgencia: " + String.format("%.2f", añadido.getGrauUrgencia()));
        }
    }

    /** Recalcula el grado de urgencia  de un paciente. */
    private static void asignarUrgencia() {
        if (lista.getMidaLlista() == 0) {
            System.out.println("La sala de espera está vacía.");
            return;
        }
        System.out.println("Introduce el Id del paciente: ");
        int id = leerEntero();
        if (lista.asignarUrgencia(id)) {
            System.out.println("Grado de urgencia asignado: "
                    + String.format("%.2f", lista.buscarPorId(id).getGrauUrgencia()));
        } else {
            System.out.println("No hay ningún paciente con Id " + id + " en la sala.");
        }
    }

    /** Suma x puntos de urgencia a todos los pacientes. */
    private static void incrementarUrgencia() {
        if (lista.getMidaLlista() == 0) {
            System.out.println("La sala de espera está vacía.");
            return;
        }
        System.out.println("Cuántos puntos quieres sumar a todos los pacientes: ");
        double puntos = leerDecimal();
        if (puntos < 0) {
            System.out.println("Los puntos no pueden ser negativos.");
            return;
        }
        lista.incrementarUrgencia(puntos);
        System.out.println("Urgencia incrementada en " + puntos + " puntos.");
    }

    /** Retira al paciente más urgente, lo muestra y guarda sus datos en un fichero de texto. */
    private static void pacienteConUrgencia() {
        Pacientes p = lista.extraerMasUrgente();
        if (p == null) {
            System.out.println("La sala de espera está vacía.");
            return;
        }
        System.out.println("Paciente con mas urgencia (pasa a tratamiento): ");
        System.out.println(p);
        try {
            SalaDeEspera.guardarEnTexto(p, FICHERO_ATENDIDOS);
            System.out.println("Datos guardados en " + FICHERO_ATENDIDOS);
        } catch (IOException e) {
            System.out.println("No se han podido guardar los datos en el fichero (" + describir(e) + ").");
        }
    }

    /** Guarda la sala completa en un fichero serializado. */
    private static void guardarSala() {
        String ruta = leerRuta(FICHERO_SALA);
        try {
            lista.guardar(ruta);
            System.out.println("Sala guardada en " + new File(ruta).getAbsolutePath());
        } catch (IOException e) {
            System.out.println("No se ha podido guardar la sala (" + describir(e) + ").");
        }
    }

    /** Carga la sala desde un fichero serializado . */
    private static void cargarSala() {
        String ruta = leerRuta(FICHERO_SALA);
        try {
            lista = SalaDeEspera.cargar(ruta);
            System.out.println("Sala cargada desde " + new File(ruta).getAbsolutePath()
                    + ". Pacientes: " + lista.getMidaLlista());
        } catch (FileNotFoundException e) {
            System.out.println("No existe el fichero " + new File(ruta).getAbsolutePath());
        } catch (InvalidClassException e) {
            System.out.println("El fichero se guardó con otra versión del programa. "
                    + "Vuelve a guardar la sala con la versión actual.");
        } catch (StreamCorruptedException | EOFException e) {
            System.out.println("El fichero está vacío o no es un fichero de sala válido.");
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            System.out.println("No se ha podido cargar la sala (" + describir(e) + ").");
        }
    }

    /** Añade a la sala los pacientes de un fichero de texto. */
    private static void cargarDesdeFichero() {
        String ruta = leerRuta(FICHERO_PACIENTES);
        int antes = lista.getMidaLlista();
        try {
            lista.cargarDesdeTexto(ruta);
            System.out.println("Pacientes cargados: " + (lista.getMidaLlista() - antes));
        } catch (FileNotFoundException e) {
            System.out.println("No existe el fichero " + new File(ruta).getAbsolutePath());
        } catch (IOException e) {
            System.out.println("Error al leer el fichero (" + describir(e) + ").");
        } catch (FormatoFicheroException e) {
            System.out.println(e.getMessage());
            System.out.println("Pacientes cargados antes del error: " + (lista.getMidaLlista() - antes));
        } catch (SalaLlenaException e) {
            System.out.println("La sala está llena, no se han podido cargar todos los pacientes.");
            System.out.println("Pacientes cargados: " + (lista.getMidaLlista() - antes));
        }
    }

    /** Muestra todos los datos de todos los pacientes. */
    private static void mostrarLista() {
        if (lista.getMidaLlista() == 0) {
            System.out.println("La sala de espera está vacía.");
            return;
        }
        for (int i = 0; i < lista.getMidaLlista(); i++) {
            System.out.println("\nPosición " + (i + 1) + ": " + lista.getPacient(i));
        }
    }

    // =====================================================================
    // 4. CONSULTAS
    // =====================================================================

    /** Bucle del menú de consultas. */
    private static void menuConsultas() {
        int opcion;
        do {
            menuConsultasOpciones();
            opcion = leerEntero();

            switch (opcion) {
                case 1:
                    consultarEspecialidad();
                    break;
                case 2:
                    consultarGrauUrgencia();
                    break;
                case 3:
                    System.out.println("Numero de pacientes con alergia en la sala: " + lista.pacientesAlergia());
                    break;
                case 4:
                    System.out.println("Numero de mujeres con diabetes gestacional en la sala: "
                            + lista.contarDiabetesGestacional());
                    break;
                case 5:
                    consultarCardiologiaMinutos();
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Opción no válida.");
                    break;
            }
        } while (opcion != 0);
    }

    /** Consulta cuántos pacientes hay de una especialidad. */
    private static void consultarEspecialidad() {
        System.out.println("Indica la especialidad que deseas consultar: ");
        menuCategorias();
        int opcion = leerEntero(1, 4);

        String especialidad = nombreEspecialidad(opcion);
        if (especialidad == null) {
            System.out.println("Especialidad no encontrada");
            return;
        }
        System.out.println("Numero de pacientes en " + especialidad + " : " + lista.conteoEspecialidad(opcion));
    }

    /** Consulta el grado de urgencia más alto de una especialidad. */
    private static void consultarGrauUrgencia() {
        System.out.println("Indica la especialidad de la que quieres ver el grado de urgencia mas alto: ");
        menuCategorias();
        int opcion = leerEntero(1, 4);

        String especialidad = nombreEspecialidad(opcion);
        if (especialidad == null) {
            System.out.println("Especialidad no encontrada");
            return;
        }
        double max = lista.urgenciaMaxima(opcion);
        if (max < 0) {
            System.out.println("No hay pacientes de " + especialidad + " en la sala.");
        } else {
            System.out.println("El grado de urgencia mas alto en " + especialidad + " es : "
                    + String.format("%.2f", max));
        }
    }

    /** Consulta cuántos pacientes de cardiología superan x minutos desde el inicio de los síntomas. */
    private static void consultarCardiologiaMinutos() {
        System.out.println("Indica los minutos mínimos desde el inicio de los síntomas: ");
        int x = leerEntero();
        System.out.println("Pacientes de cardiología con más de " + x + " minutos: "
                + lista.contarCardiologiaMasDeMinutos(x));
    }

    // =====================================================================
    // 5. APOYO: LECTURA DE DATOS Y UTILIDADES
    // =====================================================================

    /**
     * Convierte un texto a entero comprobando que está en un rango.
     *
     * @param texto texto escrito por el usuario
     * @param min   valor mínimo aceptado
     * @param max   valor máximo aceptado
     * @return el entero leído
     * @throws EntradaInvalidaException si no es un número entero o está fuera del rango
     */
    private static int parsearEntero(String texto, int min, int max) throws EntradaInvalidaException {
        int n;
        try {
            n = Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new EntradaInvalidaException("'" + texto + "' no es un número entero válido.");
        }
        if (n < min || n > max) {
            if (max == Integer.MAX_VALUE) {
                throw new EntradaInvalidaException("El número no puede ser menor que " + min + ".");
            }
            throw new EntradaInvalidaException("El número debe estar entre " + min + " y " + max + ".");
        }
        return n;
    }

    /**
     * Convierte un texto a número decimal (acepta coma o punto).
     *
     * @param texto texto escrito por el usuario
     * @return el número leído
     * @throws EntradaInvalidaException si no es un número decimal válido
     */
    private static double parsearDecimal(String texto) throws EntradaInvalidaException {
        double d;
        try {
            d = Double.parseDouble(texto.replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new EntradaInvalidaException("'" + texto + "' no es un número válido.");
        }
        if (Double.isNaN(d) || Double.isInfinite(d)) {
            throw new EntradaInvalidaException("'" + texto + "' no es un número válido.");
        }
        return d;
    }

    /**
     * Lee un entero dentro de un rango, repitiendo la pregunta hasta que sea válido.
     *
     * @param min valor mínimo aceptado
     * @param max valor máximo aceptado
     * @return el entero leído
     */
    private static int leerEntero(int min, int max) {
        while (true) {
            try {
                return parsearEntero(teclat.nextLine().trim(), min, max);
            } catch (EntradaInvalidaException e) {
                System.out.println(e.getMessage() + " Vuelve a introducirlo: ");
            }
        }
    }

    /**
     * Lee un entero cualquiera, repitiendo la pregunta hasta que sea válido.
     *
     * @return el entero leído
     */
    private static int leerEntero() {
        return leerEntero(Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    /**
     * Lee un entero mayor o igual que cero, repitiendo la pregunta hasta que sea válido.
     *
     * @return el entero leído
     */
    private static int leerEnteroNoNegativo() {
        return leerEntero(0, Integer.MAX_VALUE);
    }

    /**
     * Lee un número decimal, repitiendo la pregunta hasta que sea válido.
     *
     * @return el número leído
     */
    private static double leerDecimal() {
        while (true) {
            try {
                return parsearDecimal(teclat.nextLine().trim());
            } catch (EntradaInvalidaException e) {
                System.out.println(e.getMessage() + " Vuelve a introducirlo: ");
            }
        }
    }

    /**
     * Lee un texto formado solo por letras (y espacios, puntos, apóstrofos o
     * guiones), repitiendo la pregunta si está vacío o contiene números.
     *
     * @param campo nombre del campo (para el mensaje de error)
     * @return el texto leído
     */
    private static String leerSoloLetras(String campo) {
        while (true) {
            String texto = teclat.nextLine().trim();
            if (texto.matches("\\p{L}[\\p{L} .'-]*")) {
                return texto;
            }
            System.out.println(campo + " solo puede contener letras y no puede estar vacío. Vuelve a introducirlo: ");
        }
    }

    /**
     * Lee un texto libre que contenga al menos una letra repitiendo la pregunta hasta que sea válido.
     *
     * @param campo nombre del campo (para el mensaje de error)
     * @return el texto leído
     */
    private static String leerTextoConLetras(String campo) {
        while (true) {
            String texto = teclat.nextLine().trim();
            if (texto.matches(".*\\p{L}.*")) {
                return texto;
            }
            System.out.println(campo + " deben incluir texto (no puede estar vacío ni ser solo números). Vuelve a introducirlo: ");
        }
    }

    /**
     * Pregunta qué fichero usar mediante un menú numérico: el de por defecto o
     * uno escrito por el usuario.
     *
     * @param porDefecto nombre de fichero por defecto
     * @return la ruta a usar
     */
    private static String leerRuta(String porDefecto) {
        System.out.println("\t 1. Usar el fichero por defecto (" + porDefecto + ")");
        System.out.println("\t 2. Escribir otro nombre de fichero");
        System.out.println("Escoge una opción: ");
        if (leerEntero(1, 2) == 1) {
            return porDefecto;
        }
        System.out.println("Introduce el nombre del fichero: ");
        while (true) {
            String ruta = teclat.nextLine().trim();
            if (!ruta.isEmpty()) {
                return ruta;
            }
            System.out.println("El nombre no puede estar vacío. Vuelve a introducirlo: ");
        }
    }

    /**
     * Describe una excepción para mostrarla al usuario .
     *
     * @param e excepción a describir
     * @return tipo de la excepción y su mensaje, si lo tiene
     */
    private static String describir(Exception e) {
        String mensaje = e.getMessage();
        return e.getClass().getSimpleName() + (mensaje != null ? ": " + mensaje : "");
    }

    /**
     * Único sitio donde se traduce el número de categoría a su nombre.
     *
     * @param opcion número de categoría (1-4)
     * @return nombre de la especialidad, o null si no es válida
     */
    private static String nombreEspecialidad(int opcion) {
        switch (opcion) {
            case 1:
                return "Ginecologia";
            case 2:
                return "Cardiologia";
            case 3:
                return "Traumatologia";
            case 4:
                return "Altres";
            default:
                return null;
        }
    }

    /**
     * Único sitio donde se añade a la sala y se controla que esté llena.
     *
     * @param paciente paciente a añadir
     * @return true si se ha añadido, false si la sala estaba llena
     */
    private static boolean anadirASala(Pacientes paciente) {
        try {
            lista.añadirPaciente(paciente);
            return true;
        } catch (SalaLlenaException e) {
            System.out.println("La sala está llena, no se puede añadir al paciente.");
            return false;
        }
    }
}
