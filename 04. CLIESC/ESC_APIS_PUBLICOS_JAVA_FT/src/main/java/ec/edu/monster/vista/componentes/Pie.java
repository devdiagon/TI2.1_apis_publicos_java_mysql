package ec.edu.monster.vista.componentes;

import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

public class Pie extends JPanel {

    public Pie() {
        super(new BorderLayout(24, 0));
        setBackground(Tema.NEGRO);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, Tema.BORDE_PIE),
                new EmptyBorder(16, 24, 16, 24)));
        add(texto("Arquitectura de Software - 36883"), BorderLayout.WEST);
        add(texto("Frederick Tipán"), BorderLayout.EAST);
    }

    private static JLabel texto(String contenido) {
        JLabel etiqueta = new JLabel(contenido);
        etiqueta.setFont(Tema.fuente(14));
        etiqueta.setForeground(Tema.CREMA_CLARO);
        return etiqueta;
    }
}
