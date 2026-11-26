package ec.edu.monster.vista.componentes;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import javax.swing.AbstractButton;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;

/** Botón sólido primario (verde) o secundario (terracota) con capa trasera. */
public class Boton extends JButton {

    private static final int DESFASE = 3;

    private final Color normal;
    private final Color encima;
    private final Color trasera;

    public static Boton primario(String texto, String icono) {
        return new Boton(texto, icono, Tema.VERDE, Tema.VERDE_OSCURO, Tema.VERDE_OSCURO);
    }

    public static Boton secundario(String texto, String icono) {
        return new Boton(texto, icono, Tema.TERRACOTA_OSCURO, Tema.TERRACOTA_PROFUNDO, Tema.TERRACOTA_PROFUNDO);
    }

    private Boton(String texto, String icono, Color normal, Color encima, Color trasera) {
        super(texto, Iconos.linea(icono, 20, Tema.SOBRE_ACCION));
        this.normal = normal;
        this.encima = encima;
        this.trasera = trasera;
        setUI(new TextoBlanco());
        setDisabledIcon(getIcon());
        setFont(Tema.negrita(16));
        setForeground(Tema.SOBRE_ACCION);
        setIconTextGap(8);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setRolloverEnabled(true);
        setOpaque(false);
        setBorder(new EmptyBorder(0, 20, DESFASE, 20 + DESFASE));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(super.getPreferredSize().width, Tema.ALTO_CONTROL + DESFASE);
    }

    @Override
    public void paint(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        if (!isEnabled()) {
            g2.setComposite(AlphaComposite.SrcOver.derive(.6f));
        }
        super.paint(g2);
        g2.dispose();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suavizado(g);
        int ancho = getWidth() - DESFASE;
        int alto = getHeight() - DESFASE;
        int arco = Tema.RADIO * 2;
        if (isEnabled()) {
            g2.setColor(trasera);
            g2.fillRoundRect(DESFASE, DESFASE, ancho, alto, arco, arco);
        }
        Color fondo = isEnabled() && getModel().isRollover() ? encima : normal;
        g2.setColor(getModel().isPressed() ? fondo.darker() : fondo);
        g2.fillRoundRect(0, 0, ancho, alto, arco, arco);
        if (isFocusOwner()) {
            g2.setColor(Tema.CREMA_PAPEL);
            g2.drawRoundRect(2, 2, ancho - 5, alto - 5, arco - 4, arco - 4);
        }
        g2.dispose();
        super.paintComponent(g);
    }

    /** Dibuja el texto en blanco también cuando está deshabilitado (la opacidad lo atenúa). */
    private static final class TextoBlanco extends BasicButtonUI {

        @Override
        protected void paintText(Graphics g, AbstractButton boton, Rectangle area, String texto) {
            Graphics2D g2 = Tema.suavizado(g);
            g2.setColor(boton.getForeground());
            g2.drawString(texto, area.x, area.y + g2.getFontMetrics(boton.getFont()).getAscent());
            g2.dispose();
        }
    }
}
