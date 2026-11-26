package ec.edu.monster.vista.componentes;

import java.awt.Cursor;
import java.awt.font.TextAttribute;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;

/** Botón con aspecto de enlace subrayado. */
public class Enlace extends JButton {

    public Enlace(String texto) {
        super(texto);
        setFont(Tema.fuente(14).deriveFont(Map.of(TextAttribute.UNDERLINE, TextAttribute.UNDERLINE_ON)));
        setForeground(Tema.TERRACOTA_OSCURO);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setBorder(new EmptyBorder(0, 0, 0, 0));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
}
