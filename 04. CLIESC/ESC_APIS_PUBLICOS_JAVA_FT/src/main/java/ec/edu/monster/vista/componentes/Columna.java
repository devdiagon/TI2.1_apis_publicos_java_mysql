package ec.edu.monster.vista.componentes;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JPanel;

/** Apila los hijos a todo el ancho, cada uno con su alto preferido. */
public class Columna implements LayoutManager {

    public static JPanel panel() {
        JPanel panel = new JPanel(new Columna());
        panel.setOpaque(false);
        return panel;
    }

    /** Agrega un componente dejando un espacio encima. */
    public static void agregar(JComponent columna, Component hijo, int espacioArriba) {
        if (espacioArriba > 0) {
            columna.add(Box.createVerticalStrut(espacioArriba));
        }
        columna.add(hijo);
    }

    @Override
    public void layoutContainer(Container padre) {
        Insets margen = padre.getInsets();
        int ancho = padre.getWidth() - margen.left - margen.right;
        int y = margen.top;
        for (Component hijo : padre.getComponents()) {
            if (!hijo.isVisible()) {
                continue;
            }
            int alto = hijo.getPreferredSize().height;
            hijo.setBounds(margen.left, y, ancho, alto);
            y += alto;
        }
    }

    @Override
    public Dimension preferredLayoutSize(Container padre) {
        Insets margen = padre.getInsets();
        int ancho = 0;
        int alto = 0;
        for (Component hijo : padre.getComponents()) {
            if (!hijo.isVisible()) {
                continue;
            }
            Dimension d = hijo.getPreferredSize();
            ancho = Math.max(ancho, d.width);
            alto += d.height;
        }
        return new Dimension(ancho + margen.left + margen.right, alto + margen.top + margen.bottom);
    }

    @Override
    public Dimension minimumLayoutSize(Container padre) {
        return preferredLayoutSize(padre);
    }

    @Override
    public void addLayoutComponent(String nombre, Component hijo) {
    }

    @Override
    public void removeLayoutComponent(Component hijo) {
    }
}
