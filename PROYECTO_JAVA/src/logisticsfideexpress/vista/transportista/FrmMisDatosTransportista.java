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
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import logisticsfideexpress.modelo.Transportista;
import logisticsfideexpress.servicio.ServiceFactory;
import logisticsfideexpress.vista.componentes.BotonRedondeado;
import logisticsfideexpress.vista.componentes.Estilo;
import logisticsfideexpress.vista.componentes.Formulario;
import logisticsfideexpress.vista.componentes.FrmBase;

/** El transportista consulta sus datos y actualiza telefono y contrasena. */
public class FrmMisDatosTransportista extends FrmBase {

    private final ServiceFactory gestor;
    private final JTextField txtNombre = Estilo.campoLectura("");
    private final JTextField txtCorreo = Estilo.campoLectura("");
    private final JTextField txtRuc = Estilo.campoLectura("");
    private final JTextField txtRazon = Estilo.campoLectura("");
    private final JTextField txtTelefono = Estilo.campo();
    private final JPasswordField txtClave = Estilo.clave();
    private final BotonRedondeado btnGuardar = Estilo.botonPrimario("Guardar cambios");

    public FrmMisDatosTransportista(ServiceFactory gestor) {
        super("Mis datos", 560, 560);
        this.gestor = gestor;

        Formulario f = new Formulario();
        f.agregar("Nombre de contacto", txtNombre);
        f.agregar("Correo", txtCorreo);
        f.agregar("RUC", txtRuc);
        f.agregar("Razon social", txtRazon);
        f.agregar("Telefono", txtTelefono);
        f.agregar("Nueva contrasena (opcional)", txtClave);
        JPanel fila = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        fila.setOpaque(false);
        fila.add(btnGuardar);
        f.agregarSolo(fila, 16);

        getContenido().setLayout(new BorderLayout());
        getContenido().add(f, BorderLayout.NORTH);

        btnGuardar.addActionListener(e -> guardar());
        cargar();
    }

    private void cargar() {
        try {
            Transportista t = gestor.getPanelTransportista().obtenerMisDatos();
            txtNombre.setText(t.getNombre());
            txtCorreo.setText(t.getCorreo());
            txtRuc.setText(t.getRuc());
            txtRazon.setText(t.getRazonSocial());
            txtTelefono.setText(t.getTelefono());
            txtClave.setText("");
        } catch (Exception ex) {
            error(ex);
        }
    }

    private void guardar() {
        try {
            gestor.getPanelTransportista().actualizarMisDatos(txtTelefono.getText(),
                    new String(txtClave.getPassword()));
            info("Datos actualizados.");
            txtClave.setText("");
        } catch (Exception ex) {
            error(ex);
        }
    }
}