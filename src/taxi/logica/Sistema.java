package taxi.logica;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import taxi.estructuras.ArbolBST;
import taxi.estructuras.ColaPrioridad;
import taxi.estructuras.Grafo;
import taxi.estructuras.ListaCircularOrdenada;
import taxi.estructuras.Pila;
import taxi.modelo.AbonoSaldoViaje;
import taxi.modelo.CobroViajeFinalizado;
import taxi.modelo.ConductorTaxi;
import taxi.modelo.ConsultaTarifaRuta;
import taxi.modelo.EstadoServicio;
import taxi.modelo.MovimientoServicioTaxi;
import taxi.modelo.Pasajero;
import taxi.modelo.ReglaNegocioException;
import taxi.modelo.TransferenciaReasignacionServicio;
import taxi.modelo.TurnoDespacho;
import taxi.modelo.UnidadServicioTaxi;

/**
 * Capa de LOGICA: contiene todas las estructuras dinamicas y las reglas de integridad entre ellas.
 * No conoce Swing; la GUI solo la consulta y la invoca (separacion presentacion / almacenamiento).
 */
public class Sistema {
    public static final int MAX_PILA = 10;
    public static final String ABONO = "ABONO";
    public static final String CONSULTA = "CONSULTA";
    public static final String COBRO = "COBRO";
    public static final String TRANSFERENCIA = "TRANSFERENCIA";

    // Listas circulares ordenadas (una por modulo)
    public final ListaCircularOrdenada<ConductorTaxi> conductores =
            new ListaCircularOrdenada<ConductorTaxi>("la lista de conductores");
    public final ListaCircularOrdenada<Pasajero> pasajeros =
            new ListaCircularOrdenada<Pasajero>("la lista de pasajeros");
    public final ListaCircularOrdenada<UnidadServicioTaxi> unidades =
            new ListaCircularOrdenada<UnidadServicioTaxi>("la lista de unidades de servicio");
    public final ListaCircularOrdenada<MovimientoServicioTaxi> movimientos =
            new ListaCircularOrdenada<MovimientoServicioTaxi>("la lista de movimientos");

    // Fila de prioridad, pila de desercion y grafo de transferencias
    public final ColaPrioridad<TurnoDespacho> fila = new ColaPrioridad<TurnoDespacho>("la fila de despacho");
    public final Pila<MovimientoServicioTaxi> pila =
            new Pila<MovimientoServicioTaxi>("la pila de deserción", MAX_PILA);
    private final Grafo<UnidadServicioTaxi> grafo = new Grafo<UnidadServicioTaxi>();

    int proximoIdMovimiento = 1;
    long proximoOrdenUnidad = 1;
    private final GeneradorAleatorio azar = new GeneradorAleatorio();
    private final File carpetaDatos;

    public Sistema(File carpetaDatos) {
        this.carpetaDatos = carpetaDatos;
    }

    public Grafo<UnidadServicioTaxi> getGrafo() { return grafo; }

    // ====================================================== Modulo 1: conductores
    public void registrarConductor(ConductorTaxi c) {
        conductores.insertar(c);
    }

    public ConductorTaxi eliminarConductor(String rfc) {
        conductores.exigirNoVacia();
        if (conductores.buscar(rfc) == null) {
            throw new ReglaNegocioException("No existe un conductor con RFC " + rfc + ".");
        }
        int n = unidades.contar(u -> u.getRfcConductor().equals(rfc));
        if (n > 0) {
            throw new ReglaNegocioException("No se puede eliminar: el conductor tiene " + n
                    + " unidad(es) de servicio asignada(s). Elimine o reasigne esas unidades primero.");
        }
        return conductores.eliminar(rfc);
    }

    // ====================================================== Modulo 2: pasajeros
    public void registrarPasajero(Pasajero p) {
        pasajeros.insertar(p);
    }

    public Pasajero eliminarPasajero(String curp) {
        pasajeros.exigirNoVacia();
        if (pasajeros.buscar(curp) == null) {
            throw new ReglaNegocioException("No existe un pasajero con CURP " + curp + ".");
        }
        int ligadas = unidades.contar(u -> u.getCurpPasajero().equals(curp));
        if (ligadas > 0) {
            int activas = unidades.contar(u -> u.getCurpPasajero().equals(curp) && u.getEstado().esActivo());
            throw new ReglaNegocioException("No se puede eliminar: el pasajero tiene " + ligadas
                    + " unidad(es)/contrato(s) de servicio (" + activas + " activo(s)). Elimínelos primero.");
        }
        if (fila.contiene(t -> t.getCurp().equals(curp))) {
            throw new ReglaNegocioException("No se puede eliminar: el pasajero tiene un turno pendiente en la fila de despacho.");
        }
        return pasajeros.eliminar(curp);
    }

    // ====================================================== Modulo 3: unidades y arbol
    /** Genera un folio de 10 digitos que no existe en la lista circular de unidades. */
    public String generarFolio() {
        String folio;
        do {
            StringBuilder sb = new StringBuilder();
            sb.append(1 + azar.siguiente(9));
            for (int i = 0; i < 9; i++) sb.append(azar.siguiente(10));
            folio = sb.toString();
        } while (unidades.buscar(folio) != null);
        return folio;
    }

    public void registrarUnidad(UnidadServicioTaxi u) {
        Validador.folio(u.getFolioUnidad());
        if (pasajeros.buscar(u.getCurpPasajero()) == null) {
            throw new ReglaNegocioException("El pasajero propietario (CURP " + u.getCurpPasajero()
                    + ") no existe. Regístrelo primero en el módulo de Pasajeros.");
        }
        if (conductores.buscar(u.getRfcConductor()) == null) {
            throw new ReglaNegocioException("El conductor responsable (RFC " + u.getRfcConductor()
                    + ") no existe. Regístrelo primero en el módulo de Conductores.");
        }
        u.setOrdenAlta(proximoOrdenUnidad);
        unidades.insertar(u);                   // rechaza folios repetidos
        proximoOrdenUnidad++;
    }

    public UnidadServicioTaxi eliminarUnidad(String folio) {
        unidades.exigirNoVacia();
        UnidadServicioTaxi u = unidades.buscar(folio);
        if (u == null) throw new ReglaNegocioException("No existe una unidad con folio " + folio + ".");
        if (u.getEstado() == EstadoServicio.EN_VIAJE) {
            throw new ReglaNegocioException("No se puede eliminar: la unidad tiene un viaje en curso.");
        }
        if (Math.abs(u.getSaldoMonedero()) > 0.004) {
            throw new ReglaNegocioException("No se puede eliminar: la unidad tiene saldo pendiente por liquidar ($"
                    + String.format("%.2f", u.getSaldoMonedero()) + "). Déjela en $0.00 con un cobro o transferencia.");
        }
        if (movimientos.contar(m -> m.involucra(folio)) > 0) {
            throw new ReglaNegocioException("No se puede eliminar: la unidad tiene movimientos registrados. Elimine esos movimientos primero.");
        }
        return unidades.eliminar(folio);
    }

    /**
     * Arbol BST de servicios del pasajero: sus unidades se insertan en el orden en que fueron dadas de alta,
     * por lo que la forma del arbol depende de los folios (sin balanceo).
     */
    public ArbolBST<UnidadServicioTaxi> arbolDePasajero(String curp) {
        ArbolBST<UnidadServicioTaxi> arbol = new ArbolBST<UnidadServicioTaxi>();
        if (curp == null) return arbol;
        int total = unidades.contar(u -> u.getCurpPasajero().equals(curp));
        long ultimo = -1;
        for (int i = 0; i < total; i++) {
            final long umbral = ultimo;
            final UnidadServicioTaxi[] mejor = {null};
            unidades.recorrer(u -> {
                if (u.getCurpPasajero().equals(curp) && u.getOrdenAlta() > umbral
                        && (mejor[0] == null || u.getOrdenAlta() < mejor[0].getOrdenAlta())) {
                    mejor[0] = u;
                }
            });
            if (mejor[0] == null) break;
            arbol.insertar(mejor[0]);
            ultimo = mejor[0].getOrdenAlta();
        }
        return arbol;
    }

    // ====================================================== Modulo 4: despacho
    public TurnoDespacho solicitarTurno(String curp) {
        Pasajero p = pasajeros.buscar(curp);
        if (p == null) {
            throw new ReglaNegocioException("La CURP " + curp + " no corresponde a un pasajero registrado.");
        }
        if (fila.contiene(t -> t.getCurp().equals(curp))) {
            throw new ReglaNegocioException("El pasajero ya tiene un turno pendiente en la fila (no se permiten turnos duplicados).");
        }
        TurnoDespacho t = new TurnoDespacho(curp, p.getNombreCompleto(), p.getTipoPasajero().getPrioridad(), LocalDateTime.now());
        fila.encolar(t);
        return t;
    }

    /** Desencola el frente y le asigna una unidad DISPONIBLE de su propio contrato (la pone EN_VIAJE). */
    public String despachar() {
        final TurnoDespacho t = fila.desencolar();      // lanza EstructuraVaciaException si no hay nadie
        final UnidadServicioTaxi[] elegida = {null};
        unidades.recorrer(u -> {
            if (elegida[0] == null && u.getCurpPasajero().equals(t.getCurp()) && u.getEstado() == EstadoServicio.DISPONIBLE) {
                elegida[0] = u;
            }
        });
        if (elegida[0] == null) {
            return "Se atendió a " + t.getNombre() + " (" + t.getCurp() + "), pero no tiene una unidad DISPONIBLE; quedó sin unidad asignada.";
        }
        elegida[0].setEstado(EstadoServicio.EN_VIAJE);
        return "Se despachó a " + t.getNombre() + " (prioridad " + t.getPrioridad() + "). Unidad asignada: folio "
                + elegida[0].getFolioUnidad() + " (ahora EN VIAJE).";
    }

    // ====================================================== Modulo 5: movimientos, pila y grafo
    public MovimientoServicioTaxi registrarMovimiento(String tipo, double monto, String folioOrigen,
                                                      String folioDestino, String ruta) {
        if (!(monto > 0)) throw new ReglaNegocioException("El monto debe ser mayor a cero.");
        unidades.exigirNoVacia();
        UnidadServicioTaxi origen = unidades.buscar(folioOrigen);
        if (origen == null) throw new ReglaNegocioException("El folio origen " + folioOrigen + " no existe en la lista de unidades.");
        UnidadServicioTaxi destino = null;
        if (TRANSFERENCIA.equals(tipo)) {
            if (folioDestino == null || folioDestino.isEmpty()) throw new ReglaNegocioException("Seleccione el folio destino.");
            if (folioDestino.equals(folioOrigen)) throw new ReglaNegocioException("El folio destino debe ser distinto al folio origen.");
            destino = unidades.buscar(folioDestino);
            if (destino == null) throw new ReglaNegocioException("El folio destino " + folioDestino + " no existe en la lista de unidades.");
        }
        LocalDateTime ahora = LocalDateTime.now();
        int id = proximoIdMovimiento;
        MovimientoServicioTaxi m;
        if (ABONO.equals(tipo)) m = new AbonoSaldoViaje(id, ahora, monto, folioOrigen);
        else if (CONSULTA.equals(tipo)) m = new ConsultaTarifaRuta(id, ahora, monto, folioOrigen, ruta == null ? "" : ruta.trim());
        else if (COBRO.equals(tipo)) m = new CobroViajeFinalizado(id, ahora, monto, folioOrigen, origen.getEstado());
        else if (TRANSFERENCIA.equals(tipo)) m = new TransferenciaReasignacionServicio(id, ahora, monto, folioOrigen, folioDestino);
        else throw new ReglaNegocioException("Tipo de movimiento desconocido: " + tipo);

        m.validarAplicacion(origen, destino);       // polimorfismo: cada subclase valida lo suyo
        movimientos.insertar(m);
        m.aplicar(origen, destino);
        proximoIdMovimiento++;
        pila.push(m);                               // la pila descarta sola el mas antiguo al pasar de 10
        reconstruirGrafo();
        return m;
    }

    /** Deserción: revierte el ultimo movimiento (tope de la pila) y lo quita de pila, lista y grafo. */
    public MovimientoServicioTaxi desertar() {
        MovimientoServicioTaxi m = pila.peek();     // lanza EstructuraVaciaException si esta vacia
        revertirEnUnidades(m);                      // valida antes de tocar nada
        pila.pop();
        movimientos.eliminar(m.getClave());
        reconstruirGrafo();
        return m;
    }

    /** Elimina cualquier movimiento por ID (revirtiendo su efecto) y lo saca tambien de la pila. */
    public MovimientoServicioTaxi eliminarMovimiento(int id) {
        movimientos.exigirNoVacia();
        MovimientoServicioTaxi m = buscarMovimiento(id);
        if (m == null) throw new ReglaNegocioException("No existe un movimiento con ID " + id + ".");
        revertirEnUnidades(m);
        movimientos.eliminar(m.getClave());
        pila.eliminarSi(x -> x.getIdMovimiento() == id);
        reconstruirGrafo();
        return m;
    }

    public MovimientoServicioTaxi buscarMovimiento(final int id) {
        final MovimientoServicioTaxi[] r = {null};
        movimientos.recorrer(m -> { if (m.getIdMovimiento() == id) r[0] = m; });
        return r[0];
    }

    private void revertirEnUnidades(MovimientoServicioTaxi m) {
        UnidadServicioTaxi origen = unidades.buscar(m.getFolioUnidadOrigen());
        UnidadServicioTaxi destino = m.getFolioUnidadDestino() == null ? null : unidades.buscar(m.getFolioUnidadDestino());
        if (origen == null) {
            throw new ReglaNegocioException("No se puede revertir: la unidad origen " + m.getFolioUnidadOrigen() + " ya no existe.");
        }
        m.validarReversion(origen, destino);
        m.revertir(origen, destino);
    }

    /** Regenera el grafo dirigido y ponderado a partir de las transferencias de la lista de movimientos. */
    public void reconstruirGrafo() {
        grafo.vaciar();
        movimientos.recorrer(m -> {
            if (m instanceof TransferenciaReasignacionServicio) {
                UnidadServicioTaxi o = unidades.buscar(m.getFolioUnidadOrigen());
                UnidadServicioTaxi d = unidades.buscar(m.getFolioUnidadDestino());
                if (o != null && d != null) {
                    grafo.agregarVertice(o);
                    grafo.agregarVertice(d);
                    grafo.agregarArista(o.getClave(), d.getClave(), m.getMonto());
                }
            }
        });
    }

    // ====================================================== persistencia
    public void guardar() throws IOException {
        Persistencia.guardar(this, carpetaDatos);
    }

    /** Carga los archivos si existen. Devuelve un resumen (o null si no habia nada que cargar). */
    public String cargar() {
        return Persistencia.cargar(this, carpetaDatos);
    }

    public File getCarpetaDatos() { return carpetaDatos; }

    /** Vacia todas las estructuras (no borra archivos hasta el siguiente guardado). */
    public void limpiarTodo() {
        conductores.vaciar();
        pasajeros.vaciar();
        unidades.vaciar();
        movimientos.vaciar();
        while (!fila.estaVacia()) fila.desencolar();
        pila.vaciar();
        grafo.vaciar();
        proximoIdMovimiento = 1;
        proximoOrdenUnidad = 1;
    }
}
