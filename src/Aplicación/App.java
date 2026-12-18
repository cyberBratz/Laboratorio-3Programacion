package Aplicación;

import java.io.EOFException;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InvalidClassException;
import java.io.StreamCorruptedException;
import java.util.NoSuchElementException;
import java.util.Scanner;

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
 */

public class App {
    
    /** Edad máxima aceptada al introducir un paciente */
    private static final int EDAD_MAXIMA = 120;

    /** Fichero de texto con los pacientes de prueba */
    private static final String FICHERO_PACIENTES = "pacientes.txt";
    /** Fichero serializado donde se guarda la sala */
    private static final String FICHERO_SALA = "sala.dat";
    /** Fichero de texto donde se guardan los pacientes atendidos */
    private static final String FICHERO_ATENDIDOS = "atendidos.txt";

    // Scanner para toda la aplicación
    private static Scanner teclat = new Scanner(System.in);
    private static SalaDeEspera lista = new SalaDeEspera();

    /**
     * Punto de entrada: muestra el menú principal hasta que el usuario sale
     */
    public static void main(String[] args) {
        // ejecutarValidaciones();
        try {
            ejecutarMenu();
        } catch (NoSuchElementException e) {
            System.out.println("\nSe ha cerrado la entrada de datos Fin del programa.");
        }
        teclat.close();
    }

    /** Bucle del menú principal */
    private static void ejecutarMenu() {
        int opcion;
        do {
            menuPrincipal();
            try {
                opcion = Integer.parseInt(teclat.nextLine().trim());
            } catch (NumberFormatException e) {
                opcion = -1; 
            }

            switch (opcion) {
                case 1:
                    System.out.println("\n\t ---------- 1 Anadir un paciente. ---------");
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

    /** Muestra el menú principal */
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

    /** Muestra el menú de categorías */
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

    /** Pide por teclado los datos de un paciente y lo añade a la sala */
    private static void anadirPaciente() {
        String nombre = "";
        boolean nombreValido = false;
        while (!nombreValido) {
            System.out.println("Introduce el nombre completo del paciente (solo letras): ");
            nombre = teclat.nextLine().trim();
            nombreValido = !nombre.isEmpty();
            for (int i = 0; i < nombre.length(); i++) {
                char c = nombre.charAt(i);
                if (!Character.isLetter(c) && c != ' ') {
                    nombreValido = false; 
                }
            }
            if (!nombreValido) {
                System.out.println("El nombre solo puede tener letras y no puede estar vacío.");
            }
        }

        int edad = -1;
        while (edad < 0 || edad > EDAD_MAXIMA) {
            System.out.println("Introduce la edad del paciente (0-" + EDAD_MAXIMA + "): ");
            try {
                edad = Integer.parseInt(teclat.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Debes escribir un número entero.");
            }
        }

        System.out.println("Tiene alguna alergia? s/n: ");
        boolean alergia = teclat.nextLine().equalsIgnoreCase("s");

        int clase = 0;
        while (clase < 1 || clase > 4) {
            System.out.println("Indica la categoria en la que te encuentras: ");
            menuCategorias();
            try {
                clase = Integer.parseInt(teclat.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Debes escribir un número del 1 al 4.");
            }
        }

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
                    int minutos = -1;
                    while (minutos < 0) {
                        System.out.println("\n\t Introduce los minutos pasados desde el primer sintoma: ");
                        try {
                            minutos = Integer.parseInt(teclat.nextLine().trim());
                        } catch (NumberFormatException e) {
                            System.out.println("Debes escribir un número entero (0 o más).");
                        }
                    }
                    nuevoPaciente = new Cardiologia(nombre, edad, alergia, minutos);
                    break;
                case 3:
                    System.out.println("\n\t Preguntas específicas de Traumatologia:");
                    String zonaLesion = "";
                    boolean zonaValida = false;
                    while (!zonaValida) {
                        System.out.println("Introduce la zona de la lesión (solo letras): ");
                        zonaLesion = teclat.nextLine().trim();
                        zonaValida = !zonaLesion.isEmpty();
                        for (int i = 0; i < zonaLesion.length(); i++) {
                            char c = zonaLesion.charAt(i);
                            if (!Character.isLetter(c) && c != ' ') {
                                zonaValida = false; 
                            }
                        }
                        if (!zonaValida) {
                            System.out.println("La zona solo puede tener letras y no puede estar vacía.");
                        }
                    }
                    nuevoPaciente = new Traumatologia(nombre, edad, alergia, zonaLesion);
                    break;
                case 4:
                    String sintomas = "";
                    boolean tieneLetra = false;
                    while (!tieneLetra) {
                        System.out.println("Introduce los sintomas del paciente (texto, no solo números): ");
                        sintomas = teclat.nextLine().trim();
                        for (int i = 0; i < sintomas.length(); i++) {
                            if (Character.isLetter(sintomas.charAt(i))) {
                                tieneLetra = true; 
                            }
                        }
                        if (!tieneLetra) {
                            System.out.println("Los síntomas deben incluir texto (no puede estar vacío ni ser solo números).");
                        }
                    }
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

    /** Recalcula el grado de urgencia  de un paciente */
    private static void asignarUrgencia() {
        if (lista.getMidaLlista() == 0) {
            System.out.println("La sala de espera está vacía.");
            return;
        }
        int id = 0;
        while (id < 1) {
            System.out.println("Introduce el Id del paciente: ");
            try {
                id = Integer.parseInt(teclat.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Debes escribir un número entero.");
            }
        }
        if (lista.asignarUrgencia(id)) {
            System.out.println("Grado de urgencia asignado: "
                    + String.format("%.2f", lista.buscarPorId(id).getGrauUrgencia()));
        } else {
            System.out.println("No hay ningún paciente con Id " + id + " en la sala.");
        }
    }

    /** Suma x puntos de urgencia a todos los pacientes*/
    private static void incrementarUrgencia() {
        if (lista.getMidaLlista() == 0) {
            System.out.println("La sala de espera está vacía.");
            return;
        }
        double puntos = -1;
        while (!(puntos >= 0) || Double.isInfinite(puntos)) {
            System.out.println("Cuántos puntos quieres sumar a todos los pacientes (número 0 o mayor): ");
            try {
                puntos = Double.parseDouble(teclat.nextLine().trim().replace(',', '.'));
            } catch (NumberFormatException e) {
                puntos = -1;
                System.out.println("Debes escribir un número.");
            }
        }
        lista.incrementarUrgencia(puntos);
        System.out.println("Urgencia incrementada en " + puntos + " puntos.");
    }

    /** Retira al paciente más urgente, lo muestra y guarda sus datos en un fichero de texto*/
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
            System.out.println("No se han podido guardar los datos en el fichero (" + e + ").");
        }
    }

    /** Guarda la sala completa en un fichero serializado */
    private static void guardarSala() {
        String ruta = leerRuta(FICHERO_SALA);
        try {
            lista.guardar(ruta);
            System.out.println("Sala guardada en " + new File(ruta).getAbsolutePath());
        } catch (IOException e) {
            System.out.println("No se ha podido guardar la sala (" + e + ").");
        }
    }

    /** Carga la sala desde un fichero serializado */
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
            System.out.println("No se ha podido cargar la sala (" + e + ").");
        }
    }

    /** Añade a la sala los pacientes de un fichero de texto*/
    private static void cargarDesdeFichero() {
        String ruta = leerRuta(FICHERO_PACIENTES);
        int antes = lista.getMidaLlista();
        try {
            lista.cargarDesdeTexto(ruta);
            System.out.println("Pacientes cargados: " + (lista.getMidaLlista() - antes));
        } catch (FileNotFoundException e) {
            System.out.println("No existe el fichero " + new File(ruta).getAbsolutePath());
        } catch (IOException e) {
            System.out.println("Error al leer el fichero (" + e + ").");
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
            try {
                opcion = Integer.parseInt(teclat.nextLine().trim());
            } catch (NumberFormatException e) {
                opcion = -1; // cae en "Opción no válida"
            }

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
        int opcion = 0;
        while (opcion < 1 || opcion > 4) {
            System.out.println("Indica la especialidad que deseas consultar: ");
            menuCategorias();
            try {
                opcion = Integer.parseInt(teclat.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Debes escribir un número del 1 al 4.");
            }
        }

        String especialidad = nombreEspecialidad(opcion);
        if (especialidad == null) {
            System.out.println("Especialidad no encontrada");
            return;
        }
        System.out.println("Numero de pacientes en " + especialidad + " : " + lista.conteoEspecialidad(opcion));
    }

    /** Consulta el grado de urgencia más alto de una especialidad */
    private static void consultarGrauUrgencia() {
        int opcion = 0;
        while (opcion < 1 || opcion > 4) {
            System.out.println("Indica la especialidad de la que quieres ver el grado de urgencia mas alto: ");
            menuCategorias();
            try {
                opcion = Integer.parseInt(teclat.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Debes escribir un número del 1 al 4.");
            }
        }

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

    /** Consulta cuántos pacientes de cardiología superan x minutos desde el inicio de los síntoma*/
    private static void consultarCardiologiaMinutos() {
        int x = -1;
        while (x < 0) {
            System.out.println("Indica los minutos mínimos desde el inicio de los síntomas: ");
            try {
                x = Integer.parseInt(teclat.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Debes escribir un número entero (0 o más).");
            }
        }
        System.out.println("Pacientes de cardiología con más de " + x + " minutos: "
                + lista.contarCardiologiaMasDeMinutos(x));
    }

    // =====================================================================
    // 5. APOYO: LECTURA DE DATOS Y UTILIDADES
    // =====================================================================

    /**
     * Pregunta qué fichero usar mediante un menú numérico: el de por defecto o
     * uno escrito por el usuario
     *
     * @param porDefecto nombre de fichero por defecto
     * @return la ruta a usar
     */
    private static String leerRuta(String porDefecto) {
        int opcion = 0;
        while (opcion < 1 || opcion > 2) {
            System.out.println("\t 1. Usar el fichero por defecto (" + porDefecto + ")");
            System.out.println("\t 2. Escribir otro nombre de fichero");
            System.out.println("Escoge una opción: ");
            try {
                opcion = Integer.parseInt(teclat.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Debes escribir 1 o 2.");
            }
        }
        if (opcion == 1) {
            return porDefecto;
        }
        String ruta = "";
        while (ruta.isEmpty()) {
            System.out.println("Introduce el nombre del fichero: ");
            ruta = teclat.nextLine().trim();
        }
        return ruta;
    }

    /**
     * Único sitio donde se traduce el número de categoría a su nombre.
     *
     * @param opcion número de categoría 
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
    // =====================================================================
    // 6. VALIDACIONES
    // Cada método prueba una parte del programa con una sala propia (no toca
    // la sala del menú) e imprime el resultado esperado junto al obtenido.
    // Comenta las llamadas que no quieras ejecutar.
    // =====================================================================

    /** Ejecuta todas las validaciones, una detrás de otra. */
    private static void ejecutarValidaciones() {
        validarCargaDatos();
        validarGradoUrgencia();
        validarIncrementoYAsignacion();
        validarConsultas();
        validarExtraccion();
        validarDatosInvalidos();
        validarSalaLlena();
        validarSalaVacia();
        validarFicheroTexto();
        validarGuardarCargar();
        System.out.println("\n--- FIN DE LAS VALIDACIONES ---");
    }

    /** Crea una sala de prueba con cinco pacientes conocidos. */
    private static SalaDeEspera crearSalaPrueba() throws SalaLlenaException {
        SalaDeEspera sala = new SalaDeEspera();
        sala.añadirPaciente(new Ginecologia("Laura", 30, true, true, true));
        sala.añadirPaciente(new Cardiologia("Marta", 60, false, 30));
        sala.añadirPaciente(new Traumatologia("Pedro", 40, false, "Rodilla"));
        sala.añadirPaciente(new Altres("Ana", 20, true, "Mareo"));
        sala.añadirPaciente(new Cardiologia("Luis", 80, true, 10));
        return sala;
    }

    private static void validarCargaDatos() {
        System.out.println("\n--- VALIDACIÓN: CARGA DE DATOS ---");
        try {
            SalaDeEspera sala = crearSalaPrueba();
            System.out.println("Pacientes en la sala (esperado 5): " + sala.getMidaLlista());
            System.out.println("Primero: " + sala.getPacient(0));
            System.out.println("Último: " + sala.getPacient(sala.getMidaLlista() - 1));
            System.out.println("Posición fuera de rango (esperado null): " + sala.getPacient(99));
        } catch (SalaLlenaException e) {
            System.out.println("ERROR inesperado: " + e.getMessage());
        }
    }

    private static void validarGradoUrgencia() {
        System.out.println("\n--- VALIDACIÓN: GRADO DE URGENCIA ---");
        try {
            SalaDeEspera sala = crearSalaPrueba();
            // Ginecología: 30/20 + 0.3 + 0.5 = 2.30
            System.out.println("Ginecología (esperado 2.30): " + formato(sala.getPacient(0).getGrauUrgencia()));
            // Cardiología: 60/20 + (30/5)*0.1 = 3.60
            System.out.println("Cardiología (esperado 3.60): " + formato(sala.getPacient(1).getGrauUrgencia()));
            // Traumatología: 40/20 = 2.00
            System.out.println("Traumatología (esperado 2.00): " + formato(sala.getPacient(2).getGrauUrgencia()));
            // Altres: 20/20 = 1.00
            System.out.println("Altres (esperado 1.00): " + formato(sala.getPacient(3).getGrauUrgencia()));
        } catch (SalaLlenaException e) {
            System.out.println("ERROR inesperado: " + e.getMessage());
        }
    }

    private static void validarIncrementoYAsignacion() {
        System.out.println("\n--- VALIDACIÓN: INCREMENTAR Y ASIGNAR URGENCIA ---");
        try {
            SalaDeEspera sala = crearSalaPrueba();
            int idAna = sala.getPacient(3).getId();
            sala.incrementarUrgencia(1.5);
            System.out.println("Ana tras sumar 1.5 (esperado 2.50): "
                    + formato(sala.buscarPorId(idAna).getGrauUrgencia()));
            System.out.println("asignarUrgencia con Id existente (esperado true): " + sala.asignarUrgencia(idAna));
            System.out.println("Ana tras reasignar (esperado 1.00): "
                    + formato(sala.buscarPorId(idAna).getGrauUrgencia()));
            System.out.println("asignarUrgencia con Id inexistente (esperado false): " + sala.asignarUrgencia(-5));
            System.out.println("buscarPorId inexistente (esperado null): " + sala.buscarPorId(-5));
        } catch (SalaLlenaException e) {
            System.out.println("ERROR inesperado: " + e.getMessage());
        }
    }

    private static void validarConsultas() {
        System.out.println("\n--- VALIDACIÓN: CONSULTAS ---");
        try {
            SalaDeEspera sala = crearSalaPrueba();
            System.out.println("Ginecología (esperado 1): " + sala.conteoEspecialidad(1));
            System.out.println("Cardiología (esperado 2): " + sala.conteoEspecialidad(2));
            System.out.println("Traumatología (esperado 1): " + sala.conteoEspecialidad(3));
            System.out.println("Altres (esperado 1): " + sala.conteoEspecialidad(4));
            System.out.println("Urgencia máxima Cardiología (esperado 4.20): " + formato(sala.urgenciaMaxima(2)));
            System.out.println("Urgencia máxima Altres (esperado 1.00): " + formato(sala.urgenciaMaxima(4)));
            System.out.println("Pacientes con alergia (esperado 3): " + sala.pacientesAlergia());
            System.out.println("Con diabetes gestacional (esperado 1): " + sala.contarDiabetesGestacional());
            System.out.println("Cardiología con más de 20 min (esperado 1): " + sala.contarCardiologiaMasDeMinutos(20));
            System.out.println("Cardiología con más de 5 min (esperado 2): " + sala.contarCardiologiaMasDeMinutos(5));
            System.out.println("Cardiología con más de 100 min (esperado 0): " + sala.contarCardiologiaMasDeMinutos(100));

            SalaDeEspera sinCardio = new SalaDeEspera();
            sinCardio.añadirPaciente(new Altres("Ana", 20, true, "Mareo"));
            System.out.println("Urgencia máxima sin pacientes de esa especialidad (esperado -1): "
                    + sinCardio.urgenciaMaxima(2));
        } catch (SalaLlenaException e) {
            System.out.println("ERROR inesperado: " + e.getMessage());
        }
    }

    private static void validarExtraccion() {
        System.out.println("\n--- VALIDACIÓN: ATENDER AL MÁS URGENTE ---");
        try {
            SalaDeEspera sala = crearSalaPrueba();
            Pacientes primero = sala.extraerMasUrgente();
            System.out.println("Primero atendido (esperado Luis): " + primero.getNom());
            System.out.println("Pacientes restantes (esperado 4): " + sala.getMidaLlista());
            Pacientes segundo = sala.extraerMasUrgente();
            System.out.println("Segundo atendido (esperado Marta): " + segundo.getNom());
            System.out.println("Pacientes restantes (esperado 3): " + sala.getMidaLlista());

            SalaDeEspera vacia = new SalaDeEspera();
            System.out.println("Extraer de sala vacía (esperado null): " + vacia.extraerMasUrgente());
        } catch (SalaLlenaException e) {
            System.out.println("ERROR inesperado: " + e.getMessage());
        }
    }

        private static void validarDatosInvalidos() {
        System.out.println("\n--- VALIDACIÓN: DATOS INVÁLIDOS ---");

        // 1. Nombre vacío
        try {
            new Altres("  ", 30, false, "Tos");
            System.out.println("Nombre vacío (esperado excepción): sin excepción");
        } catch (IllegalArgumentException e) {
            System.out.println("Nombre vacío (esperado excepción): excepción (" + e.getMessage() + ")");
        }

        // 2. Edad negativa
        try {
            new Traumatologia("Pedro", -1, false, "Brazo");
            System.out.println("Edad negativa (esperado excepción): sin excepción");
        } catch (IllegalArgumentException e) {
            System.out.println("Edad negativa (esperado excepción): excepción (" + e.getMessage() + ")");
        }

        // 3. Minutos negativos
        try {
            new Cardiologia("Luis", 50, false, -10);
            System.out.println("Minutos negativos (esperado excepción): sin excepción");
        } catch (IllegalArgumentException e) {
            System.out.println("Minutos negativos (esperado excepción): excepción (" + e.getMessage() + ")");
        }

        // 4. Datos correctos
        try {
            new Cardiologia("Luis", 50, false, 0);
            System.out.println("Datos correctos (esperado sin excepción): sin excepción");
        } catch (IllegalArgumentException e) {
            System.out.println("Datos correctos (esperado sin excepción): excepción (" + e.getMessage() + ")");
        }

        // 5. Añadir null
        SalaDeEspera sala = new SalaDeEspera();
        try {
            sala.añadirPaciente(null);
            System.out.println("Añadir null (esperado 0 pacientes): " + sala.getMidaLlista());
        } catch (SalaLlenaException e) {
            System.out.println("ERROR inesperado: " + e.getMessage());
        }
    }


    private static void validarSalaLlena() {
        System.out.println("\n--- VALIDACIÓN: SALA LLENA ---");
        SalaDeEspera sala = new SalaDeEspera();
        boolean lanzada = false;
        try {
            for (int i = 0; i < 31; i++) {
                sala.añadirPaciente(new Altres("Paciente", 20 + i, false, "Tos"));
            }
        } catch (SalaLlenaException e) {
            lanzada = true;
        }
        System.out.println("SalaLlenaException al intentar el paciente 31 (esperado true): " + lanzada);
        System.out.println("Pacientes en la sala (esperado 30): " + sala.getMidaLlista());
    }

    private static void validarSalaVacia() {
        System.out.println("\n--- VALIDACIÓN: SALA VACÍA ---");
        SalaDeEspera sala = new SalaDeEspera();
        System.out.println("Pacientes (esperado 0): " + sala.getMidaLlista());
        System.out.println("Conteo especialidad (esperado 0): " + sala.conteoEspecialidad(1));
        System.out.println("Pacientes con alergia (esperado 0): " + sala.pacientesAlergia());
        System.out.println("Urgencia máxima (esperado -1): " + sala.urgenciaMaxima(1));
    }

    private static void validarFicheroTexto() {
        System.out.println("\n--- VALIDACIÓN: FICHERO DE TEXTO ---");
        // 1) Fichero correcto
        SalaDeEspera sala = new SalaDeEspera();
        try {
            sala.cargarDesdeTexto(FICHERO_PACIENTES);
            System.out.println("Pacientes cargados de " + FICHERO_PACIENTES + ": " + sala.getMidaLlista());
        } catch (IOException | FormatoFicheroException | SalaLlenaException e) {
            System.out.println("No se ha podido cargar " + FICHERO_PACIENTES + ": " + e.getMessage());
        }

        // 2) Fichero que no existe
        try {
            new SalaDeEspera().cargarDesdeTexto("no_existe.txt");
            System.out.println("Fichero inexistente: NO ha dado error (mal)");
        } catch (FileNotFoundException e) {
            System.out.println("Fichero inexistente (esperado FileNotFoundException): correcto");
        } catch (IOException | FormatoFicheroException | SalaLlenaException e) {
            System.out.println("Fichero inexistente: excepción distinta a la esperada (" + e + ")");
        }

    }

    private static void validarGuardarCargar() {
        System.out.println("\n--- VALIDACIÓN: GUARDAR Y CARGAR LA SALA ---");
        File temporal = null;
        try {
            temporal = File.createTempFile("validacion_sala", ".dat");
            SalaDeEspera original = crearSalaPrueba();
            original.guardar(temporal.getPath());
            SalaDeEspera leida = SalaDeEspera.cargar(temporal.getPath());
            System.out.println("Pacientes tras cargar (esperado " + original.getMidaLlista() + "): "
                    + leida.getMidaLlista());
            boolean iguales = true;
            for (int i = 0; i < original.getMidaLlista(); i++) {
                if (original.getPacient(i).getId() != leida.getPacient(i).getId()
                        || !original.getPacient(i).getNom().equals(leida.getPacient(i).getNom())) {
                    iguales = false;
                }
            }
            System.out.println("Mismos pacientes en el mismo orden (esperado true): " + iguales);
        } catch (IOException | ClassNotFoundException | SalaLlenaException e) {
            System.out.println("ERROR inesperado: " + e);
        } finally {
            if (temporal != null) {
                temporal.delete();
            }
        }
    }

    /** Formatea un grado de urgencia con dos decimales. */
    private static String formato(double valor) {
        return String.format("%.2f", valor);
    }

    
}