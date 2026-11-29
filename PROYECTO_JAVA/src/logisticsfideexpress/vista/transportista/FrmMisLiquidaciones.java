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
import java.util.ArrayList;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import logisticsfideexpress.modelo.DetalleLiquidacion;
import logisticsfideexpress.modelo.Liquidacion;
import logisticsfideexpress.servicio.ServiceFactory;
import logisticsfideexpress.vista.componentes.BotonRedondeado;
import logisticsfideexpress.vista.componentes.Estilo;
import logisticsfideexpress.vista.componentes.Formato;
import logisticsfideexpress.vista.componentes.FrmBase;
import logisticsfideexpress.vista.componentes.Tema;

/** El transportista consulta las liquidaciones de los viajes hechos con sus vehiculos. */
public class FrmMisLiquidaciones extends FrmBase {

    private final ServiceFactory gestor;
    private final List<Liquidacion> actuales = new ArrayList<>();
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"N. liquidacion", "Servicio", "Origen", "Destino", "Fecha", "Gastos del viaje"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);
    private final JLabel lblTotal = new JLabel(" ");
    private final BotonRedondeado btnDetalle = Estilo.botonPrimario("Ver detalle");
    private final BotonRedondeado btnActualizar = Estilo.botonSecundario("Actualizar");

    public FrmMisLiquidaciones(ServiceFactory gestor) {
        super("Mis liquidaciones", 1000, 580);
        this.gestor = gestor;
        lblTotal.setFont(Tema.SUBTITULO);
        lblTotal.setForeground(Tema.AZUL);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel der = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        der.setOpaque(false);
        der.add(btnActualizar);
        der.add(btnDetalle);
        JPanel barra = new JPanel(new BorderLayout());
        barra.setOpaque(false);
        barra.add(lblTotal, BorderLayout.CENTER);
        barra.add(der, BorderLayout.EAST);

        getContenido().setLayout(new BorderLayout(0, 12));
        getContenido().add(barra, BorderLayout.NORTH);
        getContenido().add(Estilo.tabla(tabla), BorderLayout.CENTER);

        btnActualizar.addActionListener(e -> refrescar());
        btnDetalle.addActionListener(e -> verDetalle());
        refrescar();
    }

    private void refrescar() {
        try {
            actuales.clear();
            modelo.setRowCount(0);
            double total = 0;
            for (Liquidacion l : gestor.getPanelTransportista().misLiquidaciones()) {
                actuales.add(l);
                total += l.getTotalGastos();
                modelo.addRow(new Object[]{l.getId(), l.getServicio().getId(), l.getServicio().getOrigen(),
                    l.getServicio().getDestino(), l.getFecha().format(Formato.FECHA),
                    Formato.moneda(l.getTotalGastos())});
            }
            lblTotal.setText(actuales.size() + " liquidacion(es)   |   Gastos acumulados: " + Formato.moneda(total));
        } catch (Exception ex) {
            error(ex);
        }
    }

    private void verDetalle() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            error("Seleccione una liquidacion de la tabla.");
            return;
        }
        Liquidacion l = actuales.get(fila);
        StringBuilder sb = new StringBuilder();
        for (DetalleLiquidacion d : l.getDetalles()) {
            sb.append(d.getConcepto()).append("   ").append(Formato.moneda(d.getMonto())).append("\n");
        }
        if (l.getDetalles().isEmpty()) {
            sb.append("Esta liquidacion no tiene gastos registrados.");
        }
        JTextArea area = new JTextArea(sb.toString(), 10, 40);
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area),
                "Liquidacion " + l.getId() + " - servicio " + l.getServicio().getId(), JOptionPane.PLAIN_MESSAGE);
    }
}