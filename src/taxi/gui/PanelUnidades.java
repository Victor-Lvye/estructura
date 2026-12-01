package taxi.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import taxi.estructuras.ArbolBST;
import taxi.logica.Sistema;
import taxi.logica.Validador;
import taxi.modelo.EstadoServicio;
import taxi.modelo.ReglaNegocioException;
import taxi.modelo.TaxiEjecutivoVIP;
import taxi.modelo.TaxiEstandar;
import taxi.modelo.UnidadServicioTaxi;

/** Modulo 3: lista circular ordenada de unidades (folio de 10 digitos) + arbol BST de servicios del pasajero. */
final class PanelUnidades extends PanelBase {
    private final JTextField txtFolio = UI.campo(14);
    private final JTextField txtBuscar = UI.campo(10);
    private final JComboBox<String> cmbModalidad = new JComboBox<String>(new String[]{"Taxi Estándar", "Taxi Ejecutivo VIP"});
    private final JTextField txtPlacas = UI.campo(12);
    private final JTextField txtModelo = UI.campo(12);
    private final JTextField txtZona = UI.campo(12);
    private final JTextField txtSaldo = UI.campo(12);
    private final JComboBox<EstadoServicio> cmbEstado = new JComboBox<EstadoServicio>(EstadoServicio.values());
    private final JComboBox<String> cmbPasajero = new JComboBox<String>();
    private final JComboBox<String> cmbConductor = new JComboBox<String>();
    private final JTextField txtBanderazo = UI.campo(8);
    private final JTextField txtCapacidad = UI.campo(8);
    private final JCheckBox chkAire = new JCheckBox("Aire acondicionado");
    private final JCheckBox chkWifi = new JCheckBox("WiFi a bordo");
    private final JTextField txtTarifaPref = UI.campo(8);

    private final PanelCajas visor = new PanelCajas(PanelCajas.Modo.LISTA_CIRCULAR,
            "Lista circular vacía: registre una unidad de servicio.");
    private final JComboBox<String> cmbArbolPas = new JComboBox<String>();
    private final PanelArbol<UnidadServicioTaxi> lienzoArbol = new PanelArbol<UnidadServicioTaxi>();
    private final JLabel lblArbol = new JLabel(" ");
    private final JTextArea salida = UI.areaSalida(5);
    private ArbolBST<UnidadServicioTaxi> arbol = new ArbolBST<UnidadServicioTaxi>();
    private String resaltarFolio;
    private boolean cargando;

    PanelUnidades(Sistema sis, VentanaPrincipal ventana) {
        super(sis, ventana);
        txtFolio.setEditable(false);
        txtSaldo.setText("0");
        txtBanderazo.setText("18.5");
        txtCapacidad.setText("4");
        txtTarifaPref.setText("35");

        Formulario f = new Formulario();
        JPanel filaFolio = new JPanel(new BorderLayout(4, 0));
        filaFolio.add(txtFolio, BorderLayout.CENTER);
        filaFolio.add(UI.boton("Generar folio", UI.seguro(this, this::generarFolio)), BorderLayout.EAST);
        f.agregar("Folio (10 díg.):", filaFolio);
        f.agregar("Modalidad:", cmbModalidad);
        f.agregar("Pasajero (CURP):", cmbPasajero);
        f.agregar("Conductor (RFC):", cmbConductor);
        f.agregar("Placas:", txtPlacas);
        f.agregar("Modelo:", txtModelo);
        f.agregar("Zona base:", txtZona);
        f.agregar("Saldo inicial ($):", txtSaldo);
        f.agregar("Estado:", cmbEstado);
        f.agregar("Tarifa banderazo ($):", txtBanderazo);
        f.agregar("Capacidad pasajeros:", txtCapacidad);
        f.agregarAncho(chkAire);
        f.agregarAncho(chkWifi);
        f.agregar("Tarifa preferencial ($):", txtTarifaPref);
        cmbModalidad.addActionListener(e -> habilitarEspecificos());

        JPanel buscar = new JPanel(new BorderLayout(4, 0));
        buscar.add(new JLabel("Buscar folio:"), BorderLayout.WEST);
        buscar.add(txtBuscar, BorderLayout.CENTER);
        buscar.add(UI.boton("Buscar", UI.seguro(this, this::buscar)), BorderLayout.EAST);

        JPanel botones = new JPanel(new GridLayout(0, 2, 4, 4));
        botones.add(UI.boton("Insertar (ordenado)", UI.seguro(this, this::insertar)));
        botones.add(UI.boton("Modificar estado/zona", UI.seguro(this, this::modificar)));
        botones.add(UI.boton("Eliminar unidad", UI.seguro(this, this::eliminar)));
        botones.add(UI.boton("Limpiar formulario", UI.seguro(this, this::limpiar)));
        botones.add(UI.boton("◀ Anterior (cíclico)", UI.seguro(this, () -> mover(false))));
        botones.add(UI.boton("Siguiente ▶ (cíclico)", UI.seguro(this, () -> mover(true))));
        botones.add(UI.boton("Recorrer ciclo completo", UI.seguro(this, this::recorrer)));

        JPanel izq = new JPanel(new BorderLayout(6, 6));
        izq.add(f, BorderLayout.NORTH);
        JPanel abajo = new JPanel(new BorderLayout(4, 6));
        abajo.add(buscar, BorderLayout.NORTH);
        abajo.add(UI.arriba(botones), BorderLayout.CENTER);
        izq.add(abajo, BorderLayout.CENTER);
        UI.conTitulo(izq, "Captura / edición de unidad de servicio");
        JScrollPane spIzq = new JScrollPane(izq);
        spIzq.setBorder(null);
        spIzq.setPreferredSize(new Dimension(500, 10));
        add(spIzq, BorderLayout.WEST);

        // ---- derecha: visor de la lista circular + arbol de servicios del pasajero
        JScrollPane spVisor = UI.scroll(visor, "Lista circular ordenada por folio (todas las unidades)");
        spVisor.setPreferredSize(new Dimension(10, 195));

        JPanel panelArbol = new JPanel(new BorderLayout(4, 4));
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        barra.add(new JLabel("Árbol de servicios del pasajero:"));
        cmbArbolPas.setPrototypeDisplayValue("GOMA900515HJCRRL09 - Alberto Gómez Martínez");
        barra.add(cmbArbolPas);
        barra.add(UI.boton("Inorden", UI.seguro(this, () -> recorrerArbol(0))));
        barra.add(UI.boton("Preorden", UI.seguro(this, () -> recorrerArbol(1))));
        barra.add(UI.boton("Postorden", UI.seguro(this, () -> recorrerArbol(2))));
        cmbArbolPas.addActionListener(e -> { if (!cargando) { resaltarFolio = null; refrescarArbol(); } });
        JPanel norte = new JPanel(new BorderLayout());
        norte.add(barra, BorderLayout.NORTH);
        norte.add(lblArbol, BorderLayout.SOUTH);
        panelArbol.add(norte, BorderLayout.NORTH);
        panelArbol.add(new JScrollPane(lienzoArbol), BorderLayout.CENTER);
        JScrollPane spSalida = UI.scroll(salida, "Resultados / recorridos");
        spSalida.setPreferredSize(new Dimension(10, 105));
        panelArbol.add(spSalida, BorderLayout.SOUTH);
        UI.conTitulo(panelArbol, "Árbol binario de búsqueda (BST) — se redibuja tras cada operación");

        JPanel der = new JPanel(new BorderLayout(6, 6));
        der.add(spVisor, BorderLayout.NORTH);
        der.add(panelArbol, BorderLayout.CENTER);
        add(der, BorderLayout.CENTER);
        habilitarEspecificos();
        refrescar();
    }

    private void habilitarEspecificos() {
        boolean vip = cmbModalidad.getSelectedIndex() == 1;
        txtBanderazo.setEnabled(!vip);
        txtCapacidad.setEnabled(!vip);
        chkAire.setEnabled(vip);
        chkWifi.setEnabled(vip);
        txtTarifaPref.setEnabled(vip);
    }

    private void generarFolio() {
        txtFolio.setText(sis.generarFolio());
        salida.setText("Folio generado automáticamente (10 dígitos, verificado que no existe en la lista circular): " + txtFolio.getText());
    }

    /** Lee y valida todos los campos y construye la unidad (sin guardarla). */
    private UnidadServicioTaxi construir(String folio) {
        String pas = UI.clave(cmbPasajero);
        if (pas == null) throw new ReglaNegocioException("No hay pasajeros registrados. Registre uno en el módulo de Pasajeros.");
        String con = UI.clave(cmbConductor);
        if (con == null) throw new ReglaNegocioException("No hay conductores registrados. Registre uno en el módulo de Conductores.");
        String placas = Validador.placas(txtPlacas.getText());
        String modelo = Validador.requerido("Modelo del vehículo", txtModelo.getText());
        String zona = Validador.requerido("Zona base", txtZona.getText());
        double saldo = Validador.noNegativo("Saldo inicial", txtSaldo.getText());
        EstadoServicio estado = (EstadoServicio) cmbEstado.getSelectedItem();
        if (cmbModalidad.getSelectedIndex() == 0) {
            return new TaxiEstandar(folio, placas, modelo, zona, saldo, estado, pas, con,
                    Validador.noNegativo("Tarifa de banderazo", txtBanderazo.getText()),
                    Validador.entero("Capacidad de pasajeros", txtCapacidad.getText(), 1, 10));
        }
        return new TaxiEjecutivoVIP(folio, placas, modelo, zona, saldo, estado, pas, con,
                chkAire.isSelected(), chkWifi.isSelected(),
                Validador.noNegativo("Tarifa preferencial", txtTarifaPref.getText()));
    }

    private void insertar() {
        String folio = txtFolio.getText().trim();
        if (folio.isEmpty()) throw new ReglaNegocioException("Presione \"Generar folio\" para obtener el folio de 10 dígitos antes de insertar.");
        UnidadServicioTaxi u = construir(Validador.folio(folio));
        sis.registrarUnidad(u);                         // valida pasajero, conductor y folio unico
        resaltarFolio = u.getFolioUnidad();
        cargando = true;
        UI.seleccionar(cmbArbolPas, u.getCurpPasajero());
        cargando = false;
        salida.setText("Unidad insertada en la lista circular y en el árbol del pasajero " + u.getCurpPasajero() + ":\n" + u);
        txtFolio.setText("");
        cambio();
    }

    private UnidadServicioTaxi existente() {
        sis.unidades.exigirNoVacia();
        String f = txtFolio.getText().trim();
        if (f.isEmpty()) f = txtBuscar.getText().trim();
        if (f.isEmpty()) throw new ReglaNegocioException("Busque la unidad por folio o selecciónela con los botones de navegación.");
        f = Validador.folio(f);
        UnidadServicioTaxi u = sis.unidades.buscar(f);
        if (u == null) throw new ReglaNegocioException("No existe una unidad con folio " + f + ".");
        return u;
    }

    private void mostrar(UnidadServicioTaxi u) {
        txtFolio.setText(u.getFolioUnidad());
        cmbModalidad.setSelectedIndex(u instanceof TaxiEjecutivoVIP ? 1 : 0);
        txtPlacas.setText(u.getPlacas());
        txtModelo.setText(u.getModeloVehiculo());
        txtZona.setText(u.getZonaBase());
        txtSaldo.setText(Double.toString(u.getSaldoMonedero()));
        cmbEstado.setSelectedItem(u.getEstado());
        UI.seleccionar(cmbPasajero, u.getCurpPasajero());
        UI.seleccionar(cmbConductor, u.getRfcConductor());
        if (u instanceof TaxiEstandar) {
            TaxiEstandar t = (TaxiEstandar) u;
            txtBanderazo.setText(Double.toString(t.getTarifaBanderazo()));
            txtCapacidad.setText(Integer.toString(t.getCapacidadPasajeros()));
        } else if (u instanceof TaxiEjecutivoVIP) {
            TaxiEjecutivoVIP v = (TaxiEjecutivoVIP) u;
            chkAire.setSelected(v.isAireAcondicionado());
            chkWifi.setSelected(v.isWifiABordo());
            txtTarifaPref.setText(Double.toString(v.getTarifaPreferencial()));
        }
        resaltarFolio = u.getFolioUnidad();
        cargando = true;
        UI.seleccionar(cmbArbolPas, u.getCurpPasajero());
        cargando = false;
    }

    private void buscar() {
        sis.unidades.exigirNoVacia();
        String f = Validador.folio(txtBuscar.getText());
        UnidadServicioTaxi u = sis.unidades.buscar(f);
        if (u == null) throw new ReglaNegocioException("No existe una unidad con folio " + f + ".");
        sis.unidades.irA(f);
        mostrar(u);
        salida.setText("Encontrada:\n" + u);
        refrescar();
    }

    private void modificar() {
        UnidadServicioTaxi u = existente();
        UnidadServicioTaxi nueva = construir(u.getFolioUnidad());
        if (nueva.getClass() != u.getClass()) {
            throw new ReglaNegocioException("No se puede cambiar la modalidad de una unidad ya registrada.");
        }
        // el saldo solo cambia con movimientos (Modulo 5); el pasajero y conductor son el enlace del contrato
        u.setPlacas(nueva.getPlacas());
        u.setModeloVehiculo(nueva.getModeloVehiculo());
        u.setZonaBase(nueva.getZonaBase());
        u.setEstado(nueva.getEstado());
        if (u instanceof TaxiEstandar) {
            ((TaxiEstandar) u).setTarifaBanderazo(((TaxiEstandar) nueva).getTarifaBanderazo());
            ((TaxiEstandar) u).setCapacidadPasajeros(((TaxiEstandar) nueva).getCapacidadPasajeros());
        } else {
            ((TaxiEjecutivoVIP) u).setAireAcondicionado(((TaxiEjecutivoVIP) nueva).isAireAcondicionado());
            ((TaxiEjecutivoVIP) u).setWifiABordo(((TaxiEjecutivoVIP) nueva).isWifiABordo());
            ((TaxiEjecutivoVIP) u).setTarifaPreferencial(((TaxiEjecutivoVIP) nueva).getTarifaPreferencial());
        }
        salida.setText("Modificada (el saldo solo cambia con movimientos, el pasajero/conductor son el enlace del contrato):\n" + u);
        cambio();
    }

    private void eliminar() {
        UnidadServicioTaxi u = existente();
        if (!UI.confirmar(this, "¿Eliminar la unidad " + u.getFolioUnidad() + " (" + u.getPlacas() + ")?")) return;
        sis.eliminarUnidad(u.getFolioUnidad());     // bloquea si esta en viaje o con saldo pendiente
        salida.setText("Unidad " + u.getFolioUnidad() + " eliminada de la lista circular. El árbol del pasajero se regeneró.");
        limpiar();
        cambio();
    }

    private void mover(boolean adelante) {
        UnidadServicioTaxi u = adelante ? sis.unidades.siguiente() : sis.unidades.anterior();
        mostrar(u);
        salida.setText((adelante ? "Siguiente" : "Anterior") + " nodo del ciclo:\n" + u);
        refrescar();
    }

    private void recorrer() {
        sis.unidades.exigirNoVacia();
        StringBuilder sb = new StringBuilder("Recorrido de UNA vuelta completa (" + sis.unidades.tamano() + " nodo(s)):\n");
        int[] i = {0};
        sis.unidades.recorrer(u -> sb.append(++i[0]).append(". ").append(u.getFolioUnidad()).append("  ")
                .append(u.getModalidad()).append("  ").append(u.getEstado()).append("\n"));
        sb.append("↻ vuelve a: ").append(sis.unidades.primero().getFolioUnidad());
        salida.setText(sb.toString());
    }

    private void limpiar() {
        txtFolio.setText("");
        txtBuscar.setText("");
        txtPlacas.setText("");
        txtModelo.setText("");
        txtZona.setText("");
        txtSaldo.setText("0");
        cmbEstado.setSelectedItem(EstadoServicio.DISPONIBLE);
        resaltarFolio = null;
        refrescarArbol();
    }

    private void recorrerArbol(int tipo) {
        String curp = UI.clave(cmbArbolPas);
        if (curp == null) throw new ReglaNegocioException("No hay pasajeros registrados.");
        if (arbol.estaVacio()) throw new ReglaNegocioException("El árbol del pasajero " + curp + " está vacío: no tiene unidades de servicio.");
        StringBuilder sb = new StringBuilder();
        String nombre = tipo == 0 ? "Inorden (izq, raíz, der)" : tipo == 1 ? "Preorden (raíz, izq, der)" : "Postorden (izq, der, raíz)";
        sb.append(nombre).append(": ");
        int[] i = {0};
        taxi.estructuras.Visitante<UnidadServicioTaxi> v = u -> {
            if (i[0]++ > 0) sb.append(" , ");
            sb.append(u.getFolioUnidad());
        };
        if (tipo == 0) arbol.inorden(v); else if (tipo == 1) arbol.preorden(v); else arbol.postorden(v);
        salida.setText(sb.toString());
    }

    private void refrescarArbol() {
        String curp = UI.clave(cmbArbolPas);
        arbol = sis.arbolDePasajero(curp);
        lienzoArbol.setArbol(arbol, resaltarFolio);
        lblArbol.setText(curp == null ? "  (sin pasajeros)"
                : "  Pasajero " + curp + " — nodos: " + arbol.tamano() + ", altura: " + arbol.altura()
                + (arbol.estaVacio() ? "" : ", raíz: " + arbol.getRaiz().getDato().getClave()));
    }

    @Override
    void refrescar() {
        cargando = true;
        UI.llenarCombo(cmbPasajero, sis.pasajeros.aTextos(p -> p.getCurp() + " - " + p.getNombreCompleto()));
        UI.llenarCombo(cmbConductor, sis.conductores.aTextos(c -> c.getRfc() + " - " + c.getNombreCompleto()));
        UI.llenarCombo(cmbArbolPas, sis.pasajeros.aTextos(p -> p.getCurp() + " - " + p.getNombreCompleto()));
        cargando = false;
        visor.setDatos(sis.unidades.aTextos(u -> u.getFolioUnidad() + "\n"
                + (u instanceof TaxiEjecutivoVIP ? "VIP" : "Estándar") + " · " + u.getEstado()
                + "\n$" + String.format("%.2f", u.getSaldoMonedero()) + " · " + u.getPlacas()),
                sis.unidades.indiceCursor());
        refrescarArbol();
    }
}
