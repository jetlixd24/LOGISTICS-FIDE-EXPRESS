/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logisticsfideexpress.vista.componentes;

/**
 *
 * @author JETLI
 */
import java.awt.BorderLayout;
import java.awt.Color;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import logisticsfideexpress.integracion.ConsultaDocumentoException;
import logisticsfideexpress.integracion.ConsultaDocumentoService;
import logisticsfideexpress.integracion.DatosDocumento;

/** Campo de DNI/RUC con botón "Consultar" que autocompleta datos y permite ingreso manual. */
public class CampoDocumento extends JPanel {

    private static final Color VERDE = new Color(0x2E7D32);
    private static final Color ROJO = new Color(0xC62828);
    private static final Color AMBAR = new Color(0xE65100);

    private final JTextField campo = Estilo.campo();
    private final BotonRedondeado btnBuscar = Estilo.botonSecundario("Consultar");
    private final JLabel lblEstado = Estilo.suave(" ");
    private final ConsultaDocumentoService servicio;
    private final Consumer<DatosDocumento> alEncontrar;

    /** alEncontrar recibe los datos para que la ventana rellene sus otros campos. */
    public CampoDocumento(ConsultaDocumentoService servicio, Consumer<DatosDocumento> alEncontrar) {
        super(new BorderLayout(0, 4));
        this.servicio = servicio;
        this.alEncontrar = alEncontrar;
        setOpaque(false);

        JPanel fila = new JPanel(new BorderLayout(8, 0));
        fila.setOpaque(false);
        fila.add(campo, BorderLayout.CENTER);
        fila.add(btnBuscar, BorderLayout.EAST);
        add(fila, BorderLayout.NORTH);
        add(lblEstado, BorderLayout.CENTER);

        if (servicio.estaActiva()) {
            btnBuscar.addActionListener(e -> buscar());
            campo.addActionListener(e -> buscar());
        } else {
            btnBuscar.setEnabled(false);
            mostrar("Consulta en linea desactivada: ingrese los datos a mano.", Color.GRAY);
        }
    }

    public String getText() {
        return campo.getText();
    }

    public void setText(String texto) {
        campo.setText(texto);
        if (servicio.estaActiva()) {
            mostrar(" ", Color.GRAY);
        }
    }

    public JTextField getCampo() {
        return campo;
    }

    private void mostrar(String texto, Color color) {
        lblEstado.setText(texto);
        lblEstado.setForeground(color);
    }

    private void buscar() {
        String documento = campo.getText().trim();
        btnBuscar.setEnabled(false);
        mostrar("Consultando...", Color.GRAY);
        new SwingWorker<DatosDocumento, Void>() {
            @Override
            protected DatosDocumento doInBackground() throws Exception {
                return servicio.consultar(documento);
            }

            @Override
            protected void done() {
                btnBuscar.setEnabled(true);
                try {
                    DatosDocumento d = get();
                    alEncontrar.accept(d);
                    boolean alerta = !d.getEstado().isEmpty()
                            && (!"ACTIVO".equalsIgnoreCase(d.getEstado())
                            || !"HABIDO".equalsIgnoreCase(d.getCondicion()));
                    String detalle = d.getEstado().isEmpty() ? ""
                            : "  |  " + d.getEstado() + " / " + d.getCondicion();
                    mostrar((alerta ? "Atencion: " : "Datos cargados: ") + d.getNombre() + detalle,
                            alerta ? AMBAR : VERDE);
                } catch (ExecutionException ex) {
                    Throwable causa = ex.getCause();
                    mostrar(causa instanceof ConsultaDocumentoException
                            ? causa.getMessage() : "No se pudo consultar el documento.", ROJO);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }
    
        @Override
    public void setEnabled(boolean activo) {
        super.setEnabled(activo);
        campo.setEnabled(activo);
        btnBuscar.setEnabled(activo && servicio.estaActiva());
    }
}
