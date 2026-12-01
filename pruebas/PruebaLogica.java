import java.io.File;
import taxi.estructuras.*;
import taxi.logica.*;
import taxi.modelo.*;

/** Pruebas de consola de la logica (sin GUI). Ejecutar: java -cp out PruebaLogica */
public class PruebaLogica {
    static int ok = 0, fallos = 0;

    static void check(boolean c, String msg) {
        if (c) { ok++; } else { fallos++; System.out.println("FALLO: " + msg); }
    }

    static boolean lanza(Runnable r, Class<?> tipo) {
        try { r.run(); return false; } catch (RuntimeException e) { return tipo.isInstance(e); }
    }

    public static void main(String[] args) throws Exception {
        File dir = new File(System.getProperty("java.io.tmpdir"), "prueba_taxis_" + System.nanoTime());
        Sistema s = new Sistema(dir);
        DatosEjemplo.cargar(s);

        check(s.conductores.tamano() == 4, "4 conductores");
        check(s.pasajeros.tamano() == 6, "6 pasajeros");
        check(s.unidades.tamano() == 7, "7 unidades");
        check(s.movimientos.tamano() == 7, "7 movimientos");
        check(s.conductores.enlacesValidos() && s.pasajeros.enlacesValidos() && s.unidades.enlacesValidos()
                && s.movimientos.enlacesValidos(), "enlaces circulares y orden");

        // orden lexicografico y circularidad
        check(s.conductores.primero().getRfc().equals("MOLR900720KT5"), "primer RFC ordenado");
        check(s.conductores.ultimo().getRfc().equals("SOTM951130LP9"), "ultimo RFC ordenado");
        String a = s.conductores.siguiente().getRfc();
        s.conductores.irAlInicio();
        for (int i = 0; i < 4; i++) s.conductores.siguiente();
        check(s.conductores.actual().getRfc().equals(s.conductores.primero().getRfc()), "navegacion vuelve al primero tras una vuelta");
        s.conductores.anterior();
        check(s.conductores.actual().getRfc().equals(s.conductores.ultimo().getRfc()), "anterior del primero = ultimo");

        // duplicados
        check(lanza(() -> s.registrarConductor(new ConductorTaxi("PEGJ850312AB1", "X", "Y", "3300000000", "a@b.co", "L", "B", 1)),
                ClaveDuplicadaException.class), "RFC duplicado rechazado");
        check(lanza(() -> Validador.rfc("XXXX"), ReglaNegocioException.class), "RFC invalido");
        check(lanza(() -> Validador.curp("ABC"), ReglaNegocioException.class), "CURP invalida");
        check(Validador.curp("GOMA900515HJCRRL09") != null, "CURP valida");
        check(lanza(() -> Validador.noNegativo("Salario", "-5"), ReglaNegocioException.class), "salario negativo");
        check(lanza(() -> Validador.noNegativo("Salario", "abc"), ReglaNegocioException.class), "salario texto");
        check(lanza(() -> Validador.requerido("Nombre", "   "), ReglaNegocioException.class), "campo vacio");

        // eliminar con integridad
        check(lanza(() -> s.eliminarConductor("PEGJ850312AB1"), ReglaNegocioException.class), "conductor con unidades no se elimina");
        check(lanza(() -> s.eliminarPasajero("GOMA900515HJCRRL09"), ReglaNegocioException.class), "pasajero con unidades no se elimina");
        check(lanza(() -> s.eliminarPasajero("TOCM651212HJCRSG05"), ReglaNegocioException.class), "pasajero con turno no se elimina");

        // fila de prioridad: entraron RUSA(3), HEGJ(2), TOCM(1)
        check(s.fila.tamano() == 3, "3 turnos");
        check(s.fila.peek().getCurp().equals("TOCM651212HJCRSG05"), "frente = prioridad 1");
        check(lanza(() -> s.solicitarTurno("RUSA010625MNLZRN03"), ReglaNegocioException.class), "turno duplicado");
        check(lanza(() -> s.solicitarTurno("AAAA000000HJCBBB00"), ReglaNegocioException.class), "CURP no registrada");
        s.solicitarTurno("GOMA900515HJCRRL09");                 // prioridad 3, FIFO: va despues de RUSA
        String orden = "";
        ColaPrioridad<TurnoDespacho> f = s.fila;
        final StringBuilder sb = new StringBuilder();
        f.recorrer(t -> sb.append(t.getPrioridad()));
        check(sb.toString().equals("1233"), "orden prioridad " + sb);
        check(s.despachar().contains("TOCM") || s.despachar() != null, "despachar");
        while (!s.fila.estaVacia()) s.despachar();
        check(lanza(() -> s.despachar(), EstructuraVaciaException.class), "despachar fila vacia");

        // arbol de servicios de GOMA (3 unidades)
        ArbolBST<UnidadServicioTaxi> arbol = s.arbolDePasajero("GOMA900515HJCRRL09");
        check(arbol.tamano() == 3, "arbol con 3 unidades");
        final StringBuilder in = new StringBuilder();
        arbol.inorden(u -> in.append(u.getClave()).append(' '));
        String[] partes = in.toString().trim().split(" ");
        check(partes[0].compareTo(partes[1]) < 0 && partes[1].compareTo(partes[2]) < 0, "inorden ordenado");
        check(arbol.altura() >= 2 && arbol.altura() <= 3, "altura razonable");

        // grafo
        Grafo<UnidadServicioTaxi> g = s.getGrafo();
        check(g.getNumVertices() == 4 && g.getNumAristas() == 4, "grafo " + g.getNumVertices() + "v " + g.getNumAristas() + "a");
        String inicio = g.getPrimerVertice().getDato().getClave();
        check(g.bfs(inicio).length() > 0 && g.dfs(inicio).length() > 0, "BFS/DFS");

        // pila acotada a 10: ya hay 7, agregamos 5 abonos => 12 pushes totales
        String folio = s.unidades.primero().getFolioUnidad();
        for (int i = 0; i < 5; i++) s.registrarMovimiento(Sistema.ABONO, 10, folio, null, null);
        check(s.pila.tamano() == 10, "pila acotada a 10, tiene " + s.pila.tamano());
        check(s.movimientos.tamano() == 12, "lista conserva los 12 movimientos");

        // deserción (pop sincronizado)
        double saldoAntes = s.unidades.buscar(folio).getSaldoMonedero();
        MovimientoServicioTaxi m = s.desertar();
        check(m instanceof AbonoSaldoViaje, "deserto un abono");
        check(Math.abs(s.unidades.buscar(folio).getSaldoMonedero() - (saldoAntes - 10)) < 0.001, "saldo revertido");
        check(s.movimientos.buscar(m.getClave()) == null, "quitado de la lista");
        check(s.pila.tamano() == 9, "pila 9");

        // validaciones de movimientos
        check(lanza(() -> s.registrarMovimiento(Sistema.ABONO, -5, folio, null, null), ReglaNegocioException.class), "monto negativo");
        check(lanza(() -> s.registrarMovimiento(Sistema.COBRO, 9999999 / 100.0, folio, null, null), ReglaNegocioException.class), "saldo insuficiente");
        check(lanza(() -> s.registrarMovimiento(Sistema.TRANSFERENCIA, 1, folio, folio, null), ReglaNegocioException.class), "destino igual al origen");
        check(lanza(() -> s.registrarMovimiento(Sistema.TRANSFERENCIA, 1, folio, "1234567890", null), ReglaNegocioException.class), "destino inexistente");
        check(lanza(() -> s.eliminarUnidad(folio), ReglaNegocioException.class), "unidad con saldo no se elimina");

        // persistencia: guardar, cargar en un sistema nuevo y comparar
        s.guardar();
        Sistema s2 = new Sistema(dir);
        String res = s2.cargar();
        System.out.println(res);
        check(s2.conductores.tamano() == s.conductores.tamano(), "carga conductores");
        check(s2.pasajeros.tamano() == s.pasajeros.tamano(), "carga pasajeros");
        check(s2.unidades.tamano() == s.unidades.tamano(), "carga unidades");
        check(s2.movimientos.tamano() == s.movimientos.tamano(), "carga movimientos");
        check(s2.pila.tamano() == s.pila.tamano(), "carga pila");
        check(s2.getGrafo().getNumAristas() == s.getGrafo().getNumAristas(), "grafo regenerado");
        check(Math.abs(s2.unidades.buscar(folio).getSaldoMonedero() - s.unidades.buscar(folio).getSaldoMonedero()) < 0.001, "saldo persistido");

        // ejemplo grande
        Sistema gr = new Sistema(new File(dir, "grande"));
        DatosEjemplo.cargarGrande(gr);
        check(gr.conductores.tamano() == 8 && gr.pasajeros.tamano() == 12 && gr.unidades.tamano() == 12, "grande: catalogos "
                + gr.conductores.tamano() + "/" + gr.pasajeros.tamano() + "/" + gr.unidades.tamano());
        check(gr.movimientos.tamano() == 17 && gr.pila.tamano() == 10, "grande: movimientos " + gr.movimientos.tamano() + " pila " + gr.pila.tamano());
        check(gr.fila.tamano() == 8, "grande: fila " + gr.fila.tamano());
        check(gr.arbolDePasajero("RACS920214MJCMRF05").tamano() == 3, "grande: arbol 3");
        check(gr.getGrafo().getNumVertices() >= 8, "grande: grafo " + gr.getGrafo().getNumVertices());
        check(Validador.rfc("HEMJ850612KL3") != null, "rfc guia");
        check(Validador.curp("PEGA800312HJCRNN05") != null, "curp guia");

        // estructuras vacias
        Sistema vacio = new Sistema(new File(dir, "vacio"));
        check(lanza(() -> vacio.pila.pop(), EstructuraVaciaException.class), "pop vacio");
        check(lanza(() -> vacio.desertar(), EstructuraVaciaException.class), "desertar vacio");
        check(lanza(() -> vacio.conductores.siguiente(), EstructuraVaciaException.class), "navegar lista vacia");
        check(lanza(() -> vacio.eliminarConductor("PEGJ850312AB1"), EstructuraVaciaException.class), "eliminar en lista vacia");

        // eliminar hasta dejar la lista vacia (circularidad de 1 nodo)
        ListaCircularOrdenada<ConductorTaxi> l = new ListaCircularOrdenada<ConductorTaxi>("prueba");
        l.insertar(new ConductorTaxi("BBBB000101AAA", "B", "B", "3300000000", "a@b.co", "L", "B", 1));
        l.insertar(new ConductorTaxi("AAAA000101AAA", "A", "A", "3300000000", "a@b.co", "L", "B", 1));
        l.insertar(new ConductorTaxi("CCCC000101AAA", "C", "C", "3300000000", "a@b.co", "L", "B", 1));
        l.eliminar("BBBB000101AAA"); l.eliminar("CCCC000101AAA");
        check(l.tamano() == 1 && l.primero() == l.ultimo() && l.siguiente() == l.primero(), "lista de 1 nodo es circular");
        l.eliminar("AAAA000101AAA");
        check(l.estaVacia(), "lista vacia");

        System.out.println("Pruebas OK: " + ok + "  Fallos: " + fallos);
        System.exit(fallos == 0 ? 0 : 1);
    }
}
