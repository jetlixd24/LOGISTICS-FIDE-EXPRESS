/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logisticsfideexpress.vista.transportista;

/**
 *
 * @author JETLI
 */


import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import logisticsfideexpress.modelo.AsignacionViaje;
import logisticsfideexpress.servicio.ServiceFactory;
import logisticsfideexpress.vista.componentes.BotonRedondeado;
import logisticsfideexpress.vista.componentes.Estilo;
import logisticsfideexpress.vista.componentes.Formato;
import logisticsfideexpress.vista.componentes.FrmBase;
import logisticsfideexpress.vista.componentes.Tema;

/** El transportista consulta los viajes hechos con sus vehiculos. */
public class FrmViajesAsignados extends FrmBase {

    private final ServiceFactory gestor;
    private final DefaultTableModel modelo = new DefaultTableModel(new String[]{"Servicio", "Origen",
        "Destino", "Cliente", "Placa", "Conductor", "Salida", "Llegada", "Viaje", "Servicio"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);
    private final JComboBox<String> cmbFiltro = new JComboBox<>(new String[]{"Todos", "Activos", "Finalizados"});
    private final JLabel lblTotal = new JLabel(" ");
    private final BotonRedondeado btnActualizar = Estilo.botonSecundario("Actualizar");

    public FrmViajesAsignados(ServiceFactory gestor) {
        super("Viajes asignados", 1200, 600);
        this.gestor = gestor;
        cmbFiltro.setFont(Tema.NORMAL);
        lblTotal.setFont(Tema.SUBTITULO);
        lblTotal.setForeground(Tema.AZUL);

        JPanel izq = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        izq.setOpaque(false);
        izq.add(Estilo.etiqueta("Mostrar:"));
        izq.add(cmbFiltro);
        izq.add(lblTotal);
        JPanel der = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        der.setOpaque(false);
        der.add(btnActualizar);
        JPanel barra = new JPanel(new BorderLayout());
        barra.setOpaque(false);
        barra.add(izq, BorderLayout.CENTER);
        barra.add(der, BorderLayout.EAST);

        getContenido().setLayout(new BorderLayout(0, 12));
        getContenido().add(barra, BorderLayout.NORTH);
        getContenido().add(Estilo.tabla(tabla), BorderLayout.CENTER);

        cmbFiltro.addActionListener(e -> refrescar());
        btnActualizar.addActionListener(e -> refrescar());
        refrescar();
    }

    private void refrescar() {
        try {
            String filtro = (String) cmbFiltro.getSelectedItem();
            modelo.setRowCount(0);
            int n = 0;
            for (AsignacionViaje a : gestor.getPanelTransportista().misViajes()) {
                boolean activa = AsignacionViaje.ACTIVA.equals(a.getEstado());
                if (("Activos".equals(filtro) && !activa) || ("Finalizados".equals(filtro) && activa)) {
                    continue;
                }
                modelo.addRow(new Object[]{a.getServicio().getId(), a.getServicio().getOrigen(),
                    a.getServicio().getDestino(), a.getServicio().getCliente().getRazonSocial(),
                    a.getVehiculo().getPlaca(), a.getConductor().getNombre(),
                    a.getFechaSalida().format(Formato.FECHA),
                    a.getFechaLlegada() == null ? "-" : a.getFechaLlegada().format(Formato.FECHA),
                    a.getEstado(), a.getServicio().getEstado()});
                n++;
            }
            lblTotal.setText("   " + n + " viaje(s)");
        } catch (Exception ex) {
            error(ex);
        }
    }
}