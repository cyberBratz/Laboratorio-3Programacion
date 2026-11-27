package Aplicación;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

import Model.Cardiologia;
import Model.GestorFicheros;

import Model.Ginecologia;
import Model.Otros;
import Model.PacienteNoEncontradoException;
import Model.Pacientes;
import Model.SalaDeEspera;
import Model.SalaLlenaException;
import Model.SalaVaciaException;
import Model.NoHayPacientesException;
import Model.Traumatologia;

/**
 * Interfaz de consola para la gestion de la sala de urgencias.
 */
public class App {
    private static final Path FICHERO_SALA = Paths.get("files", "sala_espera.ser");
    private static final Path FICHERO_PRUEBAS = Paths.get("files", "pacientes_prueba.txt");
    private static final Path FICHERO_ATENDIDOS = Paths.get("files", "pacientes_atendidos.txt");

    /**
     * Ejecuta el menu de la aplicacion.
     *
     * @param args argumentos de linea de comandos (no utilizados)
     */
    public static void main(String[] args) {
        Scanner entrada = new Scanner(System.in);
        SalaDeEspera sala = new SalaDeEspera();
        boolean continuar = true;

        System.out.println("Gestion de la sala de espera de urgencias");
        while (continuar) {
            mostrarMenu();
            try {
                int opcion = leerEntero(entrada, "Opcion: ");
                switch (opcion) {
                    case 0:
                        continuar = false;
                        break;
                    case 1:
                        anadirPaciente(entrada, sala);
                        break;
                    case 2:
                        asignarUrgencia(entrada, sala);
                        break;
                    case 3:
                        incrementarUrgencias(entrada, sala);
                        break;
                    case 4:
                        atenderPaciente(sala);
                        break;
                    case 5:
                        guardarSala(sala);
                        break;
                    case 6:
                        sala = cargarSala(sala);
                        break;
                    case 7:
                        cargarPacientesTexto(entrada, sala);
                        break;
                    case 8:
                        System.out.println(sala);
                        break;
                    case 9:
                        menuConsultas(entrada, sala);
                        break;
                    default:
                        System.out.println("Selecciona una opcion del menu.");
                }
            } catch (FinEntradaException e) {
                continuar = false;
            }
        }
        entrada.close();
        System.out.println("Programa finalizado.");
    }

    /**
     * Muestra las opciones del menu principal.
     */
    private static void mostrarMenu() {
        System.out.println("\n1. Anadir un paciente");
        System.out.println("2. Asignar el grado de urgencia (triaje)");
        System.out.println("3. Incrementar la urgencia de todos");
        System.out.println("4. Atender y retirar al paciente mas urgente");
        System.out.println("5. Guardar la sala (serializacion)");
        System.out.println("6. Cargar la sala (serializacion)");
        System.out.println("7. Cargar pacientes desde un fichero de texto");
        System.out.println("8. Mostrar todos los pacientes");
        System.out.println("9. Consultas");
        System.out.println("0. Salir");
    }

    /**
     * Solicita los datos de un paciente y lo incorpora a la sala.
     *
     * @param entrada lector de la entrada de consola
     * @param sala sala que recibe al paciente
     */
    private static void anadirPaciente(Scanner entrada, SalaDeEspera sala) {
        try {
            Pacientes paciente = leerPaciente(entrada);
            sala.anadirPaciente(paciente);
            System.out.println("Paciente anadido. Codigo identificador: " + paciente.getId());
        } catch (SalaLlenaException | IllegalArgumentException e) {
            System.out.println("No se pudo anadir el paciente: " + e.getMessage());
        }
    }

    /**
     * Lee los datos comunes y especificos de una especialidad.
     *
     * @param entrada lector de la entrada de consola
     * @return paciente construido con los datos introducidos
     */
    private static Pacientes leerPaciente(Scanner entrada) {
        System.out.println("Tipo: 1) Ginecologia  2) Traumatologia  3) Cardiologia  4) Otros");
        int tipo = leerOpcionRango(entrada, "Tipo: ", 1, 4);
        String nombre = leerTexto(entrada, "Nombre: ");
        int edad = leerEnteroNoNegativo(entrada, "Edad: ");
        boolean alergia = leerBooleano(entrada, "Tiene alergias a medicamentos? (s/n): ");

        switch (tipo) {
            case 1:
                boolean primerHijo = leerBooleano(entrada, "Es el primer hijo? (s/n): ");
                boolean diabetes = leerBooleano(entrada, "Tiene diabetes gestacional? (s/n): ");
                return new Ginecologia(nombre, edad, alergia, primerHijo, diabetes);
            case 2:
                String zona = leerTexto(entrada, "Zona del cuerpo lesionada: ");
                return new Traumatologia(nombre, edad, alergia, zona);
            case 3:
                int minutos = leerEnteroNoNegativo(
                        entrada, "Minutos desde el inicio de los sintomas: ");
                return new Cardiologia(nombre, edad, alergia, minutos);
            default:
                String explicacion = leerTexto(entrada, "Breve explicacion del motivo: ");
                return new Otros(nombre, edad, alergia, explicacion);
        }
    }

    /**
     * Asigna el grado de urgencia al paciente seleccionado por identificador.
     *
     * @param entrada lector de la entrada de consola
     * @param sala sala donde se busca al paciente
     */
    private static void asignarUrgencia(Scanner entrada, SalaDeEspera sala) {
        try {
            int id = leerEntero(entrada, "Codigo identificador del paciente: ");
            Pacientes paciente = sala.asignarGrauUrgencia(id);
            System.out.printf("Triaje realizado. Grado de urgencia: %.2f%n",
                    paciente.getGrauUrgencia());
        } catch (PacienteNoEncontradoException e) {
            System.out.println(e.getMessage());
        }
    }

    /**
     * Incrementa el grado de urgencia de todos los pacientes.
     *
     * @param entrada lector de la entrada de consola
     * @param sala sala cuyos pacientes se actualizan
     */
    private static void incrementarUrgencias(Scanner entrada, SalaDeEspera sala) {
        try {
            double puntos = leerDoubleNoNegativo(entrada, "Puntos que se suman a cada paciente: ");
            sala.incrementarUrgenciaTodos(puntos);
            System.out.println("Urgencia incrementada para " + sala.getNumeroPacientes()
                    + " pacientes.");
        } catch (IllegalArgumentException e) {
            System.out.println("No se pudo incrementar la urgencia: " + e.getMessage());
        }
    }

    /**
     * Guarda en texto y retira al paciente mas urgente.
     *
     * @param sala sala de la que se atiende al paciente
     */
    private static void atenderPaciente(SalaDeEspera sala) {
        try {
            Pacientes paciente = sala.consultarMasUrgente();
            GestorFicheros.guardarPacienteAtendido(paciente, FICHERO_ATENDIDOS);
            sala.retirarMasUrgente();
            System.out.println("Paciente derivado a tratamiento y guardado en "
                    + FICHERO_ATENDIDOS + ":\n" + paciente);
        } catch (SalaVaciaException e) {
            System.out.println(e.getMessage());
        } catch (java.io.IOException e) {
            System.out.println("No se retiro al paciente porque no se pudo guardar: "
                    + e.getMessage());
        }
    }

    /**
     * Serializa la sala actual en el fichero de guardado.
     *
     * @param sala sala que se guarda
     */
    private static void guardarSala(SalaDeEspera sala) {
        try {
            GestorFicheros.guardarSala(sala, FICHERO_SALA);
            System.out.println("Sala guardada en " + FICHERO_SALA + ".");
        } catch (java.io.IOException e) {
            System.out.println("No se pudo guardar la sala: " + e.getMessage());
        }
    }

    /**
     * Recupera la sala serializada y conserva la actual si ocurre un error.
     *
     * @param salaActual sala que se mantiene si no se puede cargar el fichero
     * @return sala cargada o la sala actual
     */
    private static SalaDeEspera cargarSala(SalaDeEspera salaActual) {
        try {
            SalaDeEspera sala = GestorFicheros.cargarSala(FICHERO_SALA);
            System.out.println("Sala cargada desde " + FICHERO_SALA + ".");
            return sala;
        } catch (java.io.IOException e) {
            System.out.println("No se pudo cargar la sala: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            System.out.println("No se encontro una clase necesaria para cargar la sala: "
                    + e.getMessage());
        }
        return salaActual;
    }

    /**
     * Importa los pacientes de un fichero de texto.
     *
     * @param entrada lector de la entrada de consola
     * @param sala sala a la que se incorporan los pacientes
     */
    private static void cargarPacientesTexto(Scanner entrada, SalaDeEspera sala) {
        String ruta = leerLinea(entrada, "Fichero [" + FICHERO_PRUEBAS + "]: ");
        try {
            Path fichero = ruta.isEmpty() ? FICHERO_PRUEBAS : Paths.get(ruta);
            int cantidad = GestorFicheros.cargarPacientesTexto(fichero, sala);
            System.out.println("Se han cargado " + cantidad + " pacientes desde " + fichero + ".");
        } catch (java.io.IOException | SalaLlenaException e) {
            System.out.println("No se pudieron cargar los pacientes: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Ruta no valida: " + e.getMessage());
        }
    }

    /**
     * Muestra las consultas disponibles y presenta el resultado elegido.
     *
     * @param entrada lector de la entrada de consola
     * @param sala sala sobre la que se realizan las consultas
     */
    private static void menuConsultas(Scanner entrada, SalaDeEspera sala) {
        System.out.println("\n1. Contar pacientes de una especialidad");
        System.out.println("2. Mayor grado de urgencia de una especialidad");
        System.out.println("3. Contar pacientes con alergias");
        System.out.println("4. Contar pacientes con diabetes gestacional");
        System.out.println("5. Cardiologia con mas de X minutos de sintomas");
        System.out.println("0. Volver");
        int opcion = leerOpcionRango(entrada, "Consulta: ", 0, 5);
        if (opcion == 0) {
            return;
        }
        if (opcion == 3) {
            System.out.println("Pacientes con alergias: "
                    + sala.contarPacientesConAlergias());
        } else if (opcion == 4) {
            System.out.println("Pacientes con diabetes gestacional: "
                    + sala.contarDiabetesGestacional());
        } else if (opcion == 5) {
            int minutos = leerEnteroNoNegativo(entrada, "Limite de minutos: ");
            System.out.println("Pacientes de cardiologia con mas de " + minutos + " minutos: "
                    + sala.contarCardiologiaConMasDeMinutos(minutos));
        } else {
            String especialidad = leerEspecialidad(entrada);
            if (opcion == 1) {
                System.out.println("Pacientes de " + especialidad + ": "
                        + sala.contarPorEspecialidad(especialidad));
            } else {
                try {
                    System.out.printf("Mayor urgencia de %s: %.2f%n",
                            especialidad, sala.urgenciaMaximaPorEspecialidad(especialidad));
                } catch (NoHayPacientesException e) {
                    System.out.println(e.getMessage());
                }
            }
        }
    }

    /**
     * Convierte la opcion elegida en el nombre de una especialidad.
     *
     * @param entrada lector de la entrada de consola
     * @return nombre de la especialidad seleccionada
     */
    private static String leerEspecialidad(Scanner entrada) {
        System.out.println("Especialidad: 1) Ginecologia  2) Traumatologia"
                + "  3) Cardiologia  4) Otros");
        switch (leerOpcionRango(entrada, "Especialidad: ", 1, 4)) {
            case 1:
                return "Ginecologia";
            case 2:
                return "Traumatologia";
            case 3:
                return "Cardiologia";
            default:
                return "Otros";
        }
    }

    /**
     * Lee un entero comprendido en un rango inclusivo.
     *
     * @param entrada lector de la entrada de consola
     * @param mensaje mensaje que acompana a la solicitud
     * @param minimo limite inferior permitido
     * @param maximo limite superior permitido
     * @return entero valido
     */
    private static int leerOpcionRango(Scanner entrada, String mensaje, int minimo, int maximo) {
        while (true) {
            int valor = leerEntero(entrada, mensaje);
            if (valor >= minimo && valor <= maximo) {
                return valor;
            }
            System.out.println("Introduce un valor entre " + minimo + " y " + maximo + ".");
        }
    }

    /**
     * Lee un entero no negativo.
     *
     * @param entrada lector de la entrada de consola
     * @param mensaje mensaje que acompana a la solicitud
     * @return entero valido
     */
    private static int leerEnteroNoNegativo(Scanner entrada, String mensaje) {
        while (true) {
            int valor = leerEntero(entrada, mensaje);
            if (valor >= 0) {
                return valor;
            }
            System.out.println("El valor no puede ser negativo.");
        }
    }

    /**
     * Lee un entero y repite la solicitud si el formato no es valido.
     *
     * @param entrada lector de la entrada de consola
     * @param mensaje mensaje que acompana a la solicitud
     * @return entero introducido
     */
    private static int leerEntero(Scanner entrada, String mensaje) {
        while (true) {
            String texto = leerLinea(entrada, mensaje);
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                System.out.println("Introduce un numero entero valido.");
            }
        }
    }

    /**
     * Lee un valor decimal no negativo, aceptando coma o punto decimal.
     *
     * @param entrada lector de la entrada de consola
     * @param mensaje mensaje que acompana a la solicitud
     * @return valor decimal valido
     */
    private static double leerDoubleNoNegativo(Scanner entrada, String mensaje) {
        while (true) {
            String texto = leerLinea(entrada, mensaje).replace(',', '.');
            try {
                double valor = Double.parseDouble(texto);
                if (!Double.isNaN(valor) && !Double.isInfinite(valor) && valor >= 0.0) {
                    return valor;
                }
            } catch (NumberFormatException e) {
                System.out.println("Introduce un numero valido.");
                continue;
            }
            System.out.println("El valor debe ser un numero no negativo.");
        }
    }

    /**
     * Lee una respuesta afirmativa o negativa.
     *
     * @param entrada lector de la entrada de consola
     * @param mensaje mensaje que acompana a la solicitud
     * @return true para respuesta afirmativa; false en caso contrario
     */
    private static boolean leerBooleano(Scanner entrada, String mensaje) {
        while (true) {
            String valor = leerLinea(entrada, mensaje).toLowerCase();
            if ("s".equals(valor) || "si".equals(valor) || "sí".equals(valor)
                    || "true".equals(valor)) {
                return true;
            }
            if ("n".equals(valor) || "no".equals(valor) || "false".equals(valor)) {
                return false;
            }
            System.out.println("Responde s o n.");
        }
    }

    /**
     * Lee texto no vacio.
     *
     * @param entrada lector de la entrada de consola
     * @param mensaje mensaje que acompana a la solicitud
     * @return texto introducido
     */
    private static String leerTexto(Scanner entrada, String mensaje) {
        while (true) {
            String texto = leerLinea(entrada, mensaje);
            if (!texto.isEmpty()) {
                return texto;
            }
            System.out.println("El texto no puede estar vacio.");
        }
    }

    /**
     * Lee una linea completa de la entrada de consola.
     *
     * @param entrada lector de la entrada de consola
     * @param mensaje mensaje que acompana a la solicitud
     * @return linea leida y sin espacios exteriores
     */
    private static String leerLinea(Scanner entrada, String mensaje) {
        System.out.print(mensaje);
        if (!entrada.hasNextLine()) {
            throw new FinEntradaException();
        }
        return entrada.nextLine().trim();
    }

    private static final class FinEntradaException extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }
}
