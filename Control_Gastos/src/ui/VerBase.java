package ui;

import Modelo.Gasto;
import persistencia.BaseDatos;

/** Muestra los gastos guardados en NeoDatis. */
public class VerBase {

    /** @param args No se utilizan. */
    public static void main(String[] args) {
        for (Gasto g : new BaseDatos().cargar()) {
            System.out.println(g.getFecha() + " | " + g.getCategoria()
                    + " | " + g.getDescripcion() + " | " + g.getMonto());
        }
    }
}
