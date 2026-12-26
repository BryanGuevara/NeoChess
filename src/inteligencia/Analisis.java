package inteligencia;

import java.io.*;
import java.util.*;

public class Analisis {

    private Map<String, List<InfoMovimiento>> movimientos = new HashMap<>();

    public Analisis(File carpetaPropia) {
        cargarCarpeta(carpetaPropia.getPath(), "PROPIA");
        cargarCarpeta(Carpetas.extra().getPath(), "EXTRA");
        cargarCarpeta(Carpetas.partidasIA().getPath(), "IA");
    }

    private void cargarCarpeta(String ruta, String origen) {

        File carpeta = new File(ruta);
        if (!carpeta.exists()) return;

        File[] archivos = carpeta.listFiles();
        if (archivos == null) return;

        for (File archivo : archivos) {
            if (archivo.isFile()) {
                analizarArchivo(archivo, origen);
            }
        }
    }

    private void analizarArchivo(File archivo, String origen) {

        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {

            String linea;
            List<String> jugadas = new ArrayList<>();

            String white = "";
            String black = "";
            String resultado = "";

            boolean enMovimientos = false;

            while ((linea = br.readLine()) != null) {

                linea = linea.trim();
                if (linea.isEmpty()) continue;

                if (linea.startsWith("[White")) {
                    white = extraerValor(linea);
                    continue;
                }

                if (linea.startsWith("[Black")) {
                    black = extraerValor(linea);
                    continue;
                }

                if (linea.startsWith("[Result")) {
                    resultado = extraerValor(linea);
                    continue;
                }

                if (!linea.startsWith("[")) {
                    enMovimientos = true;
                }

                if (!enMovimientos) continue;

                linea = linea.replaceAll("\\{.*?\\}", "");
                linea = linea.replaceAll("\\d+\\.", "");

                String[] partes = linea.trim().split(" ");

                for (String mov : partes) {
                    if (mov.isEmpty()) continue;
                    if (mov.matches("[0-9/]+-[0-9/]+") || mov.equals("*")) continue;
                    jugadas.add(mov.replaceAll("@[^@θ]*", ""));
                }
            }

            boolean empate = resultado.equals("1/2-1/2");
            boolean blancasGanan = resultado.equals("1-0");

            for (int i = 0; i < jugadas.size(); i++) {

                String mov = jugadas.get(i);
                String contexto = obtenerContexto(i);

                String clave = mov + "|" + i + "|" + contexto;

                int valor = 0;

                boolean esBlancas = (i % 2 == 0);

                if (empate) {
                    valor += 1;
                } else {
                    boolean ganador = (esBlancas && blancasGanan) || (!esBlancas && !blancasGanan);

                    if (ganador) {
                        valor += mov.contains("#") ? 10 : 3;
                    } else {
                        valor -= 2;
                    }
                }

                InfoMovimiento info = new InfoMovimiento(
                        valor,
                        white,
                        black,
                        origen
                );

                movimientos.computeIfAbsent(clave, k -> new ArrayList<>()).add(info);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public int obtenerValor(Object movimiento, int turno, boolean jugador) {

        String contexto = obtenerContexto(turno);
        String clave = movimiento.toString() + "|" + turno + "|" + contexto;

        List<InfoMovimiento> lista = movimientos.get(clave);

        if (lista == null) return 0;

        int total = 0;
        for (InfoMovimiento i : lista) {
            total += i.valor;
        }

        return total;
    }

    public InfoMovimiento detectarSimilitud(Object movimiento, int turno) {

        String contexto = obtenerContexto(turno);
        String clave = movimiento.toString() + "|" + turno + "|" + contexto;

        List<InfoMovimiento> lista = movimientos.get(clave);

        if (lista == null || lista.isEmpty()) {
            return null;
        }

        return lista.get(new Random().nextInt(lista.size()));
    }

    private String obtenerContexto(int turno) {
        if (turno < 15) return "apertura";
        if (turno < 40) return "medio";
        return "final";
    }

    private String extraerValor(String linea) {
        int i = linea.indexOf("\"");
        int f = linea.lastIndexOf("\"");
        if (i != -1 && f != -1) return linea.substring(i + 1, f);
        return "";
    }
}