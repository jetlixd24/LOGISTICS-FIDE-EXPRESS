/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logisticsfideexpress.vista.componentes;

/**
 *
 * @author JETLI
 */


import java.awt.IllegalComponentStateException;
import java.awt.Window;
import java.util.function.DoubleFunction;
import javax.swing.JLabel;
import javax.swing.Timer;

/** Animaciones suaves sin librerias: aparicion de ventanas y contadores. */
public final class Animador {

    private Animador() { }

    /** Muestra la ventana con fade-in (opacidad 0 a 1). Si el sistema no lo soporta, la muestra normal. */
    public static void mostrarConFade(Window ventana) {
        try {
            ventana.setOpacity(0f);
        } catch (UnsupportedOperationException | IllegalComponentStateException e) {
            ventana.setVisible(true);
            return;
        }
        ventana.setVisible(true);
        float[] opacidad = {0f};
        Timer t = new Timer(15, null);
        t.addActionListener(e -> {
            opacidad[0] += 0.1f;
            boolean fin = opacidad[0] >= 1f || !ventana.isDisplayable();
            if (fin) {
                opacidad[0] = 1f;
                t.stop();
            }
            try {
                ventana.setOpacity(opacidad[0]);
            } catch (UnsupportedOperationException | IllegalComponentStateException ex) {
                t.stop();
            }
        });
        t.start();
    }

    /**
     * Anima el texto de una etiqueta desde su valor anterior (0 la primera vez) hasta el destino.
     * Si el valor no cambia, no anima.
     */
    public static void contar(JLabel etiqueta, double destino, DoubleFunction<String> formato) {
        Timer anterior = (Timer) etiqueta.getClientProperty("animadorTimer");
        if (anterior != null) {
            anterior.stop();
        }
        Double previo = (Double) etiqueta.getClientProperty("animadorValor");
        double desde = previo == null ? 0 : previo;
        etiqueta.putClientProperty("animadorValor", destino);
        if (desde == destino) {
            etiqueta.setText(formato.apply(destino));
            return;
        }
        final int pasos = 25;
        int[] paso = {0};
        Timer t = new Timer(20, null);
        t.addActionListener(e -> {
            paso[0]++;
            double p = Math.min(1.0, paso[0] / (double) pasos);
            double suave = 1 - Math.pow(1 - p, 3); // arranca rapido y frena al final
            etiqueta.setText(formato.apply(desde + (destino - desde) * suave));
            if (p >= 1.0) {
                t.stop();
            }
        });
        etiqueta.putClientProperty("animadorTimer", t);
        t.start();
    }

    public static void contarEntero(JLabel etiqueta, int destino) {
        contar(etiqueta, destino, v -> String.valueOf(Math.round(v)));
    }

    public static void contarMoneda(JLabel etiqueta, double destino) {
        contar(etiqueta, destino, Formato::moneda);
    }
}