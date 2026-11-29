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
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import logisticsfideexpress.modelo.Vehiculo;
import logisticsfideexpress.modelo.VehiculoAfiliado;
import logisticsfideexpress.servicio.ServiceFactory;
import logisticsfideexpress.vista.componentes.BotonRedondeado;
import logisticsfideexpress.vista.componentes.Estilo;
import logisticsfideexpress.vista.componentes.Formato;
import logisticsfideexpress.vista.componentes.FrmBase;
import logisticsfideexpress.vista.componentes.Tema;

/** El transportista consulta los vehiculos afiliados a su nombre. */
public class FrmMisVehiculos extends FrmBase {

    private final ServiceFactory gestor;
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"Placa", "Marca", "Capacidad (kg)", "Tarifa acordada", "Estado"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);
    private final JLabel lblTotal = new JLabel(" ");
    private final BotonRedondeado btnActualizar = Estilo.botonSecundario("Actualizar");

    public FrmMisVehiculos(ServiceFactory gestor) {
        super("Mis vehiculos", 900, 540);
        this.gestor = gestor;
        lblTotal.setFont(Tema.SUBTITULO);
        lblTotal.setForeground(Tema.AZUL);

        JPanel barra = new JPanel(new BorderLayout());
        barra.setOpaque(false);
        barra.add(lblTotal, BorderLayout.CENTER);
        JPanel der = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        der.setOpaque(false);
        der.add(btnActualizar);
        barra.add(der, BorderLayout.EAST);

        getContenido().setLayout(new BorderLayout(0, 12));
        getContenido().add(barra, BorderLayout.NORTH);
        getContenido().add(Estilo.tabla(tabla), BorderLayout.CENTER);

        btnActualizar.addActionListener(e -> refrescar());
        refrescar();
    }

    private void refrescar() {
        try {
            modelo.setRowCount(0);
            int n = 0;
            for (Vehiculo v : gestor.getPanelTransportista().misVehiculos()) {
                String tarifa = v instanceof VehiculoAfiliado va ? Formato.moneda(va.getTarifaAcordada()) : "-";
                modelo.addRow(new Object[]{v.getPlaca(), v.getMarca(), v.getCapacidadKg(), tarifa, v.getEstado()});
                n++;
            }
            lblTotal.setText(n + " vehiculo(s) afiliado(s)");
        } catch (Exception ex) {
            error(ex);
        }
    }
}