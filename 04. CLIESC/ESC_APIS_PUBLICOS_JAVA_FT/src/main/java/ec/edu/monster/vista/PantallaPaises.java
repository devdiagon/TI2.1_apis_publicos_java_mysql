package ec.edu.monster.vista;

import ec.edu.monster.modelo.Pais;
import ec.edu.monster.vista.componentes.Boton;
import ec.edu.monster.vista.componentes.Capa;
import ec.edu.monster.vista.componentes.Columna;
import ec.edu.monster.vista.componentes.Enlace;
import ec.edu.monster.vista.componentes.Formulario;
import ec.edu.monster.vista.componentes.Formulario.Opcion;
import ec.edu.monster.vista.componentes.Iconos;
import ec.edu.monster.vista.componentes.Tabla;
import ec.edu.monster.vista.componentes.Tema;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.TextAttribute;
import java.util.List;
import java.util.Map;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** Inicio: filtros en vivo, acciones y tabla de países. */
class PantallaPaises extends Pantalla {

    private final JComboBox<Opcion> region = Formulario.selector(Pais.REGIONES, "Todas");
    private final JTextField texto = Formulario.campo("Escriba para filtrar…", 0, false);
    private final JLabel contador = new Contador();
    private final Enlace limpiar = new Enlace("Limpiar filtros");
    private final JPanel zonaTabla = Columna.panel();
    private final Timer espera = new Timer(400, e -> consultar());
    private int pedido;   // solo se pinta la respuesta del último filtro

    PantallaPaises(VentanaPrincipal ventana) {
        super(ventana);
        espera.setRepeats(false);
        Columna.agregar(contenido, filtros(), 0);
        Columna.agregar(contenido, acciones(), 16);
        Columna.agregar(contenido, zonaTabla, 16);

        region.addActionListener(e -> consultar());
        texto.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                espera.restart();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                espera.restart();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                espera.restart();
            }
        });
        texto.addActionListener(e -> consultar());
    }

    @Override
    String titulo() {
        return "Países";
    }

    @Override
    String icono() {
        return "list-magnifying-glass";
    }

    @Override
    String activa() {
        return "paises";
    }

    @Override
    int anchoMaximo() {
        return 1248;
    }

    private JPanel filtros() {
        Capa pozo = new Capa(new BorderLayout(16, 0), Tema.CREMA, Tema.RADIO_CAPA, 0, 16);
        JPanel bloqueRegion = Formulario.bloque("Región", region);
        bloqueRegion.setPreferredSize(new Dimension(220, bloqueRegion.getPreferredSize().height));
        pozo.add(bloqueRegion, BorderLayout.WEST);
        pozo.add(Formulario.bloque("Nombre", texto), BorderLayout.CENTER);
        return pozo;
    }

    private JPanel acciones() {
        JPanel fila = new JPanel(new BorderLayout(16, 0));
        fila.setOpaque(false);

        JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 8));
        izquierda.setOpaque(false);
        izquierda.add(contador);
        fila.add(izquierda, BorderLayout.WEST);

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        derecha.setOpaque(false);
        derecha.setBorder(new EmptyBorder(0, 0, 0, -16));
        limpiar.setVisible(false);
        limpiar.addActionListener(e -> ventana.irAPaises());
        Boton importar = Boton.secundario("Importar países", "cloud-arrow-down");
        importar.addActionListener(e -> ventana.procesar("Importando países…", ventana.paises::importar,
                ventana::irAPaises, ventana::error));
        Boton nuevo = Boton.primario("Nuevo país", "plus-circle");
        nuevo.addActionListener(e -> ventana.irANuevo(new Pais(null, null, null, -1, null), null));
        derecha.add(limpiar);
        derecha.add(importar);
        derecha.add(nuevo);
        fila.add(derecha, BorderLayout.EAST);
        return fila;
    }

    void consultar() {
        espera.stop();
        int propio = ++pedido;
        String filtroRegion = Formulario.valor(region);
        String filtroTexto = texto.getText();
        boolean filtrado = !filtroRegion.isEmpty() || !filtroTexto.isBlank();
        ventana.consultar(() -> ventana.paises.listar(filtroRegion, filtroTexto), lista -> {
            if (propio == pedido) {
                pintar(lista, filtrado);
            }
        });
    }

    private void pintar(List<Pais> lista, boolean filtrado) {
        contador.setText(lista.size() + " países");
        limpiar.setVisible(filtrado);

        Object[][] filas = lista.stream().map(p -> new Object[]{
            p.getNombre(),
            p.getCapital(),
            Pais.REGIONES.getOrDefault(p.getRegion(), p.getRegion()),
            Tema.numero(p.getPoblacion()),
            p.getMoneda()
        }).toArray(Object[][]::new);

        // Mismo límite que la web: 58 % del alto de la ventana
        Tabla tabla = new Tabla(new Object[]{"Nombre", "Capital", "Región", "Población", "Moneda"}, filas,
                Math.max(200, (int) (ventana.getHeight() * .58)));
        tabla.renderizar(0, new CeldaEnlace());
        tabla.alinear(3, SwingConstants.RIGHT);
        if (lista.isEmpty()) {
            tabla.vacia(filtrado ? "Ningún país coincide con la búsqueda."
                    : "Aún no hay países; importe primero con «Importar países».");
        }
        enlazar(tabla.tabla(), lista);

        zonaTabla.removeAll();
        zonaTabla.add(tabla);
        ventana.refrescar();
        if (estado.isVisible()) {
            ventana.revelarEstado();   // que el aviso no quede bajo la tabla
        }
    }

    /** El nombre abre el formulario de edición. */
    private void enlazar(JTable tabla, List<Pais> lista) {
        MouseAdapter raton = new MouseAdapter() {
            private int filaEnNombre(Point punto) {
                int fila = tabla.rowAtPoint(punto);
                return fila >= 0 && tabla.columnAtPoint(punto) == 0 ? fila : -1;
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                int fila = filaEnNombre(e.getPoint());
                if (fila >= 0 && tabla.isEnabled()) {
                    ventana.irAEditar(lista.get(fila).getId());
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                tabla.setCursor(Cursor.getPredefinedCursor(filaEnNombre(e.getPoint()) >= 0
                        ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }
        };
        tabla.addMouseListener(raton);
        tabla.addMouseMotionListener(raton);
    }

    @Override
    void alMostrar() {
        texto.requestFocusInWindow();
    }

    private static final class CeldaEnlace extends Tabla.Celda {

        CeldaEnlace() {
            super(SwingConstants.LEFT);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object valor, boolean elegida,
                boolean foco, int fila, int columna) {
            super.getTableCellRendererComponent(t, valor, false, false, fila, columna);
            setForeground(Tema.TERRACOTA_OSCURO);
            setFont(Tema.negrita(16).deriveFont(Map.of(TextAttribute.UNDERLINE, TextAttribute.UNDERLINE_ON)));
            return this;
        }
    }

    /** Píldora con el número de países. */
    private static final class Contador extends JLabel {

        Contador() {
            super(" ", Iconos.linea("globe-hemisphere-west", 18, Tema.TEXTO), LEADING);
            setFont(Tema.negrita(14));
            setIconTextGap(8);
            setBorder(new EmptyBorder(6, 12, 6, 12));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.suavizado(g);
            g2.setColor(Tema.CREMA);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
            g2.setColor(Tema.CREMA_OSCURO);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
