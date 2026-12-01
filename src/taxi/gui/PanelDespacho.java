package taxi.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import taxi.logica.Sistema;
import taxi.modelo.ReglaNegocioException;
import taxi.modelo.TurnoDespacho;

/** Modulo 4: fila dinamica de prioridad (Prioridad 1 adulto mayor, 2 corporativo/VIP, 3 general; FIFO por nivel). */
final class PanelDespacho extends PanelBase {
    private final JComboBox<String> cmbPasajero = new JComboBox<String>();
    private final PanelCajas visor = new PanelCajas(PanelCajas.Modo.COLA,
            "Fila vacía: no hay pasajeros esperando taxi en la central.");
    private final JTextArea salida = UI.areaSalida(8);
    private final JLabel lblResumen = new JLabel(" ");

    PanelDespacho(Sistema sis, VentanaPrincipal ventana) {
        super(sis, ventana);
        cmbPasajero.setPrototypeDisplayValue("GOMA900515HJCRRL09 - Alberto Gómez Martínez");

        JPanel solicitud = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        solicitud.add(new JLabel("Pasajero que solicita taxi (CURP):"));
        solicitud.add(cmbPasajero);
        solicitud.add(UI.boton("Solicitar taxi (encolar por prioridad)", UI.seguro(this, this::solicitar)));
        UI.conTitulo(solicitud, "Solicitud en la central");

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        acciones.add(UI.boton("Asignar unidad / despachar frente", UI.seguro(this, this::despachar)));
        acciones.add(UI.boton("Consultar siguiente (peek)", UI.seguro(this, this::peek)));
        acciones.add(UI.boton("Contar en espera", UI.seguro(this, this::contar)));
        acciones.add(UI.boton("¿Fila vacía?", UI.seguro(this, this::vacia)));
        UI.conTitulo(acciones, "Operaciones de la fila");

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(solicitud, BorderLayout.NORTH);
        norte.add(acciones, BorderLayout.CENTER);
        norte.add(lblResumen, BorderLayout.SOUTH);
        add(norte, BorderLayout.NORTH);

        add(UI.scroll(visor, "Fila de prioridad (frente → final), en tiempo real"), BorderLayout.CENTER);
        JPanel sur = new JPanel(new BorderLayout());
        sur.add(UI.scroll(salida, "Resultados"), BorderLayout.CENTER);
        sur.setPreferredSize(new Dimension(10, 170));
        add(sur, BorderLayout.SOUTH);
        refrescar();
    }

    private void solicitar() {
        String curp = UI.clave(cmbPasajero);
        if (curp == null) throw new ReglaNegocioException("No hay pasajeros registrados. Registre uno en el módulo de Pasajeros.");
        TurnoDespacho t = sis.solicitarTurno(curp);
        salida.setText("Turno encolado (prioridad " + t.getPrioridad() + "; dentro de cada nivel se respeta el orden de llegada):\n" + t);
        cambio();
    }

    private void despachar() {
        salida.setText(sis.despachar());            // lanza error comprensible si la fila esta vacia
        cambio();
    }

    private void peek() {
        salida.setText("Siguiente en la fila (sin sacarlo):\n" + sis.fila.peek());
    }

    private void contar() {
        salida.setText("Solicitudes en espera: " + sis.fila.tamano());
    }

    private void vacia() {
        salida.setText(sis.fila.estaVacia() ? "Sí: la fila está vacía." : "No: hay " + sis.fila.tamano() + " solicitud(es) en espera.");
    }

    @Override
    void refrescar() {
        UI.llenarCombo(cmbPasajero, sis.pasajeros.aTextos(p -> p.getCurp() + " - " + p.getNombreCompleto()));
        visor.setDatos(sis.fila.aTextos(t -> "P" + t.getPrioridad() + " · " + t.getCurp() + "\n" + t.getNombre()
                + "\n" + t.getHoraSolicitud().toLocalTime().withNano(0)), -1);
        lblResumen.setText("  En espera: " + sis.fila.tamano()
                + (sis.fila.estaVacia() ? "" : "   |   Frente: " + sis.fila.peek().getNombre()));
    }
}
