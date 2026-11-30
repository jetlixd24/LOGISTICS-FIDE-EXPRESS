package logisticsfideexpress.vista.componentes;

import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Ventana base de los modulos de gestion: tarjeta con formulario a la derecha
 * y tabla con barra de busqueda a la izquierda.
 */
public abstract class FrmCrudBase extends FrmBase {

    protected FrmCrudBase(String titulo, int ancho, int alto) {
        super(titulo, ancho, alto);
    }

    /** Modelo de tabla con celdas no editables. */
    protected static DefaultTableModel modelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    /** Barra con una etiqueta y un campo de busqueda. */
    protected static JPanel barraBusqueda(String etiqueta, JTextField campo) {
        JPanel barra = new JPanel(new BorderLayout(10, 0));
        barra.setOpaque(false);
        barra.add(Estilo.etiqueta(etiqueta), BorderLayout.WEST);
        barra.add(campo, BorderLayout.CENTER);
        return barra;
    }

    /** Arma el panel: tarjeta con formulario y botones a la derecha, componente libre a la izquierda. */
    protected JPanel armar(String subtitulo, JComponent formulario, JComponent botones, JComponent derecha) {
        PanelTarjeta izq = new PanelTarjeta();
        izq.setLayout(new BorderLayout(0, 8));
        izq.setPreferredSize(new Dimension(380, 0));
        izq.add(Estilo.subtitulo(subtitulo), BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(formulario);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(14);
        izq.add(sp, BorderLayout.CENTER);
        izq.add(botones, BorderLayout.SOUTH);

        JPanel p = new JPanel(new BorderLayout(18, 0));
        p.setOpaque(false);
        javax.swing.JSplitPane division = new javax.swing.JSplitPane(javax.swing.JSplitPane.HORIZONTAL_SPLIT, derecha, izq);
        division.setResizeWeight(0.65);
        division.setDividerSize(8);
        division.setBorder(null);
        division.setContinuousLayout(true);
        division.addHierarchyListener(e -> {
            if ((e.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0 && division.isShowing()) {
                javax.swing.SwingUtilities.invokeLater(() -> division.setDividerLocation(0.65));
            }
        });
        derecha.setMinimumSize(new Dimension(240, 100));
        izq.setMinimumSize(new Dimension(300, 140));
        p.add(division, BorderLayout.CENTER);
        return p;
    }

    /** Igual que armar con la derecha formada por una barra superior y una tabla. */
    protected JPanel armar(String subtitulo, JComponent formulario, JComponent botones,
            JComponent barra, JTable tabla) {
        JPanel der = new PanelTarjeta();
        der.setLayout(new BorderLayout(0, 14));
        der.add(barra, BorderLayout.NORTH);
        der.add(Estilo.tabla(tabla), BorderLayout.CENTER);
        return armar(subtitulo, formulario, botones, der);
    }

    protected void montar(String subtitulo, JComponent formulario, JComponent botones,
            JComponent barra, JTable tabla) {
        getContenido().add(armar(subtitulo, formulario, botones, barra, tabla), BorderLayout.CENTER);
    }
}
