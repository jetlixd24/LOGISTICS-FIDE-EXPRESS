/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logisticsfideexpress.vista.administrativa;

/**
 *
 * @author JETLI
 */

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import logisticsfideexpress.modelo.Mantenimiento;
import logisticsfideexpress.modelo.Vehiculo;
import logisticsfideexpress.modelo.enums.EstadoMantenimiento;
import logisticsfideexpress.modelo.enums.TipoMantenimiento;
import logisticsfideexpress.servicio.ServiceFactory;
import logisticsfideexpress.vista.componentes.BotonRedondeado;
import logisticsfideexpress.vista.componentes.Estilo;
import logisticsfideexpress.vista.componentes.Formato;
import logisticsfideexpress.vista.componentes.Formulario;
import logisticsfideexpress.vista.componentes.FrmCrudBase;

/** Mantenimiento de vehículos: iniciar, finalizar y consultar el historial. */
public class FrmMantenimientos extends FrmCrudBase {

    private final ServiceFactory gestor;
    private final DefaultTableModel modelo
            = modelo("ID", "Vehiculo", "Tipo", "Descripcion", "Inicio", "Fin", "Costo", "Estado");
    private final JTable tabla = new JTable(modelo);
    private final JComboBox<String> cmbFiltro = new JComboBox<>(new String[]{"Todos", "EN_CURSO", "FINALIZADO"});
    private final JComboBox<Vehiculo> cmbVehiculo = new JComboBox<>();
    private final JComboBox<TipoMantenimiento> cmbTipo = new JComboBox<>(TipoMantenimiento.values());
    private final JTextField txtDescripcion = Estilo.campo();
    private final JTextField txtInicio = Estilo.campo();
    private final JTextField txtCosto = Estilo.campo();
    private final JTextField txtFin = Estilo.campo();
    private final BotonRedondeado btnRegistrar = Estilo.botonPrimario("Iniciar mantenimiento");
    private final BotonRedondeado btnFinalizar = Estilo.botonSecundario("Finalizar mantenimiento");
    private final BotonRedondeado btnNuevo = Estilo.botonSecundario("Nuevo / limpiar");
    private int idSeleccionado = 0;

    public FrmMantenimientos(ServiceFactory gestor) {
        super("Mantenimiento de vehiculos", 1180, 720);
        this.gestor = gestor;

        Formulario f = new Formulario();
        f.agregar("Vehiculo", cmbVehiculo);
        f.agregar("Tipo", cmbTipo);
        f.agregar("Descripcion", txtDescripcion);
        f.agregar("Fecha de inicio (AAAA-MM-DD, vacio = hoy)", txtInicio);
        f.agregar("Costo final S/ (al finalizar)", txtCosto);
        f.agregar("Fecha de fin (AAAA-MM-DD, vacio = hoy)", txtFin);

        JPanel botones = new JPanel(new GridLayout(0, 1, 0, 8));
        botones.setOpaque(false);
        botones.add(btnRegistrar);
        botones.add(btnFinalizar);
        botones.add(btnNuevo);

        JPanel barra = new JPanel(new BorderLayout(10, 0));
        barra.setOpaque(false);
        barra.add(Estilo.etiqueta("Filtrar por estado:"), BorderLayout.WEST);
        barra.add(cmbFiltro, BorderLayout.CENTER);

        montar("Datos del mantenimiento", f, botones, barra, tabla);

        btnRegistrar.addActionListener(e -> registrar());
        btnFinalizar.addActionListener(e -> finalizar());
        btnNuevo.addActionListener(e -> limpiar());
        cmbFiltro.addActionListener(e -> refrescar());
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seleccionar();
            }
        });
        cargarVehiculos();
        limpiar();
        refrescar();
    }

    private void cargarVehiculos() {
        try {
            cmbVehiculo.removeAllItems();
            for (Vehiculo v : gestor.getVehiculos().listar()) {
                cmbVehiculo.addItem(v);
            }
        } catch (Exception ex) {
            error(ex);
        }
    }

    private void refrescar() {
        try {
            String filtro = (String) cmbFiltro.getSelectedItem();
            List<Mantenimiento> lista = "Todos".equals(filtro)
                    ? gestor.getMantenimientos().listar()
                    : gestor.getMantenimientos().listar(EstadoMantenimiento.valueOf(filtro));
            modelo.setRowCount(0);
            for (Mantenimiento m : lista) {
                modelo.addRow(new Object[]{m.getId(), m.getVehiculo().getPlaca(), m.getTipo(),
                    m.getDescripcion(), m.getFechaInicio(),
                    m.getFechaFin() == null ? "-" : m.getFechaFin(),
                    Formato.moneda(m.getCosto()), m.getEstado()});
            }
        } catch (Exception ex) {
            error(ex);
        }
    }

    private void seleccionar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            return;
        }
        idSeleccionado = (int) modelo.getValueAt(fila, 0);
        boolean enCurso = modelo.getValueAt(fila, 7) == EstadoMantenimiento.EN_CURSO;
        modoSeleccion(true, enCurso);
    }

    private void limpiar() {
        idSeleccionado = 0;
        tabla.clearSelection();
        txtDescripcion.setText("");
        txtInicio.setText("");
        txtCosto.setText("");
        txtFin.setText("");
        modoSeleccion(false, false);
    }

    private void modoSeleccion(boolean haySeleccion, boolean enCurso) {
        btnRegistrar.setEnabled(!haySeleccion);
        btnFinalizar.setEnabled(haySeleccion && enCurso);
    }

    private void registrar() {
        try {
            Vehiculo v = (Vehiculo) cmbVehiculo.getSelectedItem();
            gestor.getMantenimientos().registrar(v == null ? 0 : v.getId(),
                    (TipoMantenimiento) cmbTipo.getSelectedItem(),
                    txtDescripcion.getText(), txtInicio.getText());
            info("Mantenimiento iniciado. El vehiculo quedo en MANTENIMIENTO.");
            limpiar();
            refrescar();
        } catch (Exception ex) {
            error(ex);
        }
    }

    private void finalizar() {
        if (!confirmar("Finalizar el mantenimiento? El vehiculo volvera a DISPONIBLE.")) {
            return;
        }
        try {
            gestor.getMantenimientos().finalizar(idSeleccionado, txtCosto.getText(), txtFin.getText());
            info("Mantenimiento finalizado. El vehiculo quedo DISPONIBLE.");
            limpiar();
            refrescar();
        } catch (Exception ex) {
            error(ex);
        }
    }
}