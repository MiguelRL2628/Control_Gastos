package ui;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Scanner;
import Modelo.Gasto;
import persistencia.Archivos;
import persistencia.BaseDatos;
import Servicio.GestorGastos;

/**
 * Menú de consola del control de gastos.
 *
 * @author Ernesto
 * @version 1.1
 */
public class Menu {

    private static final String SALIR = "0";

    private final Scanner teclado = new Scanner(System.in);
    private final GestorGastos gestor = new GestorGastos();
    private final Archivos archivos = new Archivos(Path.of("datos"));
    private final BaseDatos baseDatos = new BaseDatos();

    /** @param args No se utilizan. */
    public static void main(String[] args) {
        new Menu().iniciar();
    }

    private void iniciar() {
        try {
            cargar();
        } catch (IOException e) {
            System.out.println("No se pudieron leer los datos");
            return;
        }
        String opcion;
        do {
            mostrarOpciones();
            opcion = teclado.nextLine().trim();
            procesar(opcion);
        } while (!opcion.equals(SALIR));
    }

    private void mostrarOpciones() {
        System.out.println("\n1. Registrar  2. Listar  3. Editar  4. Eliminar");
        System.out.println("5. Presupuesto  6. Deshacer  7. Reporte  0. Salir");
        System.out.print("Escribe el número de una opción: ");
    }

    private void procesar(String opcion) {
        try {
            switch (opcion) {
                case "1" -> registrar();
                case "2" -> listar();
                case "3" -> editar();
                case "4" -> eliminar();
                case "5" -> definirPresupuesto();
                case "6" -> deshacer();
                case "7" -> generarReporte();
                case SALIR -> System.out.println("Hasta luego");
                default -> System.out.println("Opción no válida");
            }
        } catch (NumberFormatException e) {
            System.out.println("Debes escribir un número, ej. 12.50");
        } catch (IllegalArgumentException e) {
            System.out.println("Dato no válido: " + e.getMessage());
        } catch (IndexOutOfBoundsException e) {
            System.out.println("Ese número de gasto no existe");
        } catch (IOException e) {
            System.out.println("Error al guardar el archivo");
        }
    }

    private void registrar() throws IOException {
        Gasto gasto = pedirGasto(LocalDate.now());
        gestor.registrar(gasto);
        guardar();
        System.out.println("Gasto registrado");
        avisar(gasto);
    }

    private void listar() {
        if (!hayGastos()) {
            return;
        }
        List<Gasto> gastos = gestor.getGastos();
        for (int i = 0; i < gastos.size(); i++) {
            Gasto g = gastos.get(i);
            System.out.printf("%d) %s | %s | %s | S/ %.2f%n", i + 1,
                    g.getFecha(), g.getCategoria(),
                    g.getDescripcion(), g.getMonto());
        }
    }

    private void editar() throws IOException {
        if (!hayGastos()) {
            return;
        }
        int posicion = pedirPosicion("editar");
        LocalDate fecha = gestor.getGastos().get(posicion).getFecha();
        System.out.println("Escribe los nuevos datos del gasto");
        Gasto nuevo = pedirGasto(fecha);
        gestor.editar(posicion, nuevo);
        guardar();
        System.out.println("Gasto actualizado");
        avisar(nuevo);
    }

    private void eliminar() throws IOException {
        if (!hayGastos()) {
            return;
        }
        gestor.eliminar(pedirPosicion("eliminar"));
        guardar();
        System.out.println("Gasto eliminado");
    }

    private void definirPresupuesto() throws IOException {
        String categoria = pedirCategoria();
        double limite = pedirNumero("Límite mensual en soles (ej. 200): ");
        gestor.definirPresupuesto(categoria, limite);
        guardar();
        System.out.println("Presupuesto guardado");
    }

    private void deshacer() throws IOException {
        if (gestor.deshacer()) {
            guardar();
            System.out.println("Registro deshecho");
        } else {
            System.out.println("Nada que deshacer");
        }
    }

    private void generarReporte() throws IOException {
        archivos.generarReporte(gestor, YearMonth.now());
        System.out.println("Reporte creado en datos/reporte.txt");
    }

    private Gasto pedirGasto(LocalDate fecha) {
        String categoria = pedirCategoria();
        String descripcion = pedirTexto(
                "Descripción (texto sin comas, ej. almuerzo en la universidad): ");
        double monto = pedirNumero(
                "Monto en soles (número mayor que 0, ej. 12.50): ");
        return new Gasto(fecha, categoria, descripcion, monto);
    }

    private String pedirCategoria() {
        return pedirTexto("Categoría (texto, ej. comida, transporte, estudios): ")
                .toLowerCase();
    }

    private String pedirTexto(String mensaje) {
        System.out.print(mensaje);
        return teclado.nextLine().trim();
    }

    private double pedirNumero(String mensaje) {
        return Double.parseDouble(pedirTexto(mensaje).replace(',', '.'));
    }

    private int pedirPosicion(String accion) {
        listar();
        return Integer.parseInt(pedirTexto(
                "Escribe el número de la izquierda del gasto a " + accion + ": ")) - 1;
    }

    private boolean hayGastos() {
        boolean hay = !gestor.getGastos().isEmpty();
        if (!hay) {
            System.out.println("Aún no hay gastos registrados");
        }
        return hay;
    }

    private void avisar(Gasto gasto) {
        YearMonth mes = YearMonth.from(gasto.getFecha());
        if (gestor.superaPresupuesto(gasto.getCategoria(), mes)) {
            System.out.println("¡Atención! Superaste el presupuesto");
        }
    }

    private void cargar() throws IOException {
        List<Gasto> guardados = baseDatos.cargar();
        if (guardados.isEmpty()) {
            guardados = archivos.cargarGastos();
        }
        gestor.cargar(guardados);
        archivos.cargarPresupuestos().forEach(gestor::definirPresupuesto);
    }

    private void guardar() throws IOException {
        archivos.guardarGastos(gestor.getGastos());
        archivos.guardarPresupuestos(gestor.getPresupuestos());
        baseDatos.guardar(gestor.getGastos());
    }
}
