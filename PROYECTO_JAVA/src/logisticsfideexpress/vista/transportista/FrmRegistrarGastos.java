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
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import logisticsfideexpress.modelo.AsignacionViaje;
import logisticsfideexpress.modelo.CostoViaje;
import logisticsfideexpress.modelo.ServicioTransporte;
import logisticsfideexpress.modelo.enums.EstadoGasto;
import logisticsfideexpress.modelo.enums.EstadoServicio;
import logisticsfideexpress.servicio.ServiceFactory;
import logisticsfideexpress.vista.componentes.BotonRedondeado;
import logisticsfideexpress.vista.componentes.Estilo;
import logisticsfideexpress.vista.componentes.Formato;
import logisticsfideexpress.vista.componentes.Formulario;
import logisticsfideexpress.vista.componentes.FrmCrudBase;
import logisticsfideexpress.vista.componentes.Opcion;
import logisticsfideexpress.vista.componentes.Tema;

/** El transportista reporta los gastos de sus viajes; el administrador los aprueba o rechaza. */
@SuppressWarnings("unchecked")
public class FrmRegistrarGastos extends FrmCrudBase {

    private final ServiceFactory gestor;
    private final DefaultTableModel modelo = modelo("ID", "Servicio N.", "Ruta", "Tipo de gasto", "Monto",
            "Fecha", "Estado", "Reportado por");
    private final JTable tabla = new JTable(modelo);
    private final JComboBox<Opcion<ServicioTransporte>> cmbServicio = new JComboBox<>();
    private final JComboBox<String> cmbTipo = new JComboBox<>(new String[]{"combustible", "peaje",
        "viaticos", "mantenimiento", "estiba", "otros"});
    private final JTextField txtMonto = Estilo.campo();
    private final JTextField txtFecha = Estilo.campo();
    private final JLabel lblTotal = new JLabel(" ");
    private final BotonRedondeado btnRegistrar = Estilo.botonPrimario("Registrar gasto");

    public FrmRegistrarGastos(ServiceFactory gestor) {
        super("Registrar gastos del viaje", 1320, 740);
        this.gestor = gestor;
        cmbServicio.setFont(Tema.NORMAL);
        cmbTipo.setFont(Tema.NORMAL);
        cmbTipo.setEditable(true);
        lblTotal.setFont(Tema.NEGRITA);
        lblTotal.setForeground(Tema.AZUL);

        Formulario f = new Formulario();
        f.agregar("Viaje (asignado, en ruta o entregado)", cmbServicio);
        f.agregar("Tipo de gasto (puedes escribir otro)", cmbTipo);
        f.agregar("Monto (S/)", txtMonto);
        f.agregar("Fecha AAAA-MM-DD (vacio = hoy)", txtFecha);

        JPanel botones = new JPanel(new GridLayout(0, 1, 0, 8));
        botones.setOpaque(false);
        botones.add(btnRegistrar);

        JPanel barra = new JPanel(new BorderLayout());
        barra.setOpaque(false);
        barra.add(lblTotal, BorderLayout.CENTER);

        montar("Nuevo gasto", f, botones, barra, tabla);

        btnRegistrar.addActionListener(e -> registrar());
        cargarViajes();
        refrescar();
    }

    private void cargarViajes() {
        try {
            cmbServicio.removeAllItems();
            Map<Integer, ServicioTransporte> unicos = new LinkedHashMap<>();
            for (AsignacionViaje a : gestor.getPanelTransportista().misViajes()) {
                ServicioTransporte s = a.getServicio();
                EstadoServicio e = s.getEstado();
                if (e == EstadoServicio.ASIGNADO || e == EstadoServicio.EN_RUTA || e == EstadoServicio.ENTREGADO) {
                    unicos.put(s.getId(), s);
                }
            }
            for (ServicioTransporte s : unicos.values()) {
                cmbServicio.addItem(new Opcion<>(s, "N. " + s.getId() + " - " + s.getCliente().getRazonSocial()
                        + ": " + s.getOrigen() + " -> " + s.getDestino() + " [" + s.getEstado() + "]"));
            }
        } catch (Exception ex) {
            error(ex);
        }
    }

    private void refrescar() {
        try {
            modelo.setRowCount(0);
            double aprobado = 0;
            double pendiente = 0;
            for (CostoViaje c : gestor.getCostos().misGastos()) {
                ServicioTransporte s = c.getServicio();
                modelo.addRow(new Object[]{c.getId(), s.getId(), s.getOrigen() + " -> " + s.getDestino(),
                    c.getTipo(), Formato.moneda(c.getMonto()), c.getFecha().format(Formato.FECHA),
                    c.getEstado(), c.getReportadoPor() == null ? "-" : c.getReportadoPor().getNombre()});
                if (c.getEstado() == EstadoGasto.APROBADO) {
                    aprobado += c.getMonto();
                } else if (c.getEstado() == EstadoGasto.PENDIENTE) {
                    pendiente += c.getMonto();
                }
            }
            lblTotal.setText("Aprobados: " + Formato.moneda(aprobado)
                    + "   |   Pendientes de aprobacion: " + Formato.moneda(pendiente));
        } catch (Exception ex) {
            error(ex);
        }
    }

    private void registrar() {
        Opcion<ServicioTransporte> o = (Opcion<ServicioTransporte>) cmbServicio.getSelectedItem();
        if (o == null) {
            error("No tienes viajes asignados para registrar gastos.");
            return;
        }
        try {
            gestor.getCostos().reportarGasto(o.getValor().getId(), String.valueOf(cmbTipo.getSelectedItem()),
                    txtMonto.getText(), txtFecha.getText());
            info("Gasto registrado. Queda pendiente de aprobacion del administrador.");
            txtMonto.setText("");
            txtFecha.setText("");
            refrescar();
        } catch (Exception ex) {
            error(ex);
        }
    }
}