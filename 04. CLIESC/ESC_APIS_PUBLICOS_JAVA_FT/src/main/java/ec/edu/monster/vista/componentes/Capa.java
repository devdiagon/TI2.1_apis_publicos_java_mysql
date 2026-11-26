package ec.edu.monster.vista.componentes;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** Panel redondeado con borde y, opcionalmente, una "capa trasera" desplazada. */
public class Capa extends JPanel {

    private final Color relleno;
    private final int radio;
    private final int desfase;
    private Color barraIzquierda;

    public Capa(LayoutManager disposicion, Color relleno, int radio, int desfase, int margen) {
        super(disposicion);
        this.relleno = relleno;
        this.radio = radio;
        this.desfase = desfase;
        setOpaque(false);
        setBorder(new EmptyBorder(margen, margen, margen + desfase, margen + desfase));
    }

    public Capa conBarra(Color color) {
        barraIzquierda = color;
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suavizado(g);
        int ancho = getWidth() - desfase;
        int alto = getHeight() - desfase;
        int arco = radio * 2;
        if (desfase > 0) {
            g2.setColor(Tema.CREMA_OSCURO);
            g2.fillRoundRect(desfase, desfase, ancho, alto, arco, arco);
        }
        g2.setColor(relleno);
        g2.fillRoundRect(0, 0, ancho, alto, arco, arco);
        g2.setColor(Tema.CREMA_OSCURO);
        g2.drawRoundRect(0, 0, ancho - 1, alto - 1, arco, arco);
        if (barraIzquierda != null) {
            g2.clipRect(0, 0, 4, alto);
            g2.setColor(barraIzquierda);
            g2.fillRoundRect(0, 0, ancho, alto, arco, arco);
        }
        g2.dispose();
    }
}
