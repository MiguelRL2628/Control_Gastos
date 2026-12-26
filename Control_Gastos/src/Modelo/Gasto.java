package Modelo;
import java.time.LocalDate;

/**
 * Representa un gasto con su fecha, categoría, descripción y monto.
 *
 * @author Ernesto
 * @version 1.0
 */
public class Gasto {

    private static final String SEPARADOR_CSV = ",";

    private final LocalDate fecha;
    private final String categoria;
    private final String descripcion;
    private final double monto;

    /**
     * Crea un gasto después de validar sus datos.
     *
     * @param fecha       Día en que se realizó el gasto.
     * @param categoria   Tipo de gasto (no vacía y sin comas).
     * @param descripcion Detalle del gasto (sin comas).
     * @param monto       Importe en soles (mayor que cero).
     * @throws IllegalArgumentException Si algún dato no es válido.
     */
    public Gasto(LocalDate fecha, String categoria,
                 String descripcion, double monto) {
        validarMonto(monto);
        validarCategoria(categoria);
        validarTexto(categoria);
        validarTexto(descripcion);

        this.fecha = fecha;
        this.categoria = categoria;
        this.descripcion = descripcion;
        this.monto = monto;
    }

    /** @return La fecha del gasto. */
    public LocalDate getFecha() {
        return fecha;
    }

    /** @return La categoría del gasto. */
    public String getCategoria() {
        return categoria;
    }

    /** @return La descripción del gasto. */
    public String getDescripcion() {
        return descripcion;
    }

    /** @return El monto del gasto en soles. */
    public double getMonto() {
        return monto;
    }

    private void validarMonto(double monto) {
        if (monto <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor que cero");
        }
    }

    private void validarCategoria(String categoria) {
        if (categoria.isBlank()) {
            throw new IllegalArgumentException("La categoría está vacía");
        }
    }

    private void validarTexto(String texto) {
        if (texto.contains(SEPARADOR_CSV)) {
            throw new IllegalArgumentException("No se permiten comas");
        }
    }
}