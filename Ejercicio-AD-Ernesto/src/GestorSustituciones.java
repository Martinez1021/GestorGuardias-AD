import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class GestorSustituciones {

    private static final String RUTA_BASE = "C:\\ejemplos";
    private static final String NOMBRE_ARCHIVO_CONTROL = "sustituciones_control.csv";
    private static final String RUTA_CONTROL = Paths.get(RUTA_BASE, NOMBRE_ARCHIVO_CONTROL).toString();
    private static final String ENCABEZADO_CONTROL = "Profesor Sustituto,Fecha/Hora,Total Acumulado\n";

    private static final Map<String, Integer> MAPA_DIAS = Map.of(
            "LUNES", 0, "MARTES", 1, "MIERCOLES", 2, "JUEVES", 3, "VIERNES", 4
    );
    private static final Map<String, Integer> MAPA_HORAS = Map.of(
            "1ª", 0, "2ª", 1, "3ª", 2, "4ª", 3, "5ª", 4, "6ª", 5
    );

    public boolean existeProfesor(String nombreProfesor) {
        String archivoNombre = nombreProfesor.toLowerCase() + ".csv";
        String rutaArchivo = Paths.get(RUTA_BASE, archivoNombre).toString();
        return Files.exists(Paths.get(rutaArchivo));
    }

    public Map<String, Integer> obtenerSustituciones() {
        Map<String, Integer> totales = new HashMap<>();
        if (!Files.exists(Paths.get(RUTA_CONTROL))) {
            return totales;
        }

        try (BufferedReader lector = new BufferedReader(new FileReader(RUTA_CONTROL))) {
            lector.readLine();
            String linea;
            while ((linea = lector.readLine()) != null) {
                String[] datos = linea.split(",");
                if (datos.length >= 3) {
                    String nombre = datos[0].trim();
                    try {
                        int total = Integer.parseInt(datos[2].trim());
                        totales.put(formatearNombre(nombre), total);
                    } catch (NumberFormatException e) {
                        // Saltamos la línea si el número es inválido
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("¡Alerta! Fallo al cargar el historial: " + e.getMessage());
        }
        return totales;
    }

    public List<Profesor> generarSustitutos(String profFalta, String dia, String hora) {
        String diaUpper = dia.toUpperCase();
        String horaUpper = hora.toUpperCase();

        if (!MAPA_DIAS.containsKey(diaUpper) || !MAPA_HORAS.containsKey(horaUpper)) {
            return Collections.emptyList();
        }

        int indiceDia = MAPA_DIAS.get(diaUpper);
        int indiceHora = MAPA_HORAS.get(horaUpper);

        Map<String, Integer> acumulados = obtenerSustituciones();
        List<Profesor> listaCandidatos = new ArrayList<>();
        String profFaltaFormat = formatearNombre(profFalta);

        File carpeta = new File(RUTA_BASE);
        File[] archivosHorario = carpeta.listFiles((dir, nombre) ->
                nombre.toLowerCase().endsWith(".csv") && !nombre.equals(NOMBRE_ARCHIVO_CONTROL));

        if (archivosHorario == null || archivosHorario.length == 0) {
            System.err.println("❌ Error de configuración: No se encontraron archivos de horarios en la ruta (" + RUTA_BASE + ")");
            return Collections.emptyList();
        }

        for (File archivo : archivosHorario) {
            String nombreArchivo = archivo.getName().replace(".csv", "");
            String nombreProfesor = formatearNombre(nombreArchivo);

            if (nombreProfesor.equals(profFaltaFormat)) {
                continue;
            }

            try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
                String linea;
                int filaActual = 0;

                while ((linea = br.readLine()) != null && filaActual <= indiceDia) {
                    if (filaActual == indiceDia) {
                        String[] columnas = linea.split(",");

                        if (columnas.length > indiceHora) {
                            String actividad = columnas[indiceHora].trim().toUpperCase();

                            if (actividad.equals("LIBRE") || actividad.equals("GUARDIA") || actividad.contains("ED") || actividad.contains("SX")) {
                                int total = acumulados.getOrDefault(nombreProfesor, 0);
                                listaCandidatos.add(new Profesor(nombreProfesor, total));
                            }
                        }
                        break;
                    }
                    filaActual++;
                }

            } catch (IOException e) {
                System.err.println("Problema al leer el horario de " + nombreProfesor + ". Ignorando: " + e.getMessage());
            }
        }

        Collections.sort(listaCandidatos);
        return listaCandidatos;
    }

    public void registrarSustitucion(String nombreSustituto, String diaAusente, String horaAusente) {
        String nombre = formatearNombre(nombreSustituto);
        Map<String, Integer> acumulados = obtenerSustituciones();
        int nuevoTotal = acumulados.getOrDefault(nombre, 0) + 1;

        String momento = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                + " (" + formatearNombre(diaAusente) + " " + horaAusente + ")";

        String registroNuevo = String.format("%s,%s,%d\n", nombre, momento, nuevoTotal);
        boolean existeArchivo = Files.exists(Paths.get(RUTA_CONTROL));

        try (PrintWriter escritor = new PrintWriter(new FileWriter(RUTA_CONTROL, true))) {
            if (!existeArchivo) {
                escritor.write(ENCABEZADO_CONTROL);
            }
            escritor.write(registroNuevo);
            System.out.println("🎉 ¡Éxito! Sustitución GUARDADA para " + nombre + ".");
            System.out.println("📝 Total de servicios acumulados: " + nuevoTotal);
        } catch (IOException e) {
            System.err.println("Error grave: No se pudo escribir en el archivo de control: " + e.getMessage());
        }
    }

    public void mostrarRanking() {
        Map<String, Integer> acumulados = obtenerSustituciones();

        if (acumulados.isEmpty()) {
            System.out.println("El historial está vacío. No hay servicios de guardia registrados.");
            return;
        }

        List<Profesor> listaRanking = new ArrayList<>();
        acumulados.forEach((nombre, total) -> listaRanking.add(new Profesor(nombre, total)));

        listaRanking.sort(Comparator.comparing(Profesor::getNumSustituciones).reversed());

        System.out.println("\n=== 🏆 Top Profesores con Más Carga de Sustituciones ===");
        System.out.println("   (De mayor a menor cantidad de servicios)");
        for (int i = 0; i < listaRanking.size(); i++) {
            System.out.printf("%d. %s\n", i + 1, listaRanking.get(i));
        }
        System.out.println("=======================================================\n");
    }

    public void consultarProfesor(String nombreProfesor) {
        String nombre = formatearNombre(nombreProfesor);
        Map<String, Integer> acumulados = obtenerSustituciones();
        int total = acumulados.getOrDefault(nombre, 0);

        System.out.println("\n--- Resumen de Sustituciones ---");
        System.out.printf("El profesor %s ha cubierto un total de %d clases.\n", nombre, total);
        System.out.println("--------------------------------\n");
    }

    public String formatearNombre(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
    }
}