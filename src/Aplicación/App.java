package Aplicación;

import java.util.Scanner;

import Excepciones.SalaLlenaException;
import Model.Altres;
import Model.Cardiologia;
import Model.Ginecologia;
import Model.Pacientes;
import Model.SalaDeEspera;
import Model.Traumatologia;

public class App {

    // Un único Scanner para toda la aplicación
    private static Scanner teclat = new Scanner(System.in);
    private static SalaDeEspera lista = new SalaDeEspera();

    // =====================================================================
    // 1. ARRANQUE
    // =====================================================================

    public static void main(String[] args) throws Exception {

        cargarDatosPrueba(); // se podrá quitar cuando esté la opción 7 (fichero)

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

        teclat.close();
    }

    private static void cargarDatosPrueba() {
        Pacientes personaGinecologia = new Ginecologia("Karol", 46, false, true, false);
        Pacientes personaGinecologia2 = new Ginecologia("Sebastian", 17, true, true, false);
        Pacientes personaCadiologia = new Cardiologia("Pedro", 50, false, 22.0);
        Pacientes personaCadiologia2 = new Cardiologia("Carka", 14, false, 3.0);
        Pacientes personaTraumatologia = new Traumatologia("Dani", 56, true, "Rodilla");
        Pacientes personaAltres = new Altres("Martina", 33, true, "Tos");

        anadirASala(personaGinecologia);
        anadirASala(personaCadiologia);
        anadirASala(personaGinecologia2);
        anadirASala(personaCadiologia2);
        anadirASala(personaTraumatologia);
        anadirASala(personaAltres);
    }

    // =====================================================================
    // 2. MENÚS (solo imprimen)
    // =====================================================================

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

    private static void menuCategorias() {
        System.out.println("---------------- Menú Categorias ----------------");
        System.out.println("\t 1. Ginecologia.");
        System.out.println("\t 2. Cardiologia.");
        System.out.println("\t 3. Traumatologia.");
        System.out.println("\t 4. Altres.");
        System.out.println("A que grupo pertenece el paciente: ");
    }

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

    private static void anadirPaciente() {
        System.out.println("Introduce el nombre completo del paciente.");
        String nombre = leerTexto();
        System.out.println("Introduce la edad del paciente.");
        int edad = leerEntero();
        System.out.println("Tiene alguna alergia? s/n: ");
        boolean alergia = teclat.nextLine().equalsIgnoreCase("s");

        System.out.println("Indica la categoria en la que te encuentras: ");
        menuCategorias();
        int clase = leerEntero();

        Pacientes nuevoPaciente = null;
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
                double minutos = leerDecimal();
                nuevoPaciente = new Cardiologia(nombre, edad, alergia, minutos);
                break;
            case 3:
                System.out.println("\n\t Preguntas específicas de Traumatologia:");
                System.out.println("Introduce la zona de la lesión: ");
                String zonaLesion = leerTexto();
                nuevoPaciente = new Traumatologia(nombre, edad, alergia, zonaLesion);
                break;
            case 4:
                System.out.println("Introduce los sintomas del paciente: ");
                String sintomas = leerTexto();
                nuevoPaciente = new Altres(nombre, edad, alergia, sintomas);
                break;
            default:
                System.out.println("Categoría no válida. No se ha añadido el paciente.");
                return;
        }

        anadirASala(nuevoPaciente);
    }

    private static void asignarUrgencia() {
        System.out.println("Pendiente de implementar.");
    }

    private static void incrementarUrgencia() {
        System.out.println("Pendiente de implementar.");
    }

    private static void pacienteConUrgencia() {
        System.out.println("Paciente Con mas urgencia: ");
        System.out.println(lista.sacarGradoUrgenciaAlto());
    }

    private static void guardarSala() {
        System.out.println("Pendiente de implementar.");
    }

    private static void cargarSala() {
        System.out.println("Pendiente de implementar.");
    }

    private static void cargarDesdeFichero() {
        System.out.println("Pendiente de implementar.");
    }

    private static void mostrarLista() {
        System.out.println(lista.toString());
    }

    // =====================================================================
    // 4. CONSULTAS
    // =====================================================================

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

    private static void consultarEspecialidad() {
        System.out.println("Indica la especialidad que deseas consultar: ");
        menuCategorias();
        int opcion = leerEntero();

        String especialidad = nombreEspecialidad(opcion);
        if (especialidad == null) {
            System.out.println("Especialidad no encontrada");
            return;
        }
        System.out.println("Numero de pacientes en " + especialidad + " : " + lista.conteoEspecialidad(opcion));
    }

    private static void consultarGrauUrgencia() {
        System.out.println("Indica la especialidad de la que quieres ver el grado de urgencia mas alto: ");
        menuCategorias();
        int opcion = leerEntero();

        String especialidad = nombreEspecialidad(opcion);
        if (especialidad == null) {
            System.out.println("Especialidad no encontrada");
            return;
        }
        System.out.println("El grado de urgencia mas alto en " + especialidad + " es : "
                + String.format("%.2f", lista.urgenciaMaxima(opcion)));
    }

    private static void consultarCardiologiaMinutos() {
        System.out.println("Indica los minutos mínimos desde el inicio de los síntomas: ");
        double x = leerDecimal();
        System.out.println("Pacientes de cardiología con más de " + x + " minutos: "
                + lista.contarCardiologiaMasDeMinutos(x));
    }

    // =====================================================================
    // 5. APOYO: LECTURA DE DATOS Y UTILIDADES
    // =====================================================================

    // Lee siempre una línea completa, así nunca queda el salto de línea sin consumir
    private static String leerTexto() {
        return teclat.nextLine();
    }

    private static int leerEntero() {
        while (true) {
            try {
                return Integer.parseInt(teclat.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Introduce un número entero válido: ");
            }
        }
    }

    private static double leerDecimal() {
        while (true) {
            try {
                return Double.parseDouble(teclat.nextLine().trim().replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("Introduce un número válido: ");
            }
        }
    }

    // Único sitio donde se traduce el número de categoría a su nombre (null si no es válido)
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

    // Único sitio donde se añade a la sala y se controla que esté llena
    private static void anadirASala(Pacientes paciente) {
        try {
            lista.añadirPaciente(paciente);
        } catch (SalaLlenaException e) {
            System.out.println("La sala está llena, no se puede añadir al paciente.");
        }
    }
}