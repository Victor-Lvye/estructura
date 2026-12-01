package taxi.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import taxi.estructuras.ListaCircularOrdenada;
import taxi.logica.Sistema;
import taxi.logica.Validador;
import taxi.modelo.MovimientoServicioTaxi;
import taxi.modelo.ReglaNegocioException;
import taxi.modelo.UnidadServicioTaxi;

/**
 * Modulo 5: lista circular ordenada por fecha de movimientos + pila de desercion (ultimos 10)
 * + grafo dirigido y ponderado de transferencias (BFS / DFS).
 */
final class PanelMovimientos extends PanelBase {
    private static final String[] NOMBRES_TIPO = {"Abono de saldo", "Consulta de tarifa/ruta",
        "Cobro de viaje finalizado", "Transferencia / reasignación"};
    private static final String[] TIPOS = {Sistema.ABONO, Sistema.CONSULTA, Sistema.COBRO, Sistema.TRANSFERENCIA};
    private static final DateTimeFormatter CORTO = DateTimeFormatter.ofPattern("dd/MM HH:mm:ss");

    private final JComboBox<String> cmbTipo = new JComboBox<String>(NOMBRES_TIPO);
    private final JComboBox<String> cmbOrigen = new JComboBox<String>();
    private final JComboBox<String> cmbDestino = new JComboBox<String>();
    private final JTextField txtMonto = UI.campo(10);
    private final JTextField txtRuta = UI.campo(10);
    private final JTextField txtId = UI.campo(6);
    private final JComboBox<String> cmbFiltro = new JComboBox<String>();
    private final JComboBox<String> cmbVertice = new JComboBox<String>();

    private final PanelCajas visorLista = new PanelCajas(PanelCajas.Modo.LISTA_CIRCULAR,
            "Lista circular vacía: registre un movimiento de servicio.");
    private final PanelCajas visorPila = new PanelCajas(PanelCajas.Modo.PILA, "Pila vacía.");
    private final PanelGrafo<UnidadServicioTaxi> lienzoGrafo = new PanelGrafo<UnidadServicioTaxi>();
    private final JTextArea salida = UI.areaSalida(7);
    private final JLabel lblPila = new JLabel(" ");

    PanelMovimientos(Sistema sis, VentanaPrincipal ventana) {
        super(sis, ventana);
        txtMonto.setText("100");
        cmbOrigen.setPrototypeDisplayValue("1234567890 - JAL-1234");
        cmbDestino.setPrototypeDisplayValue("1234567890 - JAL-1234");
        cmbFiltro.setPrototypeDisplayValue("1234567890 - JAL-1234");
        cmbVertice.setPrototypeDisplayValue("1234567890");
        cmbTipo.addActionListener(e -> habilitar());

        Formulario f = new Formulario();
        f.agregar("Tipo de movimiento:", cmbTipo);
        f.agregar("Folio origen:", cmbOrigen);
        f.agregar("Folio destino:", cmbDestino);
        f.agregar("Monto ($):", txtMonto);
        f.agregar("Ruta consultada:", txtRuta);

        JPanel botones = new JPanel(new GridLayout(0, 2, 4, 4));
        botones.add(UI.boton("Registrar movimiento", UI.seguro(this, this::registrar)));
        botones.add(UI.boton("Deserción (pop último)", UI.seguro(this, this::desertar)));
        botones.add(UI.boton("Ver tope (peek)", UI.seguro(this, this::peek)));
        botones.add(UI.boton("¿Pila vacía?", UI.seguro(this, this::pilaVacia)));
        botones.add(UI.boton("◀ Anterior (cíclico)", UI.seguro(this, () -> mover(false))));
        botones.add(UI.boton("Siguiente ▶ (cíclico)", UI.seguro(this, () -> mover(true))));
        botones.add(UI.boton("Recorrer ciclo completo", UI.seguro(this, this::recorrer)));
        botones.add(UI.boton("Limpiar resultados", UI.seguro(this, () -> salida.setText(""))));

        JPanel porId = new JPanel(new GridLayout(0, 1, 4, 4));
        JPanel filaId = new JPanel(new BorderLayout(4, 0));
        filaId.add(new JLabel("ID mov.:"), BorderLayout.WEST);
        filaId.add(txtId, BorderLayout.CENTER);
        JPanel bId = new JPanel(new GridLayout(1, 2, 4, 0));
        bId.add(UI.boton("Buscar ID", UI.seguro(this, this::buscarId)));
        bId.add(UI.boton("Eliminar ID", UI.seguro(this, this::eliminarId)));
        filaId.add(bId, BorderLayout.EAST);
        porId.add(filaId);
        JPanel filaFiltro = new JPanel(new BorderLayout(4, 0));
        filaFiltro.add(cmbFiltro, BorderLayout.CENTER);
        filaFiltro.add(UI.boton("Filtrar por folio", UI.seguro(this, this::filtrar)), BorderLayout.EAST);
        porId.add(filaFiltro);
        JPanel filaGrafo = new JPanel(new BorderLayout(4, 0));
        filaGrafo.add(cmbVertice, BorderLayout.CENTER);
        JPanel bG = new JPanel(new GridLayout(1, 2, 4, 0));
        bG.add(UI.boton("BFS", UI.seguro(this, () -> recorridoGrafo(true))));
        bG.add(UI.boton("DFS", UI.seguro(this, () -> recorridoGrafo(false))));
        filaGrafo.add(new JLabel("Grafo desde: "), BorderLayout.WEST);
        filaGrafo.add(bG, BorderLayout.EAST);
        porId.add(filaGrafo);

        JPanel izq = new JPanel(new BorderLayout(6, 6));
        izq.add(f, BorderLayout.NORTH);
        izq.add(UI.arriba(botones), BorderLayout.CENTER);
        izq.add(porId, BorderLayout.SOUTH);
        UI.conTitulo(izq, "Registro y operaciones");
        JScrollPane spIzq = new JScrollPane(izq);
        spIzq.setBorder(null);
        spIzq.setPreferredSize(new Dimension(500, 10));
        add(spIzq, BorderLayout.WEST);

        JScrollPane spLista = UI.scroll(visorLista, "Lista circular ordenada por fecha y hora (todos los movimientos)");
        spLista.setPreferredSize(new Dimension(10, 185));
        JPanel panelPila = new JPanel(new BorderLayout());
        panelPila.add(lblPila, BorderLayout.NORTH);
        panelPila.add(new JScrollPane(visorPila), BorderLayout.CENTER);
        UI.conTitulo(panelPila, "Pila de deserción (máx. 10, LIFO)");
        JPanel panelGrafo = new JPanel(new BorderLayout());
        panelGrafo.add(new JScrollPane(lienzoGrafo), BorderLayout.CENTER);
        UI.conTitulo(panelGrafo, "Grafo de transferencias / reasignaciones (dirigido y ponderado)");
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelPila, panelGrafo);
        split.setResizeWeight(0.0);
        split.setDividerLocation(300);

        JScrollPane spSalida = UI.scroll(salida, "Resultados");
        spSalida.setPreferredSize(new Dimension(10, 125));
        JPanel der = new JPanel(new BorderLayout(6, 6));
        der.add(spLista, BorderLayout.NORTH);
        der.add(split, BorderLayout.CENTER);
        der.add(spSalida, BorderLayout.SOUTH);
        add(der, BorderLayout.CENTER);
        habilitar();
        refrescar();
    }

    private void habilitar() {
        int t = cmbTipo.getSelectedIndex();
        cmbDestino.setEnabled(t == 3);
        txtRuta.setEnabled(t == 1);
    }

    private void registrar() {
        int t = cmbTipo.getSelectedIndex();
        String origen = UI.clave(cmbOrigen);
        if (origen == null) throw new ReglaNegocioException("No hay unidades registradas. Registre una en el módulo de Unidades.");
        double monto = Validador.positivo("Monto", txtMonto.getText());
        String destino = null;
        String ruta = null;
        if (t == 3) {
            destino = UI.clave(cmbDestino);
            if (destino == null) throw new ReglaNegocioException("Seleccione el folio destino.");
        }
        if (t == 1) ruta = Validador.requerido("Ruta consultada", txtRuta.getText());
        MovimientoServicioTaxi m = sis.registrarMovimiento(TIPOS[t], monto, origen, destino, ruta);
        salida.setText("Movimiento registrado en la lista circular ordenada por fecha y apilado (push):\n" + m
                + "\nPila de deserción: " + sis.pila.tamano() + "/" + Sistema.MAX_PILA
                + (sis.pila.tamano() == Sistema.MAX_PILA ? "  (al llegar a 10, el siguiente push descarta el más antiguo de la base)" : ""));
        cambio();
    }

    private void desertar() {
        sis.pila.exigirNoVacia();
        if (!UI.confirmar(this, "¿Revertir (deserción) el último movimiento?\n" + sis.pila.peek())) return;
        MovimientoServicioTaxi m = sis.desertar();
        salida.setText("Deserción realizada (pop): se revirtieron saldos/estados y se retiró de la pila, de la lista circular y del grafo.\n" + m);
        cambio();
    }

    private void peek() {
        salida.setText("Tope de la pila (último movimiento, sin extraerlo):\n" + sis.pila.peek());
    }

    private void pilaVacia() {
        salida.setText(sis.pila.estaVacia() ? "Sí: la pila está vacía."
                : "No: la pila tiene " + sis.pila.tamano() + " de " + Sistema.MAX_PILA + " movimientos.");
    }

    private void mover(boolean adelante) {
        MovimientoServicioTaxi m = adelante ? sis.movimientos.siguiente() : sis.movimientos.anterior();
        salida.setText((adelante ? "Siguiente" : "Anterior") + " nodo del ciclo:\n" + m);
        refrescar();
    }

    private void recorrer() {
        sis.movimientos.exigirNoVacia();
        StringBuilder sb = new StringBuilder("Recorrido de UNA vuelta completa (" + sis.movimientos.tamano() + " movimiento(s)):\n");
        int[] i = {0};
        sis.movimientos.recorrer(m -> sb.append(++i[0]).append(". ").append(m).append("\n"));
        sb.append("↻ vuelve a: #").append(sis.movimientos.primero().getIdMovimiento());
        salida.setText(sb.toString());
    }

    private int leerId() {
        sis.movimientos.exigirNoVacia();
        return Validador.entero("ID de movimiento", txtId.getText(), 1, Integer.MAX_VALUE);
    }

    private void buscarId() {
        int id = leerId();
        MovimientoServicioTaxi m = sis.buscarMovimiento(id);
        if (m == null) throw new ReglaNegocioException("No existe un movimiento con ID " + id + ".");
        sis.movimientos.irA(m.getClave());
        salida.setText("Encontrado:\n" + m);
        refrescar();
    }

    private void eliminarId() {
        int id = leerId();
        MovimientoServicioTaxi m = sis.buscarMovimiento(id);
        if (m == null) throw new ReglaNegocioException("No existe un movimiento con ID " + id + ".");
        if (!UI.confirmar(this, "¿Eliminar el movimiento #" + id + " y revertir su efecto?\n" + m)) return;
        sis.eliminarMovimiento(id);
        salida.setText("Movimiento #" + id + " eliminado (efecto revertido, retirado de la pila y del grafo).");
        cambio();
    }

    private void filtrar() {
        sis.movimientos.exigirNoVacia();
        String folio = UI.clave(cmbFiltro);
        if (folio == null) throw new ReglaNegocioException("Seleccione un folio de unidad.");
        ListaCircularOrdenada<MovimientoServicioTaxi> r = sis.movimientos.filtrar(m -> m.involucra(folio));
        if (r.estaVacia()) {
            salida.setText("La unidad " + folio + " no tiene movimientos.");
            return;
        }
        StringBuilder sb = new StringBuilder("Movimientos de la unidad " + folio + " (" + r.tamano() + "):\n");
        r.recorrer(m -> sb.append(m).append("\n"));
        salida.setText(sb.toString());
    }

    private void recorridoGrafo(boolean bfs) {
        if (sis.getGrafo().estaVacio()) {
            throw new ReglaNegocioException("El grafo está vacío: registre al menos una transferencia entre dos unidades.");
        }
        String inicio = UI.clave(cmbVertice);
        if (inicio == null) throw new ReglaNegocioException("Seleccione el vértice de inicio.");
        String r = bfs ? sis.getGrafo().bfs(inicio) : sis.getGrafo().dfs(inicio);
        salida.setText((bfs ? "BFS (anchura, con Cola propia)" : "DFS (profundidad, con Pila propia)") + " desde " + inicio + ":\n" + r);
    }

    private static String etiquetaUnidad(UnidadServicioTaxi u) {
        return u.getFolioUnidad() + " - " + u.getPlacas();
    }

    @Override
    void refrescar() {
        String[] unidades = sis.unidades.aTextos(PanelMovimientos::etiquetaUnidad);
        UI.llenarCombo(cmbOrigen, unidades);
        UI.llenarCombo(cmbDestino, unidades);
        UI.llenarCombo(cmbFiltro, unidades);
        // vertices del grafo
        String[] v = new String[sis.getGrafo().getNumVertices()];
        int i = 0;
        for (taxi.estructuras.Grafo.Vertice<UnidadServicioTaxi> x = sis.getGrafo().getPrimerVertice(); x != null; x = x.getSiguiente()) {
            v[i++] = x.getDato().getClave() + " - " + x.getDato().getPlacas();
        }
        UI.llenarCombo(cmbVertice, v);

        visorLista.setDatos(sis.movimientos.aTextos(m -> "#" + m.getIdMovimiento() + " " + m.getEtiquetaCorta() + "\n"
                + CORTO.format(m.getFechaHora()) + "\n$" + String.format("%.2f", m.getMonto())),
                sis.movimientos.indiceCursor());
        visorPila.setDatos(sis.pila.aTextos(m -> "#" + m.getIdMovimiento() + " " + m.getEtiquetaCorta() + "\n$"
                + String.format("%.2f", m.getMonto()) + "\nUnidad " + m.getFolioUnidadOrigen()), -1);
        lblPila.setText("  Elementos: " + sis.pila.tamano() + "/" + Sistema.MAX_PILA
                + (sis.pila.estaVacia() ? "  (vacía)" : "  — tope: #" + sis.pila.peek().getIdMovimiento()));
        lienzoGrafo.setGrafo(sis.getGrafo());
    }
}
