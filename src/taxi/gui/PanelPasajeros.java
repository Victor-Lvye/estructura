package taxi.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.time.LocalDate;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import taxi.logica.Sistema;
import taxi.logica.Validador;
import taxi.modelo.Pasajero;
import taxi.modelo.ReglaNegocioException;
import taxi.modelo.TipoPasajero;

/** Modulo 2: lista dinamica circular ordenada de pasajeros (clave = CURP). */
final class PanelPasajeros extends PanelBase {
    private final JTextField txtCurp = UI.campo(18);
    private final JTextField txtNombre = UI.campo(16);
    private final JTextField txtApellidos = UI.campo(16);
    private final JTextField txtTelefono = UI.campo(16);
    private final JTextField txtCorreo = UI.campo(16);
    private final JComboBox<TipoPasajero> cmbTipo = new JComboBox<TipoPasajero>(TipoPasajero.values());
    private final JTextField txtDireccion = UI.campo(16);
    private final JLabel lblFecha = new JLabel(LocalDate.now() + " (automática)");
    private final PanelCajas visor = new PanelCajas(PanelCajas.Modo.LISTA_CIRCULAR,
            "Lista circular vacía: registre un pasajero para ver sus nodos.");
    private final JTextArea salida = UI.areaSalida(9);

    PanelPasajeros(Sistema sis, VentanaPrincipal ventana) {
        super(sis, ventana);
        Formulario f = new Formulario();
        f.agregar("CURP (18):", txtCurp);
        f.agregar("Nombre(s):", txtNombre);
        f.agregar("Apellidos:", txtApellidos);
        f.agregar("Teléfono (10):", txtTelefono);
        f.agregar("Correo:", txtCorreo);
        f.agregar("Tipo de pasajero:", cmbTipo);
        f.agregar("Dirección frecuente:", txtDireccion);
        f.agregar("Fecha de registro:", lblFecha);

        JPanel botones = new JPanel(new GridLayout(0, 2, 4, 4));
        botones.add(UI.boton("Insertar (ordenado)", UI.seguro(this, this::insertar)));
        botones.add(UI.boton("Buscar por CURP", UI.seguro(this, this::buscar)));
        botones.add(UI.boton("Modificar", UI.seguro(this, this::modificar)));
        botones.add(UI.boton("Eliminar por CURP", UI.seguro(this, this::eliminar)));
        botones.add(UI.boton("◀ Anterior (cíclico)", UI.seguro(this, () -> mover(false))));
        botones.add(UI.boton("Siguiente ▶ (cíclico)", UI.seguro(this, () -> mover(true))));
        botones.add(UI.boton("Recorrer ciclo completo", UI.seguro(this, this::recorrer)));
        botones.add(UI.boton("Limpiar formulario", UI.seguro(this, this::limpiar)));

        JPanel izq = new JPanel(new BorderLayout(6, 6));
        izq.add(f, BorderLayout.NORTH);
        izq.add(UI.arriba(botones), BorderLayout.CENTER);
        UI.conTitulo(izq, "Captura / edición de pasajero");
        izq.setPreferredSize(new Dimension(440, 10));
        add(izq, BorderLayout.WEST);

        JPanel der = new JPanel(new BorderLayout(6, 6));
        der.add(UI.scroll(visor, "Lista circular ordenada por CURP (en tiempo real)"), BorderLayout.CENTER);
        JPanel sur = new JPanel(new BorderLayout());
        sur.add(UI.scroll(salida, "Resultados"), BorderLayout.CENTER);
        sur.setPreferredSize(new Dimension(10, 190));
        der.add(sur, BorderLayout.SOUTH);
        add(der, BorderLayout.CENTER);
        refrescar();
    }

    private Pasajero leer() {
        return new Pasajero(
                Validador.curp(txtCurp.getText()),
                Validador.nombre("Nombre", txtNombre.getText()),
                Validador.nombre("Apellidos", txtApellidos.getText()),
                Validador.telefono(txtTelefono.getText()),
                Validador.correo(txtCorreo.getText()),
                (TipoPasajero) cmbTipo.getSelectedItem(),
                Validador.requerido("Dirección frecuente", txtDireccion.getText()),
                LocalDate.now());
    }

    private void mostrar(Pasajero p) {
        txtCurp.setText(p.getCurp());
        txtNombre.setText(p.getNombre());
        txtApellidos.setText(p.getApellidos());
        txtTelefono.setText(p.getTelefono());
        txtCorreo.setText(p.getCorreo());
        cmbTipo.setSelectedItem(p.getTipoPasajero());
        txtDireccion.setText(p.getDireccionFrecuente());
        lblFecha.setText(p.getFechaRegistro() + "");
    }

    private void limpiar() {
        for (JTextField t : new JTextField[]{txtCurp, txtNombre, txtApellidos, txtTelefono, txtCorreo, txtDireccion}) t.setText("");
        lblFecha.setText(LocalDate.now() + " (automática)");
    }

    private void insertar() {
        Pasajero p = leer();
        sis.registrarPasajero(p);
        salida.setText("Insertado en orden alfabético por CURP:\n" + p);
        limpiar();
        cambio();
    }

    private Pasajero existente() {
        sis.pasajeros.exigirNoVacia();
        String curp = Validador.curp(txtCurp.getText());
        Pasajero p = sis.pasajeros.buscar(curp);
        if (p == null) throw new ReglaNegocioException("No existe un pasajero con CURP " + curp + ".");
        return p;
    }

    private void buscar() {
        Pasajero p = existente();
        sis.pasajeros.irA(p.getCurp());
        mostrar(p);
        salida.setText("Encontrado:\n" + p);
        refrescar();
    }

    private void modificar() {
        Pasajero p = existente();
        Pasajero nuevo = leer();
        p.setNombre(nuevo.getNombre());
        p.setApellidos(nuevo.getApellidos());
        p.setTelefono(nuevo.getTelefono());
        p.setCorreo(nuevo.getCorreo());
        p.setTipoPasajero(nuevo.getTipoPasajero());
        p.setDireccionFrecuente(nuevo.getDireccionFrecuente());
        salida.setText("Modificado:\n" + p);
        cambio();
    }

    private void eliminar() {
        Pasajero p = existente();
        if (!UI.confirmar(this, "¿Eliminar al pasajero " + p.getCurp() + " (" + p.getNombreCompleto() + ")?")) return;
        sis.eliminarPasajero(p.getCurp());      // valida unidades activas y turnos pendientes
        salida.setText("Eliminado " + p.getCurp() + ". Los punteros circulares se reajustaron.");
        limpiar();
        cambio();
    }

    private void mover(boolean adelante) {
        Pasajero p = adelante ? sis.pasajeros.siguiente() : sis.pasajeros.anterior();
        mostrar(p);
        salida.setText((adelante ? "Siguiente" : "Anterior") + " nodo del ciclo:\n" + p);
        refrescar();
    }

    private void recorrer() {
        sis.pasajeros.exigirNoVacia();
        StringBuilder sb = new StringBuilder("Recorrido de UNA vuelta completa (" + sis.pasajeros.tamano() + " nodo(s)):\n");
        int[] i = {0};
        sis.pasajeros.recorrer(p -> sb.append(++i[0]).append(". ").append(p.getCurp()).append("  ")
                .append(p.getNombreCompleto()).append("  [").append(p.getTipoPasajero()).append("]\n"));
        sb.append("↻ vuelve a: ").append(sis.pasajeros.primero().getCurp());
        salida.setText(sb.toString());
    }

    @Override
    void refrescar() {
        visor.setDatos(sis.pasajeros.aTextos(p -> p.getCurp() + "\n" + p.getNombreCompleto() + "\nPrioridad " + p.getTipoPasajero().getPrioridad()),
                sis.pasajeros.indiceCursor());
    }
}
