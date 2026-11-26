package ec.edu.monster.vista.componentes;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.Icon;
import javax.swing.JComponent;

/** Círculo crema con un ícono duotono al centro. */
public class Insignia extends JComponent {

    private final int diametro;
    private final Icon icono;

    public Insignia(String nombre, int diametro, int tamanoIcono, Color color) {
        this.diametro = diametro;
        this.icono = Iconos.duotono(nombre, tamanoIcono, color);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(diametro, diametro);
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suavizado(g);
        int y = (getHeight() - diametro) / 2;
        g2.setColor(Tema.CREMA_CLARO);
        g2.fillOval(0, y, diametro, diametro);
        g2.setColor(Tema.CREMA_OSCURO);
        g2.setStroke(new BasicStroke(2));
        g2.drawOval(1, y + 1, diametro - 2, diametro - 2);
        icono.paintIcon(this, g2, (diametro - icono.getIconWidth()) / 2, y + (diametro - icono.getIconHeight()) / 2);
        g2.dispose();
    }
}
