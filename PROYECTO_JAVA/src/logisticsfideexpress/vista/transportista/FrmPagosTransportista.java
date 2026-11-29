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
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import logisticsfideexpress.modelo.Factura;
import logisticsfideexpress.modelo.Pago;
import logisticsfideexpress.servicio.ServiceFactory;
import logisticsfideexpress.vista.componentes.BotonRedondeado;
import logisticsfideexpress.vista.componentes.Estilo;
import logisticsfideexpress.vista.componentes.Formato;
import logisticsfideexpress.vista.componentes.FrmBase;
import logisticsfideexpress.vista.componentes.Tema;

/** El transportista consulta sus facturas por cobrar y los pagos que ha recibido. */
public class FrmPagosTransportista extends FrmBase {

    private final ServiceFactory gestor;
    private final DefaultTableModel modeloFacturas = nuevoModelo(
            "Factura", "Fecha", "Total", "Saldo", "Estado");
    private final DefaultTableModel modeloPagos = nuevoModelo(
            "N. pago", "Fecha", "Factura", "Monto", "Metodo");
    private final JLabel lblFacturas = new JLabel(" ");
    private final JLabel lblPagos = new JLabel(" ");

    public FrmPagosTransportista(ServiceFactory gestor) {
        super("Mis pagos", 980, 580);
        this.gestor = gestor;

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Mis facturas", panel(modeloFacturas, lblFacturas));
        tabs.addTab("Pagos recibidos", panel(modeloPagos, lblPagos));
        tabs.addChangeListener(e -> refrescar());

        getContenido().setLayout(new BorderLayout());
        getContenido().add(tabs, BorderLayout.CENTER);
        refrescar();
    }

    private static DefaultTableModel nuevoModelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    private JPanel panel(DefaultTableModel modelo, JLabel resumen) {
        resumen.setFont(Tema.SUBTITULO);
        resumen.setForeground(Tema.AZUL);
        BotonRedondeado btn = Estilo.botonSecundario("Actualizar");
        btn.addActionListener(e -> refrescar());
        JPanel der = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        der.setOpaque(false);
        der.add(btn);
        JPanel barra = new JPanel(new BorderLayout());
        barra.setOpaque(false);
        barra.add(resumen, BorderLayout.CENTER);
        barra.add(der, BorderLayout.EAST);

        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        p.add(barra, BorderLayout.NORTH);
        p.add(Estilo.tabla(new JTable(modelo)), BorderLayout.CENTER);
        return p;
    }

    private void refrescar() {
        try {
            modeloFacturas.setRowCount(0);
            double saldo = 0;
            int n = 0;
            for (Factura f : gestor.getPanelTransportista().misFacturas()) {
                modeloFacturas.addRow(new Object[]{f.getNumero(), f.getFecha().format(Formato.FECHA),
                    Formato.moneda(f.getTotal()), Formato.moneda(f.getSaldo()), f.getEstado()});
                saldo += f.getSaldo();
                n++;
            }
            lblFacturas.setText(n + " factura(s)   |   Saldo pendiente de cobro: " + Formato.moneda(saldo));

            modeloPagos.setRowCount(0);
            double cobrado = 0;
            for (Pago p : gestor.getPanelTransportista().misPagos()) {
                modeloPagos.addRow(new Object[]{p.getId(), p.getFecha().format(Formato.FECHA),
                    p.getFactura().getNumero(), Formato.moneda(p.getMonto()), p.getMetodo()});
                cobrado += p.getMonto();
            }
            lblPagos.setText("Total recibido: " + Formato.moneda(cobrado));
        } catch (Exception ex) {
            error(ex);
        }
    }
}