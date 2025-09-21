import java.io.*;
import java.util.*;

public class Proceso {
    private int id;
    private int tamanoPagina;
    private int numFilas;
    private int numColumnas;
    private int numReferencias;
    public int numPaginasVirtuales;
    private List<Integer> direccionesVirtuales;
    private Map<Integer, Marco> tablaPaginas; // página virtual -> marco físico
    private List<Integer> marcosAsignados;
    private int posicionActual;
    private boolean esperandoFallo; // true si está esperando por un fallo de página
    
    // Estadísticas
    private int totalReferencias;
    private int fallosPagina;
    private int accesosSwap;
    private int aciertos;
    
    public Proceso(int id, String nombreArchivo) throws IOException {
        this.id = id;
        this.direccionesVirtuales = new ArrayList<>();
        this.tablaPaginas = new HashMap<>();
        this.marcosAsignados = new ArrayList<>();
        this.posicionActual = 0;
        this.esperandoFallo = false;
        
        // Estadísticas
        this.totalReferencias = 0;
        this.fallosPagina = 0;
        this.accesosSwap = 0;
        this.aciertos = 0;
        
        cargarDatos(nombreArchivo);
    }
    
    private void cargarDatos(String nombreArchivo) throws IOException {
        System.out.println("PROC " + id + " == Leyendo archivo de configuración ==");
        BufferedReader reader = new BufferedReader(new FileReader(nombreArchivo));
        
        this.tamanoPagina = Integer.parseInt(reader.readLine().split("=")[1]);
        System.out.println("PROC " + id + "leyendo TP. Tam Páginas: " + tamanoPagina);
        
        this.numFilas = Integer.parseInt(reader.readLine().split("=")[1]);
        System.out.println("PROC " + id + "leyendo NF. Num Filas: " + numFilas);
        
        this.numColumnas = Integer.parseInt(reader.readLine().split("=")[1]);
        System.out.println("PROC " + id + "leyendo NC. Num Cols: " + numColumnas);
        
        this.numReferencias = Integer.parseInt(reader.readLine().split("=")[1]);
        System.out.println("PROC " + id + "leyendo NR. Num Referencias: " + numReferencias);
        
        this.numPaginasVirtuales = Integer.parseInt(reader.readLine().split("=")[1]);
        System.out.println("PROC " + id + "leyendo NP. Num Paginas: " + numPaginasVirtuales);
        
        String linea;
        while ((linea = reader.readLine()) != null) {
            direccionesVirtuales.add(Integer.parseInt(linea.trim()));
        
        // Si la línea contiene una lista separada por comas (por ejemplo, TAMS=4,8)
        if (linea.contains(",")) {
            String[] valores = linea.trim().split(",");
            for (String valor : valores) {
            direccionesVirtuales.add(Integer.parseInt(valor.trim()));
            }
        } else if (!linea.trim().isEmpty()) {
            direccionesVirtuales.add(Integer.parseInt(linea.trim()));
        }        }
        reader.close();
        System.out.println("PROC " + id + "== Terminó de leer archivo de configuración ==");
    }
    
    public boolean tieneReferencias() {
        return posicionActual < direccionesVirtuales.size();
    }
    
    public int getSiguienteDireccionVirtual() {
        if (!tieneReferencias()) {
            return -1;
        }
        return direccionesVirtuales.get(posicionActual);
    }
    
    public void avanzarPosicion() {
        posicionActual++;
    }
    
    public int obtenerPaginaVirtual(int direccionVirtual) {
        return direccionVirtual / tamanoPagina;
    }
    
    public boolean paginaCargada(int paginaVirtual) {
        return tablaPaginas.containsKey(paginaVirtual) && tablaPaginas.get(paginaVirtual) != null;
    }
    
    public void cargarPagina(int paginaVirtual, int marcoFisico, long tiempo) {
        Marco marco = new Marco(marcoFisico, tiempo);
        tablaPaginas.put(paginaVirtual, marco);
    }
    
    public void actualizarTiempoAcceso(int paginaVirtual, long tiempo) {
        if (tablaPaginas.containsKey(paginaVirtual)) {
            tablaPaginas.get(paginaVirtual).setUltimoAcceso(tiempo);
        }
    }
    
    public int obtenerMarcoFisico(int paginaVirtual) {
        Marco marco = tablaPaginas.get(paginaVirtual);
        return marco != null ? marco.getMarcoFisico() : -1;
    }
    
    public void liberarPagina(int paginaVirtual) {
        tablaPaginas.remove(paginaVirtual);
    }
    
    // Encontrar la página menos recientemente usada (LRU)
    public int encontrarPaginaLRU() {
        if (tablaPaginas.isEmpty()) {
            return -1;
        }
        
        int paginaLRU = -1;
        long tiempoMenor = Long.MAX_VALUE;
        
        for (Map.Entry<Integer, Marco> entry : tablaPaginas.entrySet()) {
            if (entry.getValue().getUltimoAcceso() < tiempoMenor) {
                tiempoMenor = entry.getValue().getUltimoAcceso();
                paginaLRU = entry.getKey();
            }
        }
        
        return paginaLRU;
    }
    
    public boolean tieneMarcoLibre() {
        return tablaPaginas.size() < marcosAsignados.size();
    }
    
    public void asignarMarcos(List<Integer> marcos) {
        this.marcosAsignados = new ArrayList<>(marcos);
    }
    
    public void liberarMarcos() {
        this.marcosAsignados.clear();
        this.tablaPaginas.clear();
    }
    
    public void agregarMarco(int marco) {
        this.marcosAsignados.add(marco);
    }
    
    public void agregarMarcos(List<Integer> marcos) {
        this.marcosAsignados.addAll(marcos);
    }
    
    // Estadísticas
    public void registrarReferencia() {
        totalReferencias++;
    }
    
    public void registrarAcierto() {
        aciertos++;
    }
    
    public void registrarFallo() {
        fallosPagina++;
    }
    
    public void registrarAccesoSwap() {
        accesosSwap++;
    }
    
    public void registrarAccesoSwapDoble() {
        accesosSwap += 2;
    }
    
    // Getters
    public int getId() { return id; }
    public int getTamanoPagina() { return tamanoPagina; }
    public int getNumPaginasVirtuales() { return numPaginasVirtuales; }
    public int getPosicionActual() { return posicionActual; }
    public List<Integer> getMarcosAsignados() { return new ArrayList<>(marcosAsignados); }
    public int getTotalReferencias() { return totalReferencias; }
    public int getFallosPagina() { return fallosPagina; }
    public int getAccesosSwap() { return accesosSwap; }
    public int getAciertos() { return aciertos; }
    public double getTasaFallos() { return totalReferencias > 0 ? (double) fallosPagina / totalReferencias : 0; }
    public double getTasaExito() { return totalReferencias > 0 ? (double) aciertos / totalReferencias : 0; }
    public boolean isEsperandoFallo() { return esperandoFallo; }
    public void setEsperandoFallo(boolean esperandoFallo) { this.esperandoFallo = esperandoFallo; }
    
    // Clase interna para representar un marco
    private static class Marco {
        private int marcoFisico;
        private long ultimoAcceso;
        
        public Marco(int marcoFisico, long ultimoAcceso) {
            this.marcoFisico = marcoFisico;
            this.ultimoAcceso = ultimoAcceso;
        }
        
        public int getMarcoFisico() { return marcoFisico; }
        public long getUltimoAcceso() { return ultimoAcceso; }
        public void setUltimoAcceso(long ultimoAcceso) { this.ultimoAcceso = ultimoAcceso; }
    }
}