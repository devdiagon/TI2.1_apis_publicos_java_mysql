package ec.edu.monster.vista.componentes;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/** Fábrica de campos, selectores y bloques "etiqueta + control". */
public final class Formulario {

    /** Opción de un selector: valor que se guarda y texto que se muestra. */
    public record Opcion(String valor, String texto) {

        @Override
        public String toString() {
            return texto;
        }
    }

    private Formulario() {
    }

    public static JTextField campo(String placeholder, int maximo, boolean soloNumeros) {
        JTextField campo = new JTextField() {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(super.getPreferredSize().width, Tema.ALTO_CONTROL);
            }
        };
        campo.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        campo.putClientProperty(FlatClientProperties.STYLE, "margin: 4,10,4,10");
        ((AbstractDocument) campo.getDocument()).setDocumentFilter(new Limite(maximo, soloNumeros));
        return campo;
    }

    /** Selector con una primera opción sin valor (Todas, Seleccione…). */
    public static JComboBox<Opcion> selector(Map<String, String> opciones, String vacio) {
        JComboBox<Opcion> selector = new JComboBox<>() {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(super.getPreferredSize().width, Tema.ALTO_CONTROL);
            }
        };
        selector.addItem(new Opcion("", vacio));
        opciones.forEach((valor, texto) -> selector.addItem(new Opcion(valor, texto)));
        selector.setMaximumRowCount(10);
        selector.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                    boolean elegido, boolean foco) {
                super.getListCellRendererComponent(lista, valor, indice, elegido, foco);
                setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
                return this;
            }
        });
        return selector;
    }

    /** Selecciona el valor; si no está entre las opciones (región nueva de la API), lo agrega. */
    public static void seleccionar(JComboBox<Opcion> selector, String valor) {
        if (valor == null || valor.isBlank()) {
            selector.setSelectedIndex(0);
            return;
        }
        for (int i = 0; i < selector.getItemCount(); i++) {
            if (selector.getItemAt(i).valor().equals(valor)) {
                selector.setSelectedIndex(i);
                return;
            }
        }
        selector.addItem(new Opcion(valor, valor));
        selector.setSelectedIndex(selector.getItemCount() - 1);
    }

    public static String valor(JComboBox<Opcion> selector) {
        return ((Opcion) selector.getSelectedItem()).valor();
    }

    public static JPanel bloque(String etiqueta, JComponent control) {
        JPanel bloque = new JPanel(new BorderLayout(0, 6));
        bloque.setOpaque(false);
        JLabel rotulo = new JLabel(etiqueta);
        rotulo.setFont(Tema.negrita(14));
        rotulo.setLabelFor(control);
        bloque.add(rotulo, BorderLayout.NORTH);
        bloque.add(control, BorderLayout.CENTER);
        return bloque;
    }

    /** Longitud máxima y, si se pide, solo dígitos (al escribir o pegar). */
    private static final class Limite extends DocumentFilter {

        private final int maximo;
        private final boolean soloNumeros;

        Limite(int maximo, boolean soloNumeros) {
            this.maximo = maximo;
            this.soloNumeros = soloNumeros;
        }

        @Override
        public void insertString(FilterBypass fb, int desde, String texto, AttributeSet atributos)
                throws BadLocationException {
            replace(fb, desde, 0, texto, atributos);
        }

        @Override
        public void replace(FilterBypass fb, int desde, int largo, String texto, AttributeSet atributos)
                throws BadLocationException {
            String nuevo = texto == null ? "" : texto;
            if (soloNumeros) {
                nuevo = nuevo.replaceAll("\\D+", "");
            }
            if (maximo > 0) {
                int libre = Math.max(0, maximo - (fb.getDocument().getLength() - largo));
                nuevo = nuevo.substring(0, Math.min(libre, nuevo.length()));
            }
            super.replace(fb, desde, largo, nuevo, atributos);
        }
    }
}
