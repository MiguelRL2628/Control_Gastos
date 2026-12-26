package persistencia;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import Modelo.Gasto;
import Servicio.GestorGastos;

/**
 * Lee y escribe los archivos CSV y TXT del programa.
 *
 * @author Ernesto
 * @version 1.0
 */
public class Archivos {

    private static final String SEPARADOR = ",";

    private final Path archivoGastos;
    private final Path archivoPresupuestos;
    private final Path archivoReporte;

    /** @param carpeta Carpeta donde se guardan los archivos. */
    public Archivos(Path carpeta) {
        archivoGastos = carpeta.resolve("gastos.csv");
        archivoPresupuestos = carpeta.resolve("presupuestos.csv");
        archivoReporte = carpeta.resolve("reporte.txt");
    }

    /**
     * @param gastos Gastos que se van a guardar.
     * @throws IOException Si no se puede escribir.
     */
    public void guardarGastos(List<Gasto> gastos) throws IOException {
        List<String> lineas = new ArrayList<>();
        for (Gasto g : gastos) {
            lineas.add(String.join(SEPARADOR, g.getFecha().toString(),
                    g.getCategoria(), g.getDescripcion(),
                    String.valueOf(g.getMonto())));
        }
        escribir(archivoGastos, lineas);
    }

    /**
     * @return Gastos guardados; lista vacía si no existe el archivo.
     * @throws IOException Si no se puede leer.
     */
    public List<Gasto> cargarGastos() throws IOException {
        List<Gasto> gastos = new ArrayList<>();
        for (String linea : leer(archivoGastos)) {
            String[] datos = linea.split(SEPARADOR, -1);
            gastos.add(new Gasto(LocalDate.parse(datos[0]), datos[1],
                    datos[2], Double.parseDouble(datos[3])));
        }
        return gastos;
    }

    /**
     * @param presupuestos Límites por categoría.
     * @throws IOException Si no se puede escribir.
     */
    public void guardarPresupuestos(Map<String, Double> presupuestos)
            throws IOException {
        List<String> lineas = new ArrayList<>();
        presupuestos.forEach((categoria, limite) ->
                lineas.add(categoria + SEPARADOR + limite));
        escribir(archivoPresupuestos, lineas);
    }

    /**
     * @return Límites guardados por categoría.
     * @throws IOException Si no se puede leer.
     */
    public Map<String, Double> cargarPresupuestos() throws IOException {
        Map<String, Double> presupuestos = new HashMap<>();
        for (String linea : leer(archivoPresupuestos)) {
            String[] datos = linea.split(SEPARADOR);
            presupuestos.put(datos[0], Double.parseDouble(datos[1]));
        }
        return presupuestos;
    }

    /**
     * Genera el reporte mensual en TXT.
     *
     * @param gestor Gestor con los gastos.
     * @param mes    Mes del reporte.
     * @throws IOException Si no se puede escribir.
     */
    public void generarReporte(GestorGastos gestor, YearMonth mes)
            throws IOException {
        List<String> lineas = new ArrayList<>();
        lineas.add("RESUMEN DE GASTOS " + mes);
        for (String categoria : obtenerCategorias(gestor, mes)) {
            String alerta = gestor.superaPresupuesto(categoria, mes)
                    ? " (supera el presupuesto)" : "";
            lineas.add(String.format("%s: S/ %.2f%s", categoria,
                    gestor.calcularTotal(categoria, mes), alerta));
        }
        escribir(archivoReporte, lineas);
    }

    private Set<String> obtenerCategorias(GestorGastos gestor, YearMonth mes) {
        Set<String> categorias = new TreeSet<>();
        for (Gasto g : gestor.getGastos()) {
            if (YearMonth.from(g.getFecha()).equals(mes)) {
                categorias.add(g.getCategoria());
            }
        }
        return categorias;
    }

    private void escribir(Path archivo, List<String> lineas) throws IOException {
        Files.createDirectories(archivo.getParent());
        Files.write(archivo, lineas);
    }

    private List<String> leer(Path archivo) throws IOException {
        return Files.exists(archivo) ? Files.readAllLines(archivo) : List.of();
    }
}
