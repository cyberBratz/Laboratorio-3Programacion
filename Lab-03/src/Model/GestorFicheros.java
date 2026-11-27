package Model;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.text.Normalizer;
import java.util.Locale;

/**
 * Operaciones de lectura y escritura de pacientes y salas de espera.
 */
public final class GestorFicheros {
    private GestorFicheros() {
    }

    /**
     * Guarda la sala completa mediante serializacion de objetos.
     *
     * @param sala sala que se guarda
     * @param fichero ruta del fichero binario
     * @throws IOException si no se puede escribir el fichero
     */
    public static void guardarSala(SalaDeEspera sala, Path fichero) throws IOException {
        if (sala == null || fichero == null) {
            throw new IllegalArgumentException("La sala y la ruta son obligatorias.");
        }
        crearCarpetaPadre(fichero);
        try (ObjectOutputStream salida = new ObjectOutputStream(
                new FileOutputStream(fichero.toFile()))) {
            salida.writeObject(sala);
        }
    }

    /**
     * Carga una sala serializada.
     *
     * @param fichero ruta del fichero binario
     * @return sala restaurada
     * @throws IOException si el fichero no existe o su contenido no es valido
     * @throws ClassNotFoundException si no esta disponible una clase serializada
     */
    public static SalaDeEspera cargarSala(Path fichero)
            throws IOException, ClassNotFoundException {
        if (fichero == null) {
            throw new IllegalArgumentException("La ruta del fichero es obligatoria.");
        }
        try (ObjectInputStream entrada = new ObjectInputStream(
                new FileInputStream(fichero.toFile()))) {
            Object objeto = entrada.readObject();
            if (!(objeto instanceof SalaDeEspera)) {
                throw new IOException("El fichero no contiene una sala de espera.");
            }
            SalaDeEspera sala = (SalaDeEspera) objeto;
            sala.actualizarSecuenciaIds();
            return sala;
        }
    }

    /**
     * Lee pacientes de texto y los incorpora a la sala.
     *
     * <p>Formato por linea: CATEGORIA|nombre|edad|alergia|datos especificos.
     * Ginecologia tiene dos datos especificos (primer hijo y diabetes); las
     * demas categorias tienen uno. Los booleanos aceptan si/no o true/false.</p>
     *
     * @param fichero ruta del fichero de entrada
     * @param sala sala a la que se añaden los pacientes
     * @return numero de pacientes cargados
     * @throws IOException si una linea esta mal formada o falla la lectura
     * @throws SalaLlenaException si los pacientes no caben en la sala
     */
    public static int cargarPacientesTexto(Path fichero, SalaDeEspera sala)
            throws IOException, SalaLlenaException {
        if (fichero == null || sala == null) {
            throw new IllegalArgumentException("La ruta y la sala son obligatorias.");
        }

        Pacientes[] nuevos = new Pacientes[SalaDeEspera.CAPACIDAD_MAXIMA];
        int cantidad = 0;
        try (BufferedReader entrada = new BufferedReader(
                new InputStreamReader(new FileInputStream(fichero.toFile()),
                        StandardCharsets.UTF_8))) {
            String linea;
            int numeroLinea = 0;
            while ((linea = entrada.readLine()) != null) {
                numeroLinea++;
                String contenido = linea.trim();
                if (contenido.isEmpty() || contenido.startsWith("#")) {
                    continue;
                }
                if (cantidad == nuevos.length) {
                    throw new IOException("El fichero supera la capacidad de "
                            + SalaDeEspera.CAPACIDAD_MAXIMA + " pacientes.");
                }
                try {
                    nuevos[cantidad] = pacienteDesdeLinea(contenido);
                    cantidad++;
                } catch (IllegalArgumentException e) {
                    throw new IOException("Error en la linea " + numeroLinea
                            + ": " + e.getMessage(), e);
                }
            }
        }

        if (sala.getNumeroPacientes() + cantidad > SalaDeEspera.CAPACIDAD_MAXIMA) {
            throw new SalaLlenaException();
        }
        for (int i = 0; i < cantidad; i++) {
            sala.anadirPaciente(nuevos[i]);
        }
        return cantidad;
    }

    /**
     * Añade al fichero de texto los datos del paciente atendido.
     *
     * @param paciente paciente que sale de la sala
     * @param fichero ruta del fichero de salida
     * @throws IOException si no se puede escribir el fichero
     */
    public static void guardarPacienteAtendido(Pacientes paciente, Path fichero)
            throws IOException {
        if (paciente == null || fichero == null) {
            throw new IllegalArgumentException("El paciente y la ruta son obligatorios.");
        }
        crearCarpetaPadre(fichero);
        try (BufferedWriter salida = Files.newBufferedWriter(fichero,
                StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            salida.write(paciente.toString());
            salida.newLine();
            salida.write("----------------------------------------");
            salida.newLine();
        }
    }

    /**
     * Construye un paciente a partir de una linea del fichero de entrada.
     *
     * @param linea linea separada por barras verticales
     * @return paciente creado
     */
    private static Pacientes pacienteDesdeLinea(String linea) {
        String[] campos = linea.split("\\|", 6);
        if (campos.length < 5) {
            throw new IllegalArgumentException(
                    "se esperaban al menos cinco campos separados por '|'.");
        }

        String categoria = normalizar(campos[0]);
        String nombre = campos[1].trim();
        int edad = Integer.parseInt(campos[2].trim());
        boolean alergia = leerBooleano(campos[3]);

        if ("ginecologia".equals(categoria)) {
            if (campos.length != 6) {
                throw new IllegalArgumentException(
                        "Ginecologia requiere primer hijo y diabetes gestacional.");
            }
            return new Ginecologia(nombre, edad, alergia,
                    leerBooleano(campos[4]), leerBooleano(campos[5]));
        }
        if ("traumatologia".equals(categoria)) {
            if (campos.length != 5) {
                throw new IllegalArgumentException("Traumatologia requiere la zona lesionada.");
            }
            return new Traumatologia(nombre, edad, alergia, campos[4]);
        }
        if ("cardiologia".equals(categoria)) {
            if (campos.length != 5) {
                throw new IllegalArgumentException(
                        "Cardiologia requiere los minutos desde los sintomas.");
            }
            return new Cardiologia(nombre, edad, alergia, Integer.parseInt(campos[4].trim()));
        }
        if ("otros".equals(categoria)) {
            if (campos.length != 5) {
                throw new IllegalArgumentException("Otros requiere una explicacion breve.");
            }
            return new Otros(nombre, edad, alergia, campos[4]);
        }
        throw new IllegalArgumentException("Especialidad desconocida: " + campos[0] + ".");
    }

    /**
     * Convierte las representaciones textuales admitidas a un booleano.
     *
     * @param valor texto a convertir
     * @return valor booleano
     */
    private static boolean leerBooleano(String valor) {
        String normalizado = normalizar(valor);
        if ("si".equals(normalizado) || "true".equals(normalizado) || "1".equals(normalizado)) {
            return true;
        }
        if ("no".equals(normalizado) || "false".equals(normalizado) || "0".equals(normalizado)) {
            return false;
        }
        throw new IllegalArgumentException("valor booleano no valido: " + valor + ".");
    }

    /**
     * Quita acentos y normaliza mayusculas para comparar categorias.
     *
     * @param texto texto que se normaliza
     * @return texto normalizado
     */
    private static String normalizar(String texto) {
        return Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }

    /**
     * Crea la carpeta que contiene el fichero si todavia no existe.
     *
     * @param fichero fichero cuyo directorio padre se prepara
     * @throws IOException si no se puede crear el directorio
     */
    private static void crearCarpetaPadre(Path fichero) throws IOException {
        Path padre = fichero.toAbsolutePath().getParent();
        if (padre != null) {
            Files.createDirectories(padre);
        }
    }
}
