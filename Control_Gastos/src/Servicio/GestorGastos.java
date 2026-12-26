package Servicio;
import java.time.YearMonth;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import Modelo.Gasto;

/**
 * Administra los gastos y los presupuestos mensuales por categoría.
 *
 * @author Ernesto
 * @version 1.0
 */
public class GestorGastos {

    private final List<Gasto> gastos = new ArrayList<>();
    private final Map<String, Double> presupuestos = new HashMap<>();
    private final Deque<Gasto> historial = new ArrayDeque<>();

    /** @param gasto Gasto que se va a registrar. */
    public void registrar(Gasto gasto) {
        gastos.add(gasto);
        historial.push(gasto);
    }

    /** @return {@code true} si se deshizo el último registro. */
    public boolean deshacer() {
        if (historial.isEmpty()) {
            return false;
        }
        return gastos.remove(historial.pop());
    }

    /**
     * Elimina un gasto y reinicia el historial de deshacer.
     *
     * @param posicion Posición del gasto, desde 0.
     * @throws IndexOutOfBoundsException Si la posición no existe.
     */
    public void eliminar(int posicion) {
        gastos.remove(posicion);
        historial.clear();
    }

    /**
     * Reemplaza un gasto y reinicia el historial de deshacer.
     *
     * @param posicion Posición del gasto, desde 0.
     * @param nuevo    Gasto con los datos corregidos.
     * @throws IndexOutOfBoundsException Si la posición no existe.
     */
    public void editar(int posicion, Gasto nuevo) {
        gastos.set(posicion, nuevo);
        historial.clear();
    }

    /**
     * @param categoria Categoría a limitar.
     * @param limite    Máximo mensual en soles.
     * @throws IllegalArgumentException Si el límite no es positivo.
     */
    public void definirPresupuesto(String categoria, double limite) {
        if (limite <= 0 || categoria.contains(",")) {
            throw new IllegalArgumentException("Limite o categoria no validos");
        }
        presupuestos.put(categoria, limite);
    }

    /**
     * @param categoria Categoría consultada.
     * @param mes       Mes consultado.
     * @return Total gastado en esa categoría durante el mes.
     */
    public double calcularTotal(String categoria, YearMonth mes) {
        double total = 0;
        for (Gasto gasto : gastos) {
            if (gasto.getCategoria().equals(categoria)
                    && YearMonth.from(gasto.getFecha()).equals(mes)) {
                total += gasto.getMonto();
            }
        }
        return total;
    }

    /**
     * @param categoria Categoría consultada.
     * @param mes       Mes consultado.
     * @return {@code true} si el total supera el presupuesto definido.
     */
    public boolean superaPresupuesto(String categoria, YearMonth mes) {
        return presupuestos.containsKey(categoria)
                && calcularTotal(categoria, mes) > presupuestos.get(categoria);
    }

    /** @return Copia no modificable de los gastos. */
    public List<Gasto> getGastos() {
        return List.copyOf(gastos);
    }
    
    /** @param guardados Gastos leídos del archivo; no entran al historial. */
    public void cargar(List<Gasto> guardados) {
        gastos.addAll(guardados);
    }

    /** @return Copia no modificable de los presupuestos. */
    public Map<String, Double> getPresupuestos() {
        return Map.copyOf(presupuestos);
    }
}