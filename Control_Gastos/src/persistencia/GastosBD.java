package persistencia;

import java.time.LocalDate;
import Modelo.Gasto;

/**
 * Versión de un gasto que se almacena en NeoDatis.
 * La fecha se guarda como texto.
 *
 * @author Ernesto
 * @version 1.0
 */
class GastoBD {

    private String fecha;
    private String categoria;
    private String descripcion;
    private double monto;

    /** @param gasto Gasto que se va a almacenar. */
    GastoBD(Gasto gasto) {
        fecha = gasto.getFecha().toString();
        categoria = gasto.getCategoria();
        descripcion = gasto.getDescripcion();
        monto = gasto.getMonto();
    }

    /** @return El gasto reconstruido desde la base de datos. */
    Gasto aGasto() {
        return new Gasto(LocalDate.parse(fecha), categoria, descripcion, monto);
    }
}