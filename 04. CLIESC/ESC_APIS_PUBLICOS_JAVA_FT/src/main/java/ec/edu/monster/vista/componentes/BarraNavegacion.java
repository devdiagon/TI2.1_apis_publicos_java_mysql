package ec.edu.monster.vista.componentes;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** Barra superior vino con la marca y los tres destinos de la aplicación. */
public class BarraNavegacion extends JPanel {

    private final Map<String, Elemento> elementos = new LinkedHashMap<>();

    public BarraNavegacion() {
        setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
        setBackground(Tema.VINO);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, Tema.VINO_PROFUNDO),
                new EmptyBorder(8, 24, 8, 24)));
        add(new Insignia("globe-hemisphere-west", 40, 24, Tema.VINO));
        add(Box.createHorizontalStrut(12));
        JLabel marca = new JLabel("APIs públicas Java MySQL");
        marca.setFont(Tema.negrita(20));
        marca.setForeground(Tema.CREMA_CLARO);
        add(marca);
        add(Box.createHorizontalGlue());
    }

    public void agregar(String clave, String texto, String icono, Runnable accion) {
        Elemento elemento = new Elemento(texto, icono);
        elemento.addActionListener(e -> accion.run());
        elementos.put(clave, elemento);
        add(Box.createHorizontalStrut(8));
        add(elemento);
    }

    public void activar(String clave) {
        elementos.forEach((nombre, elemento) -> elemento.activar(nombre.equals(clave)));
    }

    public void habilitar(boolean habilitada) {
        elementos.values().forEach(elemento -> elemento.setEnabled(habilitada));
    }

    private static final class Elemento extends JButton {

        private static final Color ENCIMA = new Color(0xEE, 0xE0, 0xCC, 41);

        private final String icono;
        private boolean activo;

        Elemento(String texto, String icono) {
            super(texto);
            this.icono = icono;
            setFont(Tema.negrita(15));
            setIconTextGap(8);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setBorder(new EmptyBorder(0, 16, 0, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            activar(false);
        }

        void activar(boolean valor) {
            activo = valor;
            Color color = valor ? Tema.VINO : Tema.CREMA;
            setForeground(color);
            setIcon(Iconos.linea(icono, 20, color));
            setDisabledIcon(Iconos.linea(icono, 20, color));
            repaint();
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(super.getPreferredSize().width, Tema.ALTO_CONTROL);
        }

        @Override
        public Dimension getMaximumSize() {
            return getPreferredSize();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.suavizado(g);
            if (activo) {
                g2.setColor(Tema.TERRACOTA);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(Tema.CREMA_CLARO);
                g2.fillRoundRect(0, 0, getWidth(), getHeight() - 3, 16, 16);
            } else if (isEnabled() && (getModel().isRollover() || isFocusOwner())) {
                g2.setColor(ENCIMA);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
