# Control de gastos con presupuesto

Programa de consola en Java para registrar gastos y avisar
cuando se supera el presupuesto mensual de una categoría.

**Autor:** Ernesto

## Funciones
- Registrar, listar, editar y eliminar gastos
- Definir presupuestos por categoría
- Deshacer el último registro
- Generar un reporte mensual en TXT

## Estructuras de datos
- **ArrayList:** lista de gastos
- **HashMap:** presupuesto por categoría
- **ArrayDeque:** pila para deshacer

## Organización
- `modelo`: clase Gasto
- `servicio`: clase GestorGastos
- `persistencia`: clase Archivos
- `ui`: clase Menu
- `test`: pruebas con JUnit 5

## Ejecución
1. Importar el proyecto en Eclipse (Java 17 o superior).
2. Abrir `Menu.java` y elegir **Run As > Java Application**.

## Base de datos
- **NeoDatis:** guarda los gastos como objetos Java
- Librería incluida en la carpeta `lib`

## Pruebas
Abrir `GestorGastosTest.java` y elegir **Run As > JUnit Test**.

## Archivos generados (carpeta `datos`)
- `gastos.csv` y `presupuestos.csv`: datos guardados
- `reporte.txt`: resumen del mes