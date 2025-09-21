import java.io.*;
import java.util.*;

public class GeneradorReferencias {
    
    public void generarReferenciasDesdeArchivo(String nombreArchivo) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(nombreArchivo));
        
        int tamanoPagina = Integer.parseInt(reader.readLine().split("=")[1].trim());
        int numProcesos = Integer.parseInt(reader.readLine().split("=")[1].trim());
        
        String[] tamanos = reader.readLine().split("=")[1].trim().split(",");
        reader.close();
        
        for (int i = 0; i < numProcesos; i++) {
            int tamano = Integer.parseInt(tamanos[i].trim());
            generarReferenciasProc(i, tamano, tamanoPagina);
        }
    }
    
    private void generarReferenciasProc(int procId, int tamanoMatriz, int tamanoPagina) throws IOException {
        String nombreArchivo = "proc" + procId + ".txt";
        PrintWriter writer = new PrintWriter(new FileWriter(nombreArchivo));
        
        int numFilas = tamanoMatriz;
        int numColumnas = tamanoMatriz;
        int tamanoEntero = 4; // bytes por entero
        
        // Calcular direcciones virtuales con información detallada
        List<String> referencias = new ArrayList<>();
        
        // Algoritmo de suma de matrices: A[i][j] + B[i][j] = C[i][j]
        for (int i = 0; i < numFilas; i++) {
            for (int j = 0; j < numColumnas; j++) {
                // Acceso a matriz1[i][j] (lectura)
                int dir_matriz1 = (i * numColumnas + j) * tamanoEntero;
                int pagina1 = dir_matriz1 / tamanoPagina;
                int offset1 = dir_matriz1 % tamanoPagina;
                referencias.add(String.format("M1:[%d-%d],%d,%d,r", i, j, pagina1, offset1));
                
                // Acceso a matriz2[i][j] (lectura)
                int tamanoMatriz_bytes = numFilas * numColumnas * tamanoEntero;
                int dir_matriz2 = tamanoMatriz_bytes + (i * numColumnas + j) * tamanoEntero;
                int pagina2 = dir_matriz2 / tamanoPagina;
                int offset2 = dir_matriz2 % tamanoPagina;
                referencias.add(String.format("M2:[%d-%d],%d,%d,r", i, j, pagina2, offset2));
                
                // Acceso a matriz3[i][j] (escritura)
                int dir_matriz3 = 2 * tamanoMatriz_bytes + (i * numColumnas + j) * tamanoEntero;
                int pagina3 = dir_matriz3 / tamanoPagina;
                int offset3 = dir_matriz3 % tamanoPagina;
                referencias.add(String.format("M3:[%d-%d],%d,%d,w", i, j, pagina3, offset3));
            }
        }
        
        // Calcular número de páginas virtuales
        int tamanoTotal = 3 * numFilas * numColumnas * tamanoEntero; // 3 matrices
        int numPaginasVirtuales = (tamanoTotal - 1) / tamanoPagina + 1;
        
        // Escribir archivo con formato correcto
        writer.println("TP=" + tamanoPagina);
        writer.println("NF=" + numFilas);
        writer.println("NC=" + numColumnas);
        writer.println("NR=" + referencias.size());
        writer.println("NP=" + numPaginasVirtuales);
        
        for (String ref : referencias) {
            writer.println(ref);
        }
        
        writer.close();
        System.out.println("Archivo " + nombreArchivo + " generado con " + referencias.size() + " referencias");
    }
}
