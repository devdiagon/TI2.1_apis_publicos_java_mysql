package ec.edu.monster.vista.componentes;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Rectangle;
import javax.swing.JPanel;
import javax.swing.Scrollable;

/** Contenido desplazable: centra la hoja con un ancho máximo, como .pagina en la web. */
public class Pagina extends JPanel implements Scrollable {

    private static final int ARRIBA = 24;   // 48 de la web menos lo que la cinta ya sobresale
    private static final int ABAJO = 48;
    private static final int LADO = 24;

    private Component hoja;
    private int maximo;

    public Pagina() {
        super(null);
        setOpaque(false);
    }

    public void mostrar(Component nueva, int anchoMaximo) {
        removeAll();
        hoja = nueva;
        maximo = anchoMaximo;
        add(nueva);
        revalidate();
        repaint();
    }

    @Override
    public void doLayout() {
        if (hoja != null) {
            int ancho = Math.min(maximo, getWidth()) - LADO * 2;
            hoja.setBounds((getWidth() - ancho) / 2, ARRIBA, ancho + 8, hoja.getPreferredSize().height);
        }
    }

    @Override
    public Dimension getPreferredSize() {
        int alto = hoja == null ? 0 : hoja.getPreferredSize().height;
        return new Dimension(600, ARRIBA + alto + ABAJO);
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visible, int orientacion, int direccion) {
        return 24;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visible, int orientacion, int direccion) {
        return visible.height - 48;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }
}
