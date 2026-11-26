package ec.edu.monster.vista.componentes;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

/** Tabla plana: encabezado fijo, filas de 40, sin cuadrícula vertical ni selección. */
public class Tabla extends Capa {

    private static final int ALTO_FILA = 40;

    private final JTable tabla;
    private final JScrollPane desplazamiento;
    private final int altoMaximo;

    public Tabla(Object[] columnas, Object[][] filas, int altoMaximo) {
        super(new BorderLayout(), Tema.CREMA_PAPEL, Tema.RADIO_CAPA, 0, 1);
        this.altoMaximo = altoMaximo;
        tabla = new JTable(new DefaultTableModel(filas, columnas) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        });
        tabla.setRowHeight(ALTO_FILA);
        tabla.setFont(Tema.fuente(16));
        tabla.setForeground(Tema.TEXTO);
        tabla.setBackground(Tema.CREMA_PAPEL);
        tabla.setGridColor(Tema.CREMA);
        tabla.setShowHorizontalLines(true);
        tabla.setShowVerticalLines(false);
        tabla.setIntercellSpacing(new Dimension(0, 1));
        tabla.setRowSelectionAllowed(false);
        tabla.setCellSelectionEnabled(false);
        tabla.setFocusable(false);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getTableHeader().setResizingAllowed(false);
        tabla.getTableHeader().setPreferredSize(new Dimension(0, ALTO_FILA));
        tabla.getTableHeader().setDefaultRenderer(new Encabezado());
        for (int i = 0; i < columnas.length; i++) {
            alinear(i, SwingConstants.LEFT);
        }
        desplazamiento = new JScrollPane(tabla);
        desplazamiento.setBorder(BorderFactory.createEmptyBorder());
        desplazamiento.getViewport().setBackground(Tema.CREMA_PAPEL);
        add(desplazamiento);
    }

    /** Recorta el contenido a las esquinas redondeadas y vuelve a trazar el borde. */
    @Override
    protected void paintChildren(Graphics g) {
        int arco = Tema.RADIO_CAPA * 2;
        Graphics2D recorte = (Graphics2D) g.create();
        recorte.clip(new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, arco - 2, arco - 2));
        super.paintChildren(recorte);
        recorte.dispose();
        Graphics2D borde = Tema.suavizado(g);
        borde.setColor(Tema.CREMA_OSCURO);
        borde.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arco, arco);
        borde.dispose();
    }

    public JTable tabla() {
        return tabla;
    }

    public void alinear(int columna, int alineacion) {
        tabla.getColumnModel().getColumn(columna).setCellRenderer(new Celda(alineacion));
    }

    public void renderizar(int columna, TableCellRenderer renderizador) {
        tabla.getColumnModel().getColumn(columna).setCellRenderer(renderizador);
    }

    /** Muestra un texto centrado en lugar de las filas. */
    public void vacia(String texto) {
        JLabel aviso = new JLabel(texto, SwingConstants.CENTER);
        aviso.setForeground(Tema.TEXTO_SEC);
        aviso.setBorder(new EmptyBorder(32, 12, 32, 12));
        add(aviso, BorderLayout.SOUTH);
        desplazamiento.setPreferredSize(new Dimension(0, ALTO_FILA));
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        if (tabla.getRowCount() == 0) {
            return d;
        }
        int alto = ALTO_FILA + tabla.getRowCount() * ALTO_FILA + 2;
        return new Dimension(d.width, Math.min(alto, altoMaximo));
    }

    /** Celda base: margen lateral de 12; "—" si no hay dato. */
    public static class Celda extends DefaultTableCellRenderer {

        public Celda(int alineacion) {
            setHorizontalAlignment(alineacion);
            putClientProperty("html.disable", Boolean.TRUE);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object valor, boolean elegida,
                boolean foco, int fila, int columna) {
            boolean sinDato = valor == null || valor.toString().isEmpty();
            super.getTableCellRendererComponent(t, sinDato ? "—" : valor, false, false, fila, columna);
            setForeground(sinDato ? Tema.TEXTO_SEC : Tema.TEXTO);
            setBackground(Tema.CREMA_PAPEL);
            setBorder(new EmptyBorder(0, 12, 0, 12));
            return this;
        }
    }

    private static final class Encabezado extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable t, Object valor, boolean elegida,
                boolean foco, int fila, int columna) {
            super.getTableCellRendererComponent(t, valor, false, false, fila, columna);
            setFont(Tema.negrita(13));
            setForeground(Tema.TEXTO);
            setBackground(Tema.CREMA);
            setHorizontalAlignment("Población".equals(valor) || "Países".equals(valor)
                    ? SwingConstants.RIGHT : SwingConstants.LEFT);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 2, 0, Tema.CREMA_OSCURO),
                    new EmptyBorder(0, 12, 0, 12)));
            return this;
        }
    }

    /** Barra horizontal proporcional para el reporte. */
    public static final class Barra extends JLabel implements TableCellRenderer {

        private final int maximo;
        private int valor;

        public Barra(int maximo) {
            this.maximo = maximo;
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object dato, boolean elegida,
                boolean foco, int fila, int columna) {
            valor = (Integer) dato;
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.suavizado(g);
            int ancho = getWidth() - 24;
            int y = (getHeight() - 12) / 2;
            g2.setColor(Tema.CREMA);
            g2.fillRoundRect(12, y, ancho, 12, 12, 12);
            g2.setColor(Tema.CREMA_OSCURO);
            g2.drawRoundRect(12, y, ancho - 1, 11, 12, 12);
            g2.setColor(Tema.VERDE);
            g2.fillRoundRect(12, y, Math.max(6, ancho * valor / maximo), 12, 12, 12);
            g2.dispose();
        }
    }
}
