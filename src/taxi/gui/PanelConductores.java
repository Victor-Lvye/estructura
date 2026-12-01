package taxi.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import taxi.logica.Sistema;
import taxi.logica.Validador;
import taxi.modelo.ConductorTaxi;
import taxi.modelo.ReglaNegocioException;

/** Modulo 1: lista dinamica circular ordenada de conductores (clave = RFC). */
final class PanelConductores extends PanelBase {
    private final JTextField txtRfc = UI.campo(16);
    private final JTextField txtNombre = UI.campo(16);
    private final JTextField txtApellidos = UI.campo(16);
    private final JTextField txtTelefono = UI.campo(16);
    private final JTextField txtCorreo = UI.campo(16);
    private final JTextField txtLicencia = UI.campo(16);
    private final JTextField txtBase = UI.campo(16);
    private final JTextField txtSalario = UI.campo(16);
    private final PanelCajas visor = new PanelCajas(PanelCajas.Modo.LISTA_CIRCULAR,
            "Lista circular vacía: registre un conductor para ver sus nodos.");
    private final JTextArea salida = UI.areaSalida(9);

    PanelConductores(Sistema sis, VentanaPrincipal ventana) {
        super(sis, ventana);
        Formulario f = new Formulario();
        f.agregar("RFC (13):", txtRfc);
        f.agregar("Nombre(s):", txtNombre);
        f.agregar("Apellidos:", txtApellidos);
        f.agregar("Teléfono (10):", txtTelefono);
        f.agregar("Correo:", txtCorreo);
        f.agregar("No. de licencia:", txtLicencia);
        f.agregar("Base asignada:", txtBase);
        f.agregar("Salario ($):", txtSalario);

        JPanel botones = new JPanel(new GridLayout(0, 2, 4, 4));
        botones.add(UI.boton("Insertar (ordenado)", UI.seguro(this, this::insertar)));
        botones.add(UI.boton("Buscar por RFC", UI.seguro(this, this::buscar)));
        botones.add(UI.boton("Modificar", UI.seguro(this, this::modificar)));
        botones.add(UI.boton("Eliminar por RFC", UI.seguro(this, this::eliminar)));
        botones.add(UI.boton("◀ Anterior (cíclico)", UI.seguro(this, () -> mover(false))));
        botones.add(UI.boton("Siguiente ▶ (cíclico)", UI.seguro(this, () -> mover(true))));
        botones.add(UI.boton("Recorrer ciclo completo", UI.seguro(this, this::recorrer)));
        botones.add(UI.boton("Limpiar formulario", UI.seguro(this, this::limpiar)));

        JPanel izq = new JPanel(new BorderLayout(6, 6));
        izq.add(f, BorderLayout.NORTH);
        izq.add(UI.arriba(botones), BorderLayout.CENTER);
        UI.conTitulo(izq, "Captura / edición de conductor");
        izq.setPreferredSize(new Dimension(420, 10));
        add(izq, BorderLayout.WEST);

        JPanel der = new JPanel(new BorderLayout(6, 6));
        der.add(UI.scroll(visor, "Lista circular ordenada por RFC (en tiempo real)"), BorderLayout.CENTER);
        JPanel sur = new JPanel(new BorderLayout());
        sur.add(UI.scroll(salida, "Resultados"), BorderLayout.CENTER);
        sur.setPreferredSize(new Dimension(10, 190));
        der.add(sur, BorderLayout.SOUTH);
        add(der, BorderLayout.CENTER);
        refrescar();
    }

    private ConductorTaxi leer() {
        return new ConductorTaxi(
                Validador.rfc(txtRfc.getText()),
                Validador.nombre("Nombre", txtNombre.getText()),
                Validador.nombre("Apellidos", txtApellidos.getText()),
                Validador.telefono(txtTelefono.getText()),
                Validador.correo(txtCorreo.getText()),
                Validador.requerido("Número de licencia", txtLicencia.getText()),
                Validador.requerido("Base asignada", txtBase.getText()),
                Validador.noNegativo("Salario", txtSalario.getText()));
    }

    private void mostrar(ConductorTaxi c) {
        txtRfc.setText(c.getRfc());
        txtNombre.setText(c.getNombre());
        txtApellidos.setText(c.getApellidos());
        txtTelefono.setText(c.getTelefono());
        txtCorreo.setText(c.getCorreo());
        txtLicencia.setText(c.getNumeroLicencia());
        txtBase.setText(c.getBaseAsignada());
        txtSalario.setText(Double.toString(c.getSalario()));
    }

    private void limpiar() {
        for (JTextField t : new JTextField[]{txtRfc, txtNombre, txtApellidos, txtTelefono, txtCorreo, txtLicencia, txtBase, txtSalario}) {
            t.setText("");
        }
    }

    private void insertar() {
        ConductorTaxi c = leer();
        sis.registrarConductor(c);
        salida.setText("Insertado en orden lexicográfico (último → primero sigue enlazado):\n" + c);
        limpiar();
        cambio();
    }

    private ConductorTaxi existente() {
        sis.conductores.exigirNoVacia();
        String rfc = Validador.rfc(txtRfc.getText());
        ConductorTaxi c = sis.conductores.buscar(rfc);
        if (c == null) throw new ReglaNegocioException("No existe un conductor con RFC " + rfc + ".");
        return c;
    }

    private void buscar() {
        ConductorTaxi c = existente();
        sis.conductores.irA(c.getRfc());
        mostrar(c);
        salida.setText("Encontrado:\n" + c);
        refrescar();
    }

    private void modificar() {
        ConductorTaxi c = existente();
        ConductorTaxi nuevo = leer();           // valida todos los campos antes de tocar el nodo
        c.setNombre(nuevo.getNombre());
        c.setApellidos(nuevo.getApellidos());
        c.setTelefono(nuevo.getTelefono());
        c.setCorreo(nuevo.getCorreo());
        c.setNumeroLicencia(nuevo.getNumeroLicencia());
        c.setBaseAsignada(nuevo.getBaseAsignada());
        c.setSalario(nuevo.getSalario());
        salida.setText("Modificado:\n" + c);
        cambio();
    }

    private void eliminar() {
        ConductorTaxi c = existente();
        if (!UI.confirmar(this, "¿Eliminar al conductor " + c.getRfc() + " (" + c.getNombreCompleto() + ")?")) return;
        sis.eliminarConductor(c.getRfc());
        salida.setText("Eliminado " + c.getRfc() + ". Los punteros circulares se reajustaron (último → primero).");
        limpiar();
        cambio();
    }

    private void mover(boolean adelante) {
        ConductorTaxi c = adelante ? sis.conductores.siguiente() : sis.conductores.anterior();
        mostrar(c);
        salida.setText((adelante ? "Siguiente" : "Anterior") + " nodo del ciclo:\n" + c);
        refrescar();
    }

    private void recorrer() {
        sis.conductores.exigirNoVacia();
        StringBuilder sb = new StringBuilder("Recorrido de UNA vuelta completa (" + sis.conductores.tamano() + " nodo(s)):\n");
        int[] i = {0};
        sis.conductores.recorrer(c -> sb.append(++i[0]).append(". ").append(c.getRfc()).append("  ")
                .append(c.getNombreCompleto()).append("\n"));
        sb.append("↻ vuelve a: ").append(sis.conductores.primero().getRfc());
        salida.setText(sb.toString());
    }

    @Override
    void refrescar() {
        visor.setDatos(sis.conductores.aTextos(c -> c.getRfc() + "\n" + c.getNombreCompleto() + "\n" + c.getBaseAsignada()),
                sis.conductores.indiceCursor());
    }
}
