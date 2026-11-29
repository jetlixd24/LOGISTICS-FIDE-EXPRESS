package logisticsfideexpress.vista.transportista;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import logisticsfideexpress.modelo.AsignacionViaje;
import logisticsfideexpress.modelo.Factura;
import logisticsfideexpress.modelo.Transportista;
import logisticsfideexpress.modelo.enums.EstadoFactura;
import logisticsfideexpress.servicio.ServiceFactory;
import logisticsfideexpress.util.Sesion;
import logisticsfideexpress.vista.componentes.Animador;
import logisticsfideexpress.vista.componentes.BotonRedondeado;
import logisticsfideexpress.vista.componentes.Estilo;
import logisticsfideexpress.vista.componentes.MenuLateral;
import logisticsfideexpress.vista.componentes.Navegador;
import logisticsfideexpress.vista.componentes.PanelTarjeta;
import logisticsfideexpress.vista.componentes.Tema;

/** RF41-RF50: menu principal del transportista. */
public class FrmMenuTransportista extends JFrame {

    private static final String PAQ = "transportista";

    private interface Conteo {
        int obtener() throws Exception;
    }

    private final ServiceFactory gestor;
    private final JLabel lblViajes = cifra();
    private final JLabel lblVehiculos = cifra();
    private final JLabel lblFacturas = cifra();

    public FrmMenuTransportista(ServiceFactory gestor) {
        if (!Sesion.esTransportista()) {
            throw new IllegalStateException("Acceso solo para transportistas.");
        }
        this.gestor = gestor;
        setTitle("LOGISTICS FIDE EXPRESS - Panel del transportista");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 700);
        setMinimumSize(new Dimension(940, 600));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(crearMenu(), BorderLayout.NORTH);
        add(crearInicio(), BorderLayout.CENTER);

        actualizarCifras();
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowActivated(WindowEvent e) {
                actualizarCifras();
            }
        });
    }

    private static JLabel cifra() {
        JLabel l = new JLabel("0");
        l.setFont(Tema.CIFRA);
        l.setForeground(Tema.AZUL);
        return l;
    }

    // ---------- menu ----------
    private MenuLateral crearMenu() {
        MenuLateral m = new MenuLateral("LOGISTICS", "FIDE EXPRESS  |  Transportista");
        m.seccion("Mi cuenta");
        m.item("Mis datos", () -> abrir("FrmMisDatosTransportista"));
        m.item("Mis vehiculos", () -> abrir("FrmMisVehiculos"));
        m.seccion("Viajes");
        m.item("Viajes asignados", () -> abrir("FrmViajesAsignados"));
        m.item("Seguimiento del viaje", () -> abrir("FrmSeguimientoViaje"));
        m.item("Registrar gastos", () -> abrir("FrmRegistrarGastos"));
        m.seccion("Cobros");
        m.item("Mis liquidaciones", () -> abrir("FrmMisLiquidaciones"));
        m.item("Mis pagos", () -> abrir("FrmPagosTransportista"));

        JLabel nombre = new JLabel(Sesion.getUsuario().getNombre());
        nombre.setFont(Tema.NEGRITA);
        nombre.setForeground(java.awt.Color.WHITE);
        JLabel correo = new JLabel(Sesion.getUsuario().getCorreo());
        correo.setFont(Tema.PEQUENA);
        correo.setForeground(new java.awt.Color(170, 185, 210));
        BotonRedondeado salir = Estilo.botonPeligro("Cerrar sesion");
        salir.setAlignmentX(LEFT_ALIGNMENT);
        salir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        salir.addActionListener(e -> Navegador.cerrarSesion(gestor));
        m.getPie().add(nombre);
        m.getPie().add(correo);
        m.espacioPie(10);
        m.getPie().add(salir);
        return m;
    }

    private void abrir(String clase) {
        Navegador.abrir(gestor, PAQ, clase);
    }

    // ---------- inicio ----------
    private JPanel crearInicio() {
        JPanel p = new JPanel(new BorderLayout(0, 20));
        p.setBackground(Tema.FONDO);
        p.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        JPanel cab = new JPanel();
        cab.setBackground(Tema.AZUL);
        cab.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        cab.setLayout(new BoxLayout(cab, BoxLayout.Y_AXIS));
        JLabel t = Estilo.titulo("Bienvenido, " + Sesion.getUsuario().getNombre());
        t.setAlignmentX(LEFT_ALIGNMENT);
        JLabel s = Estilo.suave("Consulta tus viajes, registra gastos y revisa tus liquidaciones y pagos.");
        s.setAlignmentX(LEFT_ALIGNMENT);
        JLabel indicador = Estilo.suave("LOGISTICS FIDE EXPRESS  /  PANEL DE CONTROL");
        indicador.setAlignmentX(LEFT_ALIGNMENT);
        cab.add(indicador);
        cab.add(Box.createVerticalStrut(8));
        cab.add(t);
        cab.add(s);
        cab.add(Box.createVerticalStrut(4));
        t.setForeground(Tema.BLANCO);
        s.setForeground(Tema.BLANCO);
        indicador.setForeground(Tema.BLANCO);
        p.add(cab, BorderLayout.NORTH);

        JPanel rejilla = new JPanel(new GridLayout(1, 3, 18, 18));
        rejilla.setOpaque(false);
        rejilla.add(tarjeta("Viajes activos", lblViajes, "FrmViajesAsignados"));
        rejilla.add(tarjeta("Vehiculos afiliados", lblVehiculos, "FrmMisVehiculos"));
        rejilla.add(tarjeta("Facturas con saldo", lblFacturas, "FrmPagosTransportista"));

        PanelTarjeta datos = new PanelTarjeta();
        datos.setLayout(new BoxLayout(datos, BoxLayout.Y_AXIS));
        try {
            Transportista tr = gestor.getPanelTransportista().obtenerMisDatos();
            datos.add(izquierda(Estilo.subtitulo(tr.getRazonSocial())));
            datos.add(izquierda(Estilo.suave("RUC: " + tr.getRuc())));
            datos.add(izquierda(Estilo.suave("Telefono: " + tr.getTelefono())));
            datos.add(izquierda(Estilo.suave("Correo: " + tr.getCorreo())));
        } catch (Exception ex) {
            datos.add(izquierda(Estilo.suave("No se pudieron cargar tus datos.")));
        }

        JPanel centro = new JPanel(new BorderLayout(0, 18));
        centro.setOpaque(false);
        centro.add(rejilla, BorderLayout.NORTH);
        JPanel segunda = new JPanel(new BorderLayout());
        segunda.setOpaque(false);
        segunda.add(datos, BorderLayout.NORTH);
        centro.add(segunda, BorderLayout.CENTER);
        p.add(centro, BorderLayout.CENTER);
        return p;
    }

    private PanelTarjeta tarjeta(String titulo, JLabel cifra, String modulo) {
        PanelTarjeta c = new PanelTarjeta();
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        c.setPreferredSize(new Dimension(240, 138));
        JLabel l = Estilo.etiqueta(titulo);
        l.setAlignmentX(LEFT_ALIGNMENT);
        cifra.setAlignmentX(LEFT_ALIGNMENT);
        JLabel ir = new JLabel("Ver detalle  >");
        ir.setFont(Tema.NEGRITA);
        ir.setForeground(Tema.NARANJA);
        ir.setAlignmentX(LEFT_ALIGNMENT);
        c.add(l);
        c.add(Box.createVerticalStrut(6));
        c.add(cifra);
        c.add(Box.createVerticalStrut(10));
        c.add(ir);
        c.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                abrir(modulo);
            }
        });
        return c;
    }

    private static JLabel izquierda(JLabel l) {
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    // ---------- cifras ----------
    private void actualizarCifras() {
        poner(lblViajes, () -> {
            int n = 0;
            for (AsignacionViaje a : gestor.getPanelTransportista().misViajes()) {
                if (AsignacionViaje.ACTIVA.equals(a.getEstado())) {
                    n++;
                }
            }
            return n;
        });
        poner(lblVehiculos, () -> gestor.getPanelTransportista().misVehiculos().size());
        poner(lblFacturas, () -> {
            int n = 0;
            for (Factura f : gestor.getPanelTransportista().misFacturas()) {
                if (f.getEstado() != EstadoFactura.PAGADA) {
                    n++;
                }
            }
            return n;
        });
    }

    private void poner(JLabel etiqueta, Conteo conteo) {
        try {
            Animador.contarEntero(etiqueta, conteo.obtener());
        } catch (Exception ex) {
            etiqueta.setText("-");
        }
    }
}