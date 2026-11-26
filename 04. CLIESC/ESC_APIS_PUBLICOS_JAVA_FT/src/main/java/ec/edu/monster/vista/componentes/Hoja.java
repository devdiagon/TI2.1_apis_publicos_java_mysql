package ec.edu.monster.vista.componentes;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** La "hoja" de cada pantalla: capa trasera, cinta de título, contenido y zona de estado. */
public class Hoja extends JPanel {

    private static final int SOBRESALE = 24;   // parte de la cinta por encima de la hoja
    private static final int ALTO_CINTA = 68;
    private static final int RELLENO = 24;
    private static final int DESFASE = 8;

    private final JPanel cinta = new Cinta();
    private final JPanel cuerpo = Columna.panel();

    public Hoja(String titulo, String icono, JPanel contenido, ZonaEstado estado) {
        setOpaque(false);
        setLayout(new Disposicion());
        cinta.add(new Insignia(icono, 44, 26, Tema.VERDE_OSCURO));
        JLabel rotulo = new JLabel(titulo);
        rotulo.setFont(Tema.negrita(28));
        rotulo.setForeground(Tema.SOBRE_ACCION);
        cinta.add(rotulo);
        cuerpo.add(contenido);
        cuerpo.add(estado);
        add(cinta);
        add(cuerpo);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suavizado(g);
        int ancho = getWidth() - DESFASE;
        int alto = getHeight() - SOBRESALE - DESFASE;
        int arco = Tema.RADIO_GRANDE * 2;
        g2.setColor(Tema.CREMA_OSCURO);
        g2.fillRoundRect(DESFASE, SOBRESALE + DESFASE, ancho, alto, arco, arco);
        g2.setColor(Tema.CREMA_CLARO);
        g2.fillRoundRect(0, SOBRESALE, ancho, alto, arco, arco);
        g2.setColor(Tema.CREMA_OSCURO);
        g2.drawRoundRect(0, SOBRESALE, ancho - 1, alto - 1, arco, arco);
        // Pliegues bajo los extremos de la cinta
        int izquierda = RELLENO / 2;
        int derecha = ancho - RELLENO / 2;
        g2.setColor(Tema.VERDE_PROFUNDO);
        g2.fillPolygon(new int[]{izquierda, izquierda + 12, izquierda + 12},
                new int[]{ALTO_CINTA - 1, ALTO_CINTA - 1, ALTO_CINTA + 8}, 3);
        g2.fillPolygon(new int[]{derecha - 12, derecha, derecha - 12},
                new int[]{ALTO_CINTA - 1, ALTO_CINTA - 1, ALTO_CINTA + 8}, 3);
        g2.dispose();
    }

    private static final class Cinta extends JPanel {

        Cinta() {
            super(new FlowLayout(FlowLayout.LEFT, 12, 0));
            setOpaque(false);
            setBorder(new EmptyBorder(12, 4, 12, 12));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.suavizado(g);
            g2.setColor(Tema.VERDE);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
            g2.dispose();
        }
    }

    private final class Disposicion implements LayoutManager {

        @Override
        public void layoutContainer(Container padre) {
            int ancho = padre.getWidth() - DESFASE;
            cinta.setBounds(RELLENO / 2, 0, ancho - RELLENO, ALTO_CINTA);
            int arriba = ALTO_CINTA + RELLENO;
            cuerpo.setBounds(RELLENO, arriba, ancho - RELLENO * 2,
                    padre.getHeight() - arriba - RELLENO - DESFASE);
        }

        @Override
        public Dimension preferredLayoutSize(Container padre) {
            return new Dimension(600, ALTO_CINTA + RELLENO * 2 + DESFASE + cuerpo.getPreferredSize().height);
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
}
