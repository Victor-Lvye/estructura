package taxi.logica;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import taxi.estructuras.Cola;
import taxi.modelo.AbonoSaldoViaje;
import taxi.modelo.CobroViajeFinalizado;
import taxi.modelo.ConductorTaxi;
import taxi.modelo.ConsultaTarifaRuta;
import taxi.modelo.EstadoServicio;
import taxi.modelo.MovimientoServicioTaxi;
import taxi.modelo.Pasajero;
import taxi.modelo.TaxiEjecutivoVIP;
import taxi.modelo.TaxiEstandar;
import taxi.modelo.TipoPasajero;
import taxi.modelo.TransferenciaReasignacionServicio;
import taxi.modelo.TurnoDespacho;
import taxi.modelo.UnidadServicioTaxi;

/**
 * Persistencia opcional en archivos de texto (java.io). Una linea por registro, campos separados por '|'.
 * Al abrir se reconstruyen los nodos en memoria y se validan los enlaces circulares.
 */
final class Persistencia {
    static final String F_CONDUCTORES = "conductores_taxi.txt";
    static final String F_PASAJEROS = "pasajeros_taxi.txt";
    static final String F_UNIDADES = "unidades_servicio.txt";
    static final String F_MOVIMIENTOS = "movimientos_taxi.txt";
    static final String F_FILA = "fila_despacho.txt";
    static final String F_PILA = "pila_desercion.txt";

    private interface Escritor { void escribir(PrintWriter pw); }

    private Persistencia() { }

    // ------------------------------------------------------------------ guardar
    static void guardar(Sistema s, File dir) throws IOException {
        if (!dir.exists() && !dir.mkdirs()) throw new IOException("No se pudo crear la carpeta " + dir);
        escribir(new File(dir, F_CONDUCTORES), pw -> s.conductores.recorrer(c -> pw.println(c.aLinea())));
        escribir(new File(dir, F_PASAJEROS), pw -> s.pasajeros.recorrer(p -> pw.println(p.aLinea())));
        escribir(new File(dir, F_UNIDADES), pw -> s.unidades.recorrer(u -> pw.println(u.aLinea())));
        escribir(new File(dir, F_MOVIMIENTOS), pw -> s.movimientos.recorrer(m -> pw.println(m.aLinea())));
        escribir(new File(dir, F_FILA), pw -> s.fila.recorrer(t -> pw.println(t.aLinea())));
        escribir(new File(dir, F_PILA), pw -> {
            String[] ids = s.pila.aTextos(m -> Integer.toString(m.getIdMovimiento()));   // tope -> base
            for (int i = ids.length - 1; i >= 0; i--) pw.println(ids[i]);               // se guarda base -> tope
        });
    }

    private static void escribir(File f, Escritor e) throws IOException {
        PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8));
        try {
            e.escribir(pw);
        } finally {
            pw.close();
        }
        if (pw.checkError()) throw new IOException("Error al escribir " + f.getName());
    }

    // ------------------------------------------------------------------ cargar
    static String cargar(Sistema s, File dir) {
        if (!dir.isDirectory()) return null;
        int cargados = 0;
        int errores = 0;
        StringBuilder detalle = new StringBuilder();

        Cola<String> lineas = leer(new File(dir, F_CONDUCTORES));
        while (!lineas.estaVacia()) {
            try {
                String[] p = lineas.desencolar().split("\\|", -1);
                s.conductores.insertar(new ConductorTaxi(p[0], p[1], p[2], p[3], p[4], p[5], p[6], Double.parseDouble(p[7])));
                cargados++;
            } catch (RuntimeException e) { errores++; }
        }
        lineas = leer(new File(dir, F_PASAJEROS));
        while (!lineas.estaVacia()) {
            try {
                String[] p = lineas.desencolar().split("\\|", -1);
                s.pasajeros.insertar(new Pasajero(p[0], p[1], p[2], p[3], p[4], TipoPasajero.valueOf(p[5]), p[6], LocalDate.parse(p[7])));
                cargados++;
            } catch (RuntimeException e) { errores++; }
        }
        lineas = leer(new File(dir, F_UNIDADES));
        while (!lineas.estaVacia()) {
            try {
                UnidadServicioTaxi u = parsearUnidad(lineas.desencolar().split("\\|", -1));
                s.unidades.insertar(u);
                if (u.getOrdenAlta() >= s.proximoOrdenUnidad) s.proximoOrdenUnidad = u.getOrdenAlta() + 1;
                cargados++;
            } catch (RuntimeException e) { errores++; }
        }
        lineas = leer(new File(dir, F_MOVIMIENTOS));
        while (!lineas.estaVacia()) {
            try {
                MovimientoServicioTaxi m = parsearMovimiento(lineas.desencolar().split("\\|", -1));
                s.movimientos.insertar(m);
                if (m.getIdMovimiento() >= s.proximoIdMovimiento) s.proximoIdMovimiento = m.getIdMovimiento() + 1;
                cargados++;
            } catch (RuntimeException e) { errores++; }
        }
        lineas = leer(new File(dir, F_FILA));
        while (!lineas.estaVacia()) {
            try {
                String[] p = lineas.desencolar().split("\\|", -1);
                Pasajero pas = s.pasajeros.buscar(p[0]);
                if (pas == null) { errores++; continue; }
                s.fila.encolar(new TurnoDespacho(p[0], pas.getNombreCompleto(), pas.getTipoPasajero().getPrioridad(),
                        LocalDateTime.parse(p[1])));
                cargados++;
            } catch (RuntimeException e) { errores++; }
        }
        File archivoPila = new File(dir, F_PILA);
        if (archivoPila.exists()) {
            lineas = leer(archivoPila);
            while (!lineas.estaVacia()) {
                try {
                    MovimientoServicioTaxi m = s.buscarMovimiento(Integer.parseInt(lineas.desencolar().trim()));
                    if (m != null) s.pila.push(m);
                } catch (RuntimeException e) { errores++; }
            }
        } else {                                                    // sin archivo: los ultimos 10 de la lista
            final int saltar = s.movimientos.tamano() - Sistema.MAX_PILA;
            final int[] i = {0};
            s.movimientos.recorrer(m -> { if (i[0]++ >= saltar) s.pila.push(m); });
        }
        s.reconstruirGrafo();

        if (!s.conductores.enlacesValidos()) detalle.append(" | enlaces inválidos en conductores");
        if (!s.pasajeros.enlacesValidos()) detalle.append(" | enlaces inválidos en pasajeros");
        if (!s.unidades.enlacesValidos()) detalle.append(" | enlaces inválidos en unidades");
        if (!s.movimientos.enlacesValidos()) detalle.append(" | enlaces inválidos en movimientos");
        if (cargados == 0 && errores == 0) return null;
        return "Datos cargados de archivos: " + cargados + " registro(s)"
                + (errores > 0 ? ", " + errores + " línea(s) ignorada(s) por estar dañadas" : "")
                + ". Enlaces circulares verificados" + (detalle.length() == 0 ? " (todo correcto)." : detalle + ".");
    }

    /** Lee un archivo completo a una Cola propia de lineas (si no existe devuelve una cola vacia). */
    private static Cola<String> leer(File f) {
        Cola<String> r = new Cola<String>("la cola de lectura");
        if (!f.exists()) return r;
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8));
            try {
                String linea;
                while ((linea = br.readLine()) != null) {
                    if (!linea.trim().isEmpty()) r.encolar(linea);
                }
            } finally {
                br.close();
            }
        } catch (IOException e) {
            System.err.println("No se pudo leer " + f.getName() + ": " + e.getMessage());
        }
        return r;
    }

    private static UnidadServicioTaxi parsearUnidad(String[] p) {
        UnidadServicioTaxi u;
        double saldo = Double.parseDouble(p[5]);
        EstadoServicio estado = EstadoServicio.valueOf(p[6]);
        if ("ESTANDAR".equals(p[0])) {
            u = new TaxiEstandar(p[1], p[2], p[3], p[4], saldo, estado, p[7], p[8],
                    Double.parseDouble(p[10]), Integer.parseInt(p[11]));
        } else if ("VIP".equals(p[0])) {
            u = new TaxiEjecutivoVIP(p[1], p[2], p[3], p[4], saldo, estado, p[7], p[8],
                    Boolean.parseBoolean(p[10]), Boolean.parseBoolean(p[11]), Double.parseDouble(p[12]));
        } else {
            throw new IllegalArgumentException("Tipo de unidad desconocido");
        }
        u.setOrdenAlta(Long.parseLong(p[9]));
        return u;
    }

    private static MovimientoServicioTaxi parsearMovimiento(String[] p) {
        int id = Integer.parseInt(p[1]);
        LocalDateTime fecha = LocalDateTime.parse(p[2]);
        double monto = Double.parseDouble(p[3]);
        String origen = p[4];
        if ("ABONO".equals(p[0])) return new AbonoSaldoViaje(id, fecha, monto, origen);
        if ("CONSULTA".equals(p[0])) return new ConsultaTarifaRuta(id, fecha, monto, origen, p[5]);
        if ("COBRO".equals(p[0])) {
            return new CobroViajeFinalizado(id, fecha, monto, origen, p[5].isEmpty() ? null : EstadoServicio.valueOf(p[5]));
        }
        if ("TRANSFERENCIA".equals(p[0])) return new TransferenciaReasignacionServicio(id, fecha, monto, origen, p[5]);
        throw new IllegalArgumentException("Tipo de movimiento desconocido");
    }
}
