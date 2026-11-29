package logisticsfideexpress.vista.administrativa;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import logisticsfideexpress.modelo.Transportista;
import logisticsfideexpress.servicio.ServiceFactory;
import logisticsfideexpress.vista.componentes.BotonRedondeado;
import logisticsfideexpress.vista.componentes.CampoDocumento;
import logisticsfideexpress.vista.componentes.Estilo;
import logisticsfideexpress.vista.componentes.Formulario;
import logisticsfideexpress.vista.componentes.FrmCrudBase;
import javax.swing.JPasswordField;
import logisticsfideexpress.util.Constantes;
import logisticsfideexpress.modelo.Vehiculo;
import logisticsfideexpress.modelo.VehiculoAfiliado;

/**
 * RF08, RF09: registrar, consultar, modificar y eliminar transportistas.
 */
public class FrmTransportistas extends FrmCrudBase {

    private final ServiceFactory gestor;
    private final DefaultTableModel modelo = modelo("ID", "Contacto", "RUC", "Razon social",
            "Telefono", "Correo", "Vehiculos afiliados", "Estado");
    private final JTable tabla = new JTable(modelo);
    private final JTextField txtBuscar = Estilo.campo();
    private final JTextField txtNombre = Estilo.campo();
    private final JTextField txtCorreo = Estilo.campo();
    private CampoDocumento txtRuc;
    private final JTextField txtRazon = Estilo.campo();
    private final JTextField txtTelefono = Estilo.campo();
    private final BotonRedondeado btnRegistrar = Estilo.botonPrimario("Registrar transportista");
    private final BotonRedondeado btnModificar = Estilo.botonSecundario("Guardar cambios");
    private final BotonRedondeado btnEliminar = Estilo.botonPeligro("Eliminar");
    private final BotonRedondeado btnActivar = Estilo.botonSecundario("Activar");
    private final BotonRedondeado btnNuevo = Estilo.botonSecundario("Nuevo / limpiar");
    private int idSeleccionado = 0;

    private final JPasswordField txtClave = Estilo.clave();
    private final BotonRedondeado btnClave = Estilo.botonSecundario("Restablecer contrasena");

    public FrmTransportistas(ServiceFactory gestor) {
        super("Gestion de transportistas", 1240, 740);
        this.gestor = gestor;
        txtRuc = new CampoDocumento(gestor.getConsultaDocumento(), d -> {
            if (d.esRuc()) {
                txtRazon.setText(d.getNombre());
            }
        });

        Formulario f = new Formulario();
        f.agregar("Nombre de contacto", txtNombre);
        f.agregar("Correo", txtCorreo);
        f.agregar("Contrasena (registro o restablecer)", txtClave);
        f.agregar("RUC (11 digitos)", txtRuc);
        f.agregar("Razon social", txtRazon);
        f.agregar("Telefono", txtTelefono);

        JPanel botones = new JPanel(new GridLayout(0, 1, 0, 8));
        botones.setOpaque(false);
        botones.add(btnRegistrar);
        botones.add(btnModificar);
        botones.add(btnEliminar);
        botones.add(btnActivar);
        botones.add(btnClave);

        botones.add(btnNuevo);

        JPanel barra = new JPanel(new BorderLayout(10, 0));
        barra.setOpaque(false);
        barra.add(Estilo.etiqueta("Buscar (razon social o RUC):"), BorderLayout.WEST);
        barra.add(txtBuscar, BorderLayout.CENTER);

        montar("Datos del transportista", f, botones, barra, tabla);

        btnRegistrar.addActionListener(e -> registrar());
        btnModificar.addActionListener(e -> modificar());
        btnEliminar.addActionListener(e -> eliminar());
        btnActivar.addActionListener(e -> activar());
        btnNuevo.addActionListener(e -> limpiar());
        btnClave.addActionListener(e -> restablecerClave());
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
            String t = txtBuscar.getText();
            List<Transportista> lista = t.trim().isEmpty() ? gestor.getTransportistas().listar()
                    : gestor.getTransportistas().listar(t.trim());
            modelo.setRowCount(0);
            java.util.Map<Integer, Integer> conteo = new java.util.HashMap<>();
            for (Vehiculo v : gestor.getVehiculos().listar()) {
                if (v instanceof VehiculoAfiliado va) {
                    conteo.merge(va.getTransportista().getId(), 1, Integer::sum);
                }
            }
            for (Transportista x : lista) {
                modelo.addRow(new Object[]{x.getId(), x.getNombre(), x.getRuc(), x.getRazonSocial(),
                    x.getTelefono(), x.getCorreo(), conteo.getOrDefault(x.getId(), 0), x.getEstado()});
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
        txtNombre.setText(String.valueOf(modelo.getValueAt(fila, 1)));
        txtRuc.setText(String.valueOf(modelo.getValueAt(fila, 2)));
        txtRazon.setText(String.valueOf(modelo.getValueAt(fila, 3)));
        txtTelefono.setText(String.valueOf(modelo.getValueAt(fila, 4)));
        txtCorreo.setText(String.valueOf(modelo.getValueAt(fila, 5)));
        txtClave.setText("");
        modoEdicion(true);

    }

    private void limpiar() {
        idSeleccionado = 0;
        tabla.clearSelection();
        for (JTextField t : new JTextField[]{txtNombre, txtCorreo, txtRazon, txtTelefono}) {
            t.setText("");
        }
        txtRuc.setText("");
        modoEdicion(false);
    }

    /**
     * En edicion no se cambia el correo; en registro no se puede modificar,
     * eliminar ni activar.
     */
    private void modoEdicion(boolean edicion) {
        txtCorreo.setEnabled(!edicion);
        btnRegistrar.setEnabled(!edicion);
        btnModificar.setEnabled(edicion);
        btnEliminar.setEnabled(edicion);
        btnActivar.setEnabled(edicion);
        btnClave.setEnabled(edicion);
    }

    private void registrar() {
        try {
            gestor.getTransportistas().registrar(txtNombre.getText(), txtCorreo.getText(),
                    new String(txtClave.getPassword()), txtRuc.getText(), txtRazon.getText(), txtTelefono.getText());
            info("Transportista registrado correctamente.");
            limpiar();
            refrescar();
        } catch (Exception ex) {
            error(ex);
        }
    }

    private void modificar() {
        try {
            gestor.getTransportistas().modificar(idSeleccionado, txtNombre.getText(), txtRuc.getText(),
                    txtRazon.getText(), txtTelefono.getText());
            info("Datos del transportista actualizados.");
            limpiar();
            refrescar();
        } catch (Exception ex) {
            error(ex);
        }
    }

    private void eliminar() {
        if (!confirmar("Eliminar al transportista " + txtRazon.getText() + "?")) {
            return;
        }
        try {
            if (gestor.getTransportistas().eliminar(idSeleccionado)) {
                info("Transportista eliminado.");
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
            gestor.getTransportistas().activar(idSeleccionado);
            info("Transportista activado.");
            limpiar();
            refrescar();
        } catch (Exception ex) {
            error(ex);
        }
    }

    private void restablecerClave() {
        try {
            gestor.getTransportistas().restablecerClave(idSeleccionado, new String(txtClave.getPassword()));
            info("Contrasena actualizada. El transportista ya puede iniciar sesion con ella.");
            txtClave.setText("");
        } catch (Exception ex) {
            error(ex);
        }
    }
}
