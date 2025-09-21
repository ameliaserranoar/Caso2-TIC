import java.io.*;
import java.util.*;

public class SimuladorEjecucion {
    private List<Proceso> procesos;
    private Queue<Proceso> colaProcesos;
    private int numMarcosTotales;
    private boolean[] marcosLibres;
    private long tiempoActual;
    
    public SimuladorEjecucion() {
        this.procesos = new ArrayList<>();
        this.colaProcesos = new LinkedList<>();
        this.tiempoActual = 0;
    }
    
    public void simular(int numProcesos, int numMarcos) throws IOException {
        this.numMarcosTotales = numMarcos;
        this.marcosLibres = new boolean[numMarcos];
        Arrays.fill(marcosLibres, true);
        
        // Inicializar procesos
        inicializarProcesos(numProcesos);
        
        // Asignar marcos inicialmente
        asignarMarcosIniciales();
        
        // Ejecutar simulación
        ejecutarSimulacion();
        
        // Mostrar estadísticas
        mostrarEstadisticas();
    }
    
    private void inicializarProcesos(int numProcesos) throws IOException {
        for (int i = 0; i < numProcesos; i++) {
            String nombreArchivo = "proc" + i + ".txt";
            Proceso proceso = new Proceso(i, nombreArchivo);
            procesos.add(proceso);
            colaProcesos.offer(proceso);
        }
        
        System.out.println("Inicializados " + numProcesos + " procesos");
    }
    
    private void asignarMarcosIniciales() {
        int marcosPorProceso = numMarcosTotales / procesos.size();
        int marcoActual = 0;
        
        for (Proceso proceso : procesos) {
            List<Integer> marcosAsignados = new ArrayList<>();
            for (int i = 0; i < marcosPorProceso; i++) {
                marcosAsignados.add(marcoActual);
                marcosLibres[marcoActual] = false;
                System.out.println("Proceso " + proceso.getId() + ": recibe marco " + marcoActual);
                marcoActual++;
            }
            proceso.asignarMarcos(marcosAsignados);
        }
    }
    
    private void ejecutarSimulacion() {
        System.out.println("\nIniciando simulación...\n");
        
        while (!colaProcesos.isEmpty()) {
            Proceso procesoActual = colaProcesos.poll();
            tiempoActual++;
            
            System.out.println("Turno proc: " + procesoActual.getId());
            
            // Si el proceso está esperando por un fallo de página, resolver y continuar
            if (procesoActual.isEsperandoFallo()) {
                procesoActual.setEsperandoFallo(false);
                System.out.println("PROC " + procesoActual.getId() + " resolviendo fallo pendiente");
                // Volver a insertar en la cola para procesar la misma dirección
                colaProcesos.offer(procesoActual);
                continue;
            }
            
            if (!procesoActual.tieneReferencias()) {
                // El proceso terminó, reasignar marcos
                System.out.println("========================");
                System.out.println("Termino proc: " + procesoActual.getId());
                System.out.println("========================");
                reasignarMarcos(procesoActual);
                continue;
            }
            
            // Procesar siguiente dirección virtual
            int referenciaActual = procesoActual.getSiguienteDireccionVirtual();
            int paginaVirtual = procesoActual.obtenerPaginaVirtual(referenciaActual);
            
            System.out.println("PROC " + procesoActual.getId() + " analizando linea_: " + procesoActual.getPosicionActual());
            
            procesoActual.registrarReferencia();
            
            if (procesoActual.paginaCargada(paginaVirtual)) {
                // Acierto - actualizar tiempo de acceso
                procesoActual.registrarAcierto();
                procesoActual.actualizarTiempoAcceso(paginaVirtual, tiempoActual);
                System.out.println("PROC " + procesoActual.getId() + " hits: " + procesoActual.getAciertos());
                procesoActual.avanzarPosicion();
            } else {
                // Fallo de página
                procesoActual.registrarFallo();
                System.out.println("PROC " + procesoActual.getId() + " falla de pag: " + paginaVirtual);
                resolverFalloPagina(procesoActual, paginaVirtual);
                procesoActual.setEsperandoFallo(true);
            }
            
            System.out.println("PROC " + procesoActual.getId() + " envejecimiento");
            
            // Volver a insertar en la cola si aún tiene referencias
            if (procesoActual.tieneReferencias() || procesoActual.isEsperandoFallo()) {
                colaProcesos.offer(procesoActual);
            } else {
                // Proceso terminó
                System.out.println("========================");
                System.out.println("Termino proc: " + procesoActual.getId());
                System.out.println("========================");
                reasignarMarcos(procesoActual);
            }
        }
        
        System.out.println("Simulación completada\n");
    }
    
    private void resolverFalloPagina(Proceso proceso, int paginaVirtual) {
        if (proceso.tieneMarcoLibre()) {
            // Hay marco libre - solo acceso a SWAP
            proceso.registrarAccesoSwap();
            
            // Buscar primer marco disponible
            List<Integer> marcosAsignados = proceso.getMarcosAsignados();
            for (int marco : marcosAsignados) {
                if (!estaMarcoOcupado(marco, proceso)) {
                    proceso.cargarPagina(paginaVirtual, marco, tiempoActual);
                    break;
                }
            }
        } else {
            // Todos los marcos están ocupados - necesario reemplazo (algoritmo LRU)
            proceso.registrarAccesoSwapDoble(); // Escribir página vieja y leer nueva
            
            int paginaLRU = proceso.encontrarPaginaLRU();
            int marcoLRU = proceso.obtenerMarcoFisico(paginaLRU);
            
            // Reemplazar página LRU
            proceso.liberarPagina(paginaLRU);
            proceso.cargarPagina(paginaVirtual, marcoLRU, tiempoActual);
        }
    }
    
    private boolean estaMarcoOcupado(int marco, Proceso proceso) {
        // Recorrer todas las páginas cargadas del proceso
        for (int pagina = 0; pagina < proceso.getNumPaginasVirtuales(); pagina++) {
            if (proceso.paginaCargada(pagina) && proceso.obtenerMarcoFisico(pagina) == marco) {
                return true;
            }
        }
        return false;
    }
    
    private boolean estaMarcoLibre(int marco, Proceso proceso) {
        // Un marco está libre si no está siendo usado por ninguna página del proceso
        for (int i = 0; i < proceso.numPaginasVirtuales; i++) {
            if (proceso.paginaCargada(i) && proceso.obtenerMarcoFisico(i) == marco) {
                return false;
            }
        }
        return true;
    }
    
    private void reasignarMarcos(Proceso procesoTerminado) {
        List<Integer> marcosLiberados = procesoTerminado.getMarcosAsignados();
        
        // Liberar marcos del proceso terminado
        for (int marco : marcosLiberados) {
            System.out.println("PROC " + procesoTerminado.getId() + " removiendo marco: " + marco);
        }
        
        if (colaProcesos.isEmpty()) {
            return; // No hay más procesos en ejecución
        }
        
        // Encontrar proceso con mayor número de fallos
        Proceso procesoConMasFallos = null;
        int maxFallos = -1;
        
        for (Proceso proc : colaProcesos) {
            if (proc.getFallosPagina() > maxFallos) {
                maxFallos = proc.getFallosPagina();
                procesoConMasFallos = proc;
            }
        }
        
        if (procesoConMasFallos != null) {
            for (int marco : marcosLiberados) {
                System.out.println("PROC " + procesoConMasFallos.getId() + " asignando marco nuevo " + marco);
            }
            procesoConMasFallos.agregarMarcos(marcosLiberados);
        }
        
        procesoTerminado.liberarMarcos();
    }
    
    private void mostrarEstadisticas() {
        System.out.println("=== ESTADÍSTICAS FINALES ===\n");
        
        for (Proceso proceso : procesos) {
            System.out.println("Proceso: " + proceso.getId());
            System.out.println("- Num referencias: " + proceso.getTotalReferencias());
            System.out.println("- Fallas: " + proceso.getFallosPagina());
            System.out.println("- Hits: " + proceso.getAciertos());
            System.out.println("- SWAP: " + proceso.getAccesosSwap());
            System.out.printf("- Tasa fallas: %.4f%n", proceso.getTasaFallos());
            System.out.printf("- Tasa éxito: %.4f%n", proceso.getTasaExito());
            System.out.println();
        }
    }
}