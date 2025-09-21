import java.io.*;
import java.util.*;

public class SimuladorMemoriaVirtual {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("=== Simulador de Memoria Virtual ===");
        System.out.println("Opción 1: Generación de referencias");
        System.out.println("Opción 2: Simulación de ejecución");
        System.out.print("Seleccione una opción (1 o 2): ");
        
        int opcion = scanner.nextInt();
        
        switch (opcion) {
            case 1:
                ejecutarOpcion1(scanner);
                break;
            case 2:
                ejecutarOpcion2(scanner);
                break;
            default:
                System.out.println("Opción inválida");
        }
        
        scanner.close();
    }
    
    private static void ejecutarOpcion1(Scanner scanner) {
        System.out.print("Ingrese el archivo de configuración: ");
        String archivoConfig = scanner.next();
        
        try {
            GeneradorReferencias generador = new GeneradorReferencias();
            generador.generarReferenciasDesdeArchivo(archivoConfig);
            System.out.println("Referencias generadas exitosamente");
        } catch (Exception e) {
            System.err.println("Error al generar referencias: " + e.getMessage());
        }
    }
    
    private static void ejecutarOpcion2(Scanner scanner) {
        System.out.print("Ingrese el número de procesos: ");
        int numProcesos = scanner.nextInt();
        
        System.out.print("Ingrese el número de marcos totales: ");
        int numMarcos = scanner.nextInt();
        
        // Verificar que el número de marcos es múltiplo del número de procesos
        if (numMarcos % numProcesos != 0) {
            System.err.println("El número de marcos debe ser múltiplo del número de procesos");
            return;
        }
        
        try {
            SimuladorEjecucion simulador = new SimuladorEjecucion();
            simulador.simular(numProcesos, numMarcos);
        } catch (Exception e) {
            System.err.println("Error en la simulación: " + e.getMessage());
        }
    }
}
