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
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import logisticsfideexpress.modelo.Proveedor;
import logisticsfideexpress.servicio.ServiceFactory;
import logisticsfideexpress.vista.componentes.BotonRedondeado;
import logisticsfideexpress.vista.componentes.Estilo;
import logisticsfideexpress.vista.componentes.Formulario;
import logisticsfideexpress.vista.componentes.FrmCrudBase;
import logisticsfideexpress.vista.componentes.CampoDocumento;

/** RF35: registrar, consultar, modificar, eliminar y reactivar proveedores. */
public class FrmProveedores extends FrmCrudBase {

    private final ServiceFactory gestor;
    private final DefaultTableModel modelo = modelo("ID", "RUC", "Razon social", "Telefono", "Estado");
    private final JTable tabla = new JTable(modelo);
    private final JTextField txtBuscar = Estilo.campo();
    private CampoDocumento txtRuc;   // antes: private final JTextField txtRuc = Estilo.campo(
    private final JTextField txtRazon = Estilo.campo();
    private final JTextField txtTelefono = Estilo.campo();
    private final BotonRedondeado btnRegistrar = Estilo.botonPrimario("Registrar proveedor");
    private final BotonRedondeado btnModificar = Estilo.botonSecundario("Guardar cambios");
    private final BotonRedondeado btnEliminar = Estilo.botonPeligro("Eliminar");
    private final BotonRedondeado btnActivar = Estilo.botonSecundario("Activar");
    private final BotonRedondeado btnNuevo = Estilo.botonSecundario("Nuevo / limpiar");
    private int idSeleccionado = 0;

    public FrmProveedores(ServiceFactory gestor) {
        super("Gestion de proveedores", 1180, 700);
        this.gestor = gestor;
        txtRuc = new CampoDocumento(gestor.getConsultaDocumento(), d -> {
            if (d.esRuc()) {
                txtRazon.setText(d.getNombre());
            }
        });
        Formulario f = new Formulario();
        f.agregar("RUC", txtRuc);
        f.agregar("Razon social", txtRazon);
        f.agregar("Telefono", txtTelefono);

        JPanel botones = new JPanel(new GridLayout(0, 1, 0, 8));
        botones.setOpaque(false);
        botones.add(btnRegistrar);
        botones.add(btnModificar);
        botones.add(btnEliminar);
        botones.add(btnActivar);
        botones.add(btnNuevo);

        JPanel barra = new JPanel(new BorderLayout(10, 0));
        barra.setOpaque(false);
        barra.add(Estilo.etiqueta("Buscar (razon social o RUC):"), BorderLayout.WEST);
        barra.add(txtBuscar, BorderLayout.CENTER);

        montar("Datos del proveedor", f, botones, barra, tabla);

        btnRegistrar.addActionListener(e -> registrar());
        btnModificar.addActionListener(e -> modificar());
        btnEliminar.addActionListener(e -> eliminar());
        btnActivar.addActionListener(e -> activar());
        btnNuevo.addActionListener(e -> limpiar());
        Estilo.alEscribir(txtBuscar, this::refrescar);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seleccionar();
            }
        });
        limpiar();
        refrescar();
    }

    private void refrescar() {
        try {
            String t = txtBuscar.getText().trim();
            List<Proveedor> lista = t.isEmpty() ? gestor.getProveedores().listar()
                    : gestor.getProveedores().listar(t);
            modelo.setRowCount(0);
            for (Proveedor p : lista) {
                modelo.addRow(new Object[]{p.getId(), p.getRuc(), p.getRazonSocial(), p.getTelefono(), p.getEstado()});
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
        txtRuc.setText(String.valueOf(modelo.getValueAt(fila, 1)));
        txtRazon.setText(String.valueOf(modelo.getValueAt(fila, 2)));
        txtTelefono.setText(String.valueOf(modelo.getValueAt(fila, 3)));
        modoEdicion(true);
    }

    private void limpiar() {
        idSeleccionado = 0;
        tabla.clearSelection();
        txtRuc.setText("");
        txtRazon.setText("");
        txtTelefono.setText("");
        modoEdicion(false);
    }

    private void modoEdicion(boolean edicion) {
        btnRegistrar.setEnabled(!edicion);
        btnModificar.setEnabled(edicion);
        btnEliminar.setEnabled(edicion);
        btnActivar.setEnabled(edicion);
    }

    private void registrar() {
        try {
            gestor.getProveedores().registrar(txtRuc.getText(), txtRazon.getText(), txtTelefono.getText());
            info("Proveedor registrado correctamente.");
            limpiar();
            refrescar();
        } catch (Exception ex) {
            error(ex);
        }
    }

    private void modificar() {
        try {
            gestor.getProveedores().modificar(idSeleccionado, txtRuc.getText(), txtRazon.getText(),
                    txtTelefono.getText());
            info("Datos del proveedor actualizados.");
            limpiar();
            refrescar();
        } catch (Exception ex) {
            error(ex);
        }
    }

    private void eliminar() {
        if (!confirmar("Eliminar al proveedor " + txtRazon.getText() + "?")) {
            return;
        }
        try {
            if (gestor.getProveedores().eliminar(idSeleccionado)) {
                info("Proveedor eliminado.");
            } else {
                info("No se puede eliminar: tiene registros asociados. Se inactivo.");
            }
            limpiar();
            refrescar();
        } catch (Exception ex) {
            error(ex);
        }
    }

    private void activar() {
        try {
            gestor.getProveedores().activar(idSeleccionado);
            info("Proveedor activado.");
            limpiar();
            refrescar();
        } catch (Exception ex) {
            error(ex);
        }
    }
}