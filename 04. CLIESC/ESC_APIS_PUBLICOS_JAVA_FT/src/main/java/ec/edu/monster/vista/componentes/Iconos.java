package ec.edu.monster.vista.componentes;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import javax.swing.Icon;

/** Íconos Phosphor (los mismos de la web), dibujados desde las fuentes empaquetadas. */
public final class Iconos {

    private static final Font REGULAR = cargar("/recursos/Phosphor.ttf");
    private static final Font DUOTONO = cargar("/recursos/Phosphor-Duotone.ttf");

    private static final Map<String, Integer> CODIGOS = Map.ofEntries(
            Map.entry("house", 0xe2c2),
            Map.entry("cloud-arrow-down", 0xe1ac),
            Map.entry("chart-bar", 0xe150),
            Map.entry("globe-hemisphere-west", 0xe28c),
            Map.entry("list-magnifying-glass", 0xebe0),
            Map.entry("pencil-simple-line", 0xebc6),
            Map.entry("warning-circle", 0xe4e2),
            Map.entry("check-circle", 0xe184),
            Map.entry("info", 0xe2ce),
            Map.entry("magnifying-glass", 0xe30c),
            Map.entry("floppy-disk", 0xe248),
            Map.entry("x", 0xe4f6),
            Map.entry("trash", 0xe4a6),
            Map.entry("plus-circle", 0xe3d6),
            Map.entry("map-trifold", 0xe31a),
            Map.entry("users-three", 0xe68e));

    private Iconos() {
    }

    /** Ícono de línea; si no se indica color, toma el del componente. */
    public static Icon linea(String nombre, int tamano, Color color) {
        return new Glifo(nombre, tamano, color, false);
    }

    public static Icon duotono(String nombre, int tamano, Color color) {
        return new Glifo(nombre, tamano, color, true);
    }

    private static Font cargar(String ruta) {
        try (InputStream entrada = Iconos.class.getResourceAsStream(ruta)) {
            return Font.createFont(Font.TRUETYPE_FONT, entrada);
        } catch (IOException | FontFormatException e) {
            throw new IllegalStateException("No se pudo cargar " + ruta, e);
        }
    }

    private record Glifo(String nombre, int tamano, Color color, boolean dosTonos) implements Icon {

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = Tema.suavizado(g);
            g2.setColor(color != null ? color : c.getForeground());
            int codigo = CODIGOS.get(nombre);
            if (dosTonos) {
                // Capa de relleno al 20 % y encima el trazo (código siguiente)
                Graphics2D fondo = (Graphics2D) g2.create();
                fondo.setComposite(AlphaComposite.SrcOver.derive(.2f));
                dibujar(fondo, DUOTONO, codigo, x, y);
                fondo.dispose();
                dibujar(g2, DUOTONO, codigo + 1, x, y);
            } else {
                dibujar(g2, REGULAR, codigo, x, y);
            }
            g2.dispose();
        }

        private void dibujar(Graphics2D g, Font base, int codigo, int x, int y) {
            Font fuente = base.deriveFont((float) tamano);
            FontRenderContext contexto = g.getFontRenderContext();
            GlyphVector glifo = fuente.createGlyphVector(contexto, Character.toChars(codigo));
            float lineaBase = fuente.getLineMetrics("x", contexto).getAscent();
            g.fill(glifo.getOutline(x, y + lineaBase));
        }

        @Override
        public int getIconWidth() {
            return tamano;
        }

        @Override
        public int getIconHeight() {
            return tamano;
        }
    }
}
