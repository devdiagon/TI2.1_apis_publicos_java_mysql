package ec.edu.monster.vista.componentes;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import javax.imageio.ImageIO;
import javax.swing.JPanel;

/** Fondo crema con el mapa mundi completo, centrado, al 22 % y en modo multiplicar. */
public class FondoMapa extends JPanel {

    private final BufferedImage mapa = cargar();
    private BufferedImage cache;

    public FondoMapa() {
        super(new BorderLayout());
        setBackground(Tema.CREMA);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getWidth() <= 0 || getHeight() <= 0) {
            return;
        }
        if (cache == null || cache.getWidth() != getWidth() || cache.getHeight() != getHeight()) {
            cache = componer(getWidth(), getHeight());
        }
        g.drawImage(cache, 0, 0, null);
    }

    private BufferedImage componer(int ancho, int alto) {
        // El mapa se escala sobre blanco: al multiplicar, el blanco no altera el fondo
        BufferedImage capa = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = capa.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, ancho, alto);
        double escala = Math.min(ancho * .92 / mapa.getWidth(), alto * .92 / mapa.getHeight());
        int w = (int) (mapa.getWidth() * escala);
        int h = (int) (mapa.getHeight() * escala);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(mapa, (ancho - w) / 2, (alto - h) / 2, w, h, null);
        g.dispose();

        int[] pixeles = capa.getRGB(0, 0, ancho, alto, null, 0, ancho);
        int[] base = {Tema.CREMA.getRed(), Tema.CREMA.getGreen(), Tema.CREMA.getBlue()};
        for (int i = 0; i < pixeles.length; i++) {
            int rgb = 0;
            for (int canal = 0; canal < 3; canal++) {
                int origen = (pixeles[i] >> (16 - canal * 8)) & 0xFF;
                float factor = 1 - Tema.OPACIDAD_IMAGEN * (1 - origen / 255f);
                rgb = (rgb << 8) | Math.round(base[canal] * factor);
            }
            pixeles[i] = rgb;
        }
        capa.setRGB(0, 0, ancho, alto, pixeles, 0, ancho);
        return capa;
    }

    private static BufferedImage cargar() {
        try (InputStream entrada = FondoMapa.class.getResourceAsStream("/recursos/mapa_mundi.png")) {
            return ImageIO.read(entrada);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
