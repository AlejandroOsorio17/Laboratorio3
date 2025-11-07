package servicios;

import entidades.CambioTemperatura;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.*;

//Clase de servicios que procesa los datos de temperatura.

public class CambioTemperaturaServicio {

    // Carga los datos del archivo CSV y los convierte en objetos CambioTemperatura
    public static List<CambioTemperatura> getDatos(String nombreArchivo) {
        DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        try (Stream<String> lineas = Files.lines(Paths.get(nombreArchivo))) {
            return lineas.skip(1)
                    .map(linea -> linea.split(","))
                    .map(textos -> new CambioTemperatura(
                            textos[0].trim(),
                            LocalDate.parse(textos[1].trim(), formatoFecha),
                            Double.parseDouble(textos[2].trim())
                    ))
                    .collect(Collectors.toList());
        } catch (Exception ex) {
            System.out.println(ex);
            return Collections.emptyList();
        }
    }

    // Obtiene una lista con los nombres de todas las ciudades únicas
    public static List<String> getCiudades(List<CambioTemperatura> datos) {
        return datos.stream()
                .map(CambioTemperatura::getCiudad)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    // Filtra los registros por ciudad y rango de fechas
    public static List<CambioTemperatura> filtrar(List<CambioTemperatura> datos, String ciudad, LocalDate desde, LocalDate hasta) {
        return datos.stream()
                .filter(item -> item.getCiudad().equalsIgnoreCase(ciudad))
                .filter(item -> !item.getFecha().isBefore(desde) && !item.getFecha().isAfter(hasta))
                .collect(Collectors.toList());
    }

    // Devuelve un mapa de fecha-temperatura
    public static Map<LocalDate, Double> extraerDatosGrafica(List<CambioTemperatura> datos) {
        return datos.stream()
                .collect(Collectors.toMap(
                        CambioTemperatura::getFecha,
                        CambioTemperatura::getTemperatura,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }

    // Calcula el promedio de temperatura de una ciudad entre dos fechas
    public static double getPromedioCiudad(List<CambioTemperatura> datos,
                                           String ciudad, LocalDate desde, LocalDate hasta) {
        var filtrados = filtrar(datos, ciudad, desde, hasta);
        var temperaturas = filtrados.stream()
                .mapToDouble(CambioTemperatura::getTemperatura)
                .toArray();
        return temperaturas.length == 0 ? 0 :
                Arrays.stream(temperaturas).average().orElse(0);
    }

    // Obtiene la ciudad más caliente y más fría en una fecha específica
    public static Map<String, CambioTemperatura> getExtremosEnFecha(List<CambioTemperatura> datos, LocalDate fecha) {
        var enFecha = datos.stream()
                .filter(d -> d.getFecha().equals(fecha))
                .collect(Collectors.toList());
        if (enFecha.isEmpty()) {
            return Collections.emptyMap();
        }
        var max = enFecha.stream().max(Comparator.comparingDouble(CambioTemperatura::getTemperatura)).orElse(null);
        var min = enFecha.stream().min(Comparator.comparingDouble(CambioTemperatura::getTemperatura)).orElse(null);

        Map<String, CambioTemperatura> resultado = new LinkedHashMap<>();
        resultado.put("Más caliente", max);
        resultado.put("Más fría", min);
        return resultado;
    }
}
