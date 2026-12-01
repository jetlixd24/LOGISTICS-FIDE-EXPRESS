package logisticsfideexpress.vista.componentes;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Navegacion superior agrupada por modulos. */
public class MenuLateral extends JPanel {
    private final JPanel pie = new JPanel();
    private final JPanel lista = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
    private JMenu actual;
    public MenuLateral(String linea1, String linea2) {
        setLayout(new BorderLayout());
        setBackground(Tema.AZUL_OSCURO);
        JPanel superior = new JPanel(new BorderLayout(20, 0));
        superior.setBackground(Tema.AZUL_OSCURO);
        superior.setBorder(new EmptyBorder(12, 24, 12, 24));
        JPanel marca = new JPanel(new BorderLayout(12, 0));
        marca.setOpaque(false);
        JLabel logo = new JLabel(" LF ", SwingConstants.CENTER);
        logo.setOpaque(true); logo.setBackground(Tema.NARANJA);
        logo.setForeground(Tema.AZUL_OSCURO); logo.setFont(Tema.TITULO);
        logo.setPreferredSize(new Dimension(56, 48));
        marca.add(logo, BorderLayout.WEST);
        JPanel textos = new JPanel(); textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        JLabel a = new JLabel(linea1); a.setFont(Tema.TITULO); a.setForeground(Tema.BLANCO);
        JLabel b = new JLabel(linea2); b.setFont(Tema.PEQUENA); b.setForeground(Tema.NARANJA);
        textos.add(a); textos.add(b); marca.add(textos, BorderLayout.CENTER);
        superior.add(marca, BorderLayout.WEST);
        pie.setOpaque(false); pie.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        superior.add(pie, BorderLayout.CENTER);
        add(superior, BorderLayout.NORTH);
        lista.setBackground(Tema.AZUL);
        lista.setBorder(BorderFactory.createMatteBorder(0,0,4,0,Tema.NARANJA));
        add(lista, BorderLayout.SOUTH);
    }
    public void seccion(String texto) {
        JMenuBar barra = new JMenuBar(); barra.setOpaque(true); barra.setBackground(Tema.BLANCO);
        barra.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        actual = new JMenu(texto + "  ▾"); actual.setFont(Tema.NEGRITA); actual.setForeground(Tema.AZUL);
        actual.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        barra.add(actual); lista.add(barra);
    }
    public void item(String texto, Runnable accion) {
        if (actual == null) seccion("Modulos");
        JMenuItem item = new JMenuItem(texto); item.setFont(Tema.NORMAL);
        item.setForeground(Tema.AZUL); item.setPreferredSize(new Dimension(250,36));
        item.addActionListener(e -> accion.run()); actual.add(item);
    }
    public JPanel getPie() { return pie; }
    public void espacioPie(int alto) { pie.add(Box.createHorizontalStrut(alto)); }
}
