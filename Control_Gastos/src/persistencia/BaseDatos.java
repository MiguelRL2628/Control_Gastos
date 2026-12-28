package persistencia;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import Modelo.Gasto;
import org.neodatis.odb.ODB;
import org.neodatis.odb.ODBFactory;

/**
 * Guarda y recupera los gastos con NeoDatis.
 *
 * @author Ernesto
 * @version 1.0
 */
public class BaseDatos {

    private static final String CARPETA = "datos";
    private static final String RUTA = CARPETA + "/gastos.neodatis";

    /** @param gastos Lista que reemplaza el contenido guardado. */
    public void guardar(List<Gasto> gastos) {
        ODB odb = abrir();
        try {
            for (GastoBD anterior : odb.<GastoBD>getObjects(GastoBD.class)) {
                odb.delete(anterior);
            }
            for (Gasto gasto : gastos) {
                odb.store(new GastoBD(gasto));
            }
        } finally {
            odb.close();
        }
    }

    /** @return Gastos almacenados en la base de datos. */
    public List<Gasto> cargar() {
        ODB odb = abrir();
        try {
            List<Gasto> gastos = new ArrayList<>();
            for (GastoBD guardado : odb.<GastoBD>getObjects(GastoBD.class)) {
                gastos.add(guardado.aGasto());
            }
            return gastos;
        } finally {
            odb.close();
        }
    }

    private ODB abrir() {
        new File(CARPETA).mkdirs();
        return ODBFactory.open(RUTA);
    }
}
