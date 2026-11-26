package ec.edu.monster.vista.componentes;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.Timer;

/** Globo animado; se multiplica con el color de la tarjeta para ocultar su fondo blanco. */
public class Globo extends JComponent {

    private static final int LADO = 280;

    private final ImageIcon gif = new ImageIcon(Globo.class.getResource("/recursos/globo.gif"));
    // El GIF avanza solo; el reloj copia su cuadro actual mientras el globo está en pantalla
    private final Timer reloj = new Timer(50, e -> repaint());

    @Override
    public void addNotify() {
        super.addNotify();
        reloj.start();
    }

    @Override
    public void removeNotify() {
        reloj.stop();
        super.removeNotify();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(LADO, LADO);
    }

    @Override
    protected void paintComponent(Graphics g) {
        int lado = Math.min(LADO, Math.min(getWidth(), getHeight()));
        if (lado <= 0) {
            return;
        }
        BufferedImage cuadro = new BufferedImage(lado, lado, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = cuadro.createGraphics();
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, lado, lado);
        // object-fit: contain; "this" como observador mantiene viva la animación
        double escala = Math.min((double) lado / gif.getIconWidth(), (double) lado / gif.getIconHeight());
        int w = (int) (gif.getIconWidth() * escala);
        int h = (int) (gif.getIconHeight() * escala);
        g2.drawImage(gif.getImage(), (lado - w) / 2, (lado - h) / 2, w, h, this);
        g2.dispose();

        int[] pixeles = cuadro.getRGB(0, 0, lado, lado, null, 0, lado);
        int fondo = Tema.CREMA_PAPEL.getRGB();
        for (int i = 0; i < pixeles.length; i++) {
            int rgb = 0xFF;
            for (int bits = 16; bits >= 0; bits -= 8) {
                rgb = (rgb << 8) | ((pixeles[i] >> bits) & 0xFF) * ((fondo >> bits) & 0xFF) / 255;
            }
            pixeles[i] = rgb;
        }
        cuadro.setRGB(0, 0, lado, lado, pixeles, 0, lado);
        g.drawImage(cuadro, (getWidth() - lado) / 2, (getHeight() - lado) / 2, null);
    }
}
