package Servicio;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.YearMonth;
import Modelo.Gasto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de la clase GestorGastos.
 *
 * @author Ernesto
 * @version 1.0
 */
class GestorGastosTest {

    private static final String COMIDA = "Comida";
    private static final LocalDate FECHA = LocalDate.of(2026, 12, 20);
    private static final YearMonth MES = YearMonth.from(FECHA);

    private GestorGastos gestor;

    @BeforeEach
    void prepararGestor() {
        gestor = new GestorGastos();
    }

    @Test
    void registrarAumentaElTotal() {
        gestor.registrar(crearGasto(12.0));
        gestor.registrar(crearGasto(8.0));

        assertEquals(20.0, gestor.calcularTotal(COMIDA, MES), 0.001);
    }

    @Test
    void deshacerQuitaElUltimoGasto() {
        gestor.registrar(crearGasto(12.0));

        assertTrue(gestor.deshacer());
        assertTrue(gestor.getGastos().isEmpty());
    }

    @Test
    void avisaCuandoSeSuperaElPresupuesto() {
        gestor.definirPresupuesto(COMIDA, 10.0);
        gestor.registrar(crearGasto(12.0));

        assertTrue(gestor.superaPresupuesto(COMIDA, MES));
    }

    @Test
    void rechazaMontoNegativo() {
        assertThrows(IllegalArgumentException.class, () -> crearGasto(-5.0));
    }

    private Gasto crearGasto(double monto) {
        return new Gasto(FECHA, COMIDA, "Almuerzo", monto);
    }
}