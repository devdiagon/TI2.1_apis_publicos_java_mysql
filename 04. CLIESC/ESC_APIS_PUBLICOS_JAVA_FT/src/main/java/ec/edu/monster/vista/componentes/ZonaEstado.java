package ec.edu.monster.vista.componentes;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

/** Un solo lugar para el progreso o el mensaje; oculta si no hay nada que mostrar. */
public class ZonaEstado extends JPanel {

    public enum Tipo {
        ERROR, EXITO, INFO
    }

    public ZonaEstado() {
        super(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(16, 0, 0, 0));
        setVisible(false);
    }

    public static JComponent mensaje(Tipo tipo, String texto) {
        Color color = tipo == Tipo.ERROR ? Tema.ERROR : tipo == Tipo.EXITO ? Tema.EXITO : Tema.INFO;
        String icono = tipo == Tipo.ERROR ? "warning-circle" : tipo == Tipo.EXITO ? "check-circle" : "info";
        Capa panel = new Capa(new BorderLayout(), Tema.CREMA_PAPEL, Tema.RADIO, 3, 12).conBarra(color);
        JLabel etiqueta = new JLabel();
        etiqueta.putClientProperty("html.disable", Boolean.TRUE);
        etiqueta.setText(texto);
        etiqueta.setIcon(Iconos.linea(icono, 22, color));
        etiqueta.setFont(Tema.fuente(14));
        etiqueta.setIconTextGap(12);
        etiqueta.setBorder(new EmptyBorder(0, 4, 0, 0));
        panel.add(etiqueta);
        return panel;
    }

    public void mostrar(Tipo tipo, String texto) {
        reemplazar(mensaje(tipo, texto));
    }

    public void progreso(String texto) {
        JPanel fila = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
        fila.setOpaque(false);
        fila.add(new Rueda());
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(Tema.fuente(14));
        fila.add(etiqueta);
        reemplazar(fila);
    }

    public void limpiar() {
        removeAll();
        setVisible(false);
        revalidate();
        repaint();
    }

    private void reemplazar(JComponent contenido) {
        removeAll();
        add(contenido);
        setVisible(true);
        revalidate();
        repaint();
    }

    /** Indicador circular indeterminado; el reloj solo corre mientras está en pantalla. */
    private static final class Rueda extends JComponent {

        private int angulo;
        private final Timer reloj = new Timer(30, e -> {
            angulo = (angulo + 12) % 360;
            repaint();
        });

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
            return new Dimension(36, 36);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.suavizado(g);
            g2.setStroke(new BasicStroke(4));
            g2.setColor(Tema.CREMA_OSCURO);
            g2.drawOval(2, 2, 32, 32);
            g2.setColor(Tema.TERRACOTA);
            g2.drawArc(2, 2, 32, 32, -angulo, 90);
            g2.dispose();
        }
    }
}
