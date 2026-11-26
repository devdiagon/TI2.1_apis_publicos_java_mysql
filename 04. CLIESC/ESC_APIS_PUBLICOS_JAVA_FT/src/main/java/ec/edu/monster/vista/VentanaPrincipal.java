package ec.edu.monster.vista;

import ec.edu.monster.controlador.PaisController;
import ec.edu.monster.controlador.ReporteController;
import ec.edu.monster.excepciones.ExcepcionMonster;
import ec.edu.monster.modelo.Pais;
import ec.edu.monster.vista.componentes.BarraNavegacion;
import ec.edu.monster.vista.componentes.FondoMapa;
import ec.edu.monster.vista.componentes.Pagina;
import ec.edu.monster.vista.componentes.Pie;
import ec.edu.monster.vista.componentes.ZonaEstado.Tipo;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.AbstractAction;
import javax.swing.AbstractButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.text.JTextComponent;

/** Ventana única: barra, pantalla actual sobre el mapa y pie. También navega y ejecuta tareas. */
public class VentanaPrincipal extends JFrame {

    private static final Logger LOG = Logger.getLogger(VentanaPrincipal.class.getName());
    private static final String MSG_GENERICO = "Error interno de la aplicación";

    final PaisController paises;
    final ReporteController reportes;

    private final BarraNavegacion barra = new BarraNavegacion();
    private final Pagina pagina = new Pagina();
    private final JScrollPane desplazamiento = new JScrollPane(pagina,
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
    private Pantalla actual;
    private boolean ocupado;
    private int navegacion;   // descarta respuestas de pantallas que ya no se ven

    public VentanaPrincipal(PaisController paises, ReporteController reportes) {
        super("APIs públicas Java");
        this.paises = paises;
        this.reportes = reportes;
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        barra.agregar("paises", "Inicio", "house", this::irAPaises);
        barra.agregar("buscar", "Buscar en la API", "cloud-arrow-down", this::irABuscar);
        barra.agregar("reportes", "Reportes", "chart-bar", this::irAReportes);

        FondoMapa fondo = new FondoMapa();
        desplazamiento.setOpaque(false);
        desplazamiento.setBorder(null);
        desplazamiento.getViewport().setOpaque(false);
        // El fondo es fijo: al desplazar hay que repintar todo
        desplazamiento.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        desplazamiento.getVerticalScrollBar().setUnitIncrement(24);
        fondo.add(desplazamiento);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(barra, BorderLayout.NORTH);
        raiz.add(fondo, BorderLayout.CENTER);
        raiz.add(new Pie(), BorderLayout.SOUTH);
        setContentPane(raiz);

        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancelar");
        getRootPane().getActionMap().put("cancelar", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!ocupado && actual != null && actual.alCancelar() != null) {
                    actual.alCancelar().run();
                }
            }
        });

        setMinimumSize(new Dimension(900, 640));
        setSize(1100, 720);
        setLocationRelativeTo(null);
    }

    // ----- Navegación -----

    public void irAPaises() {
        irAPaises(null);
    }

    void irAPaises(String exito) {
        PantallaPaises pantalla = new PantallaPaises(this);
        mostrar(pantalla);
        if (exito != null) {
            pantalla.estado.mostrar(Tipo.EXITO, exito);
        }
        pantalla.consultar();
    }

    void irANuevo(Pais borrador, String error) {
        mostrar(new PantallaFormulario(this, borrador));
        if (error != null) {
            error(error);
        }
    }

    void irAEditar(int id) {
        consultar(() -> paises.buscarPorId(id), pais -> mostrar(new PantallaFormulario(this, pais)));
    }

    public void irABuscar() {
        mostrar(new PantallaBuscarApi(this));
    }

    public void irAReportes() {
        consultar(reportes::generar, reporte -> mostrar(new PantallaReportes(this, reporte)));
    }

    void irAError(String mensaje) {
        mostrar(new PantallaError(this, mensaje));
    }

    private void mostrar(Pantalla pantalla) {
        navegacion++;
        actual = pantalla;
        setTitle(pantalla.titulo() + " · APIs públicas Java");
        barra.activar(pantalla.activa());
        pagina.mostrar(pantalla.construir(), pantalla.anchoMaximo());
        getRootPane().setDefaultButton(pantalla.botonPorDefecto());
        desplazamiento.getVerticalScrollBar().setValue(0);
        SwingUtilities.invokeLater(pantalla::alMostrar);
    }

    /** Vuelve a calcular el alto de la pantalla cuando cambia su contenido. */
    void refrescar() {
        pagina.revalidate();
        pagina.repaint();
    }

    int altoVisible() {
        return getHeight();
    }

    boolean confirmar(String pregunta) {
        Object[] opciones = {"Aceptar", "Cancelar"};
        return JOptionPane.showOptionDialog(this, pregunta, "Confirmar", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[1]) == 0;
    }

    // ----- Tareas fuera del hilo de eventos -----

    /** Lectura: si falla, se muestra la pantalla de error (como un GET en la web). */
    <T> void consultar(Supplier<T> tarea, Consumer<T> alTerminar) {
        int origen = navegacion;
        enSegundoPlano(tarea, resultado -> {
            if (origen == navegacion) {
                alTerminar.accept(resultado);
            }
        }, mensaje -> {
            if (origen == navegacion) {
                irAError(mensaje);
            }
        });
    }

    /** Operación con progreso y controles bloqueados (como un formulario en la web). */
    <T> void procesar(String progreso, Supplier<T> tarea, Consumer<T> alTerminar, Consumer<String> alFallar) {
        if (ocupado) {
            return;
        }
        ocupado = true;
        Pantalla origen = actual;
        List<Component> bloqueados = bloquear(pagina);
        barra.habilitar(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        origen.estado.progreso(progreso);
        refrescar();
        revelarEstado();
        Runnable liberar = () -> {
            ocupado = false;
            setCursor(Cursor.getDefaultCursor());
            barra.habilitar(true);
            bloqueados.forEach(c -> c.setEnabled(true));
            origen.estado.limpiar();
            refrescar();
        };
        enSegundoPlano(tarea, resultado -> {
            liberar.run();
            alTerminar.accept(resultado);
        }, mensaje -> {
            liberar.run();
            alFallar.accept(mensaje);
        });
    }

    /** Muestra un error en la zona de estado de la pantalla actual. */
    void error(String mensaje) {
        actual.estado.mostrar(Tipo.ERROR, mensaje);
        refrescar();
        revelarEstado();
    }

    void revelarEstado() {
        Pantalla pantalla = actual;
        SwingUtilities.invokeLater(() -> pantalla.estado.scrollRectToVisible(
                new Rectangle(pantalla.estado.getSize())));
    }

    private List<Component> bloquear(Container contenedor) {
        List<Component> bloqueados = new ArrayList<>();
        for (Component hijo : contenedor.getComponents()) {
            boolean control = hijo instanceof AbstractButton || hijo instanceof JTextComponent
                    || hijo instanceof JComboBox;
            if (control && hijo.isEnabled()) {
                hijo.setEnabled(false);
                bloqueados.add(hijo);
            } else if (!control && hijo instanceof Container interior) {
                bloqueados.addAll(bloquear(interior));
            }
        }
        return bloqueados;
    }

    private <T> void enSegundoPlano(Supplier<T> tarea, Consumer<T> bien, Consumer<String> mal) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() {
                return tarea.get();
            }

            @Override
            protected void done() {
                T resultado;
                try {
                    resultado = get();
                } catch (ExecutionException e) {
                    mal.accept(mensajeDe(e.getCause()));
                    return;
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    mal.accept(MSG_GENERICO);
                    return;
                }
                bien.accept(resultado);
            }
        }.execute();
    }

    private static String mensajeDe(Throwable causa) {
        if (causa instanceof ExcepcionMonster) {
            if (causa.getCause() != null) {
                LOG.log(Level.WARNING, causa.getMessage(), causa.getCause());
            }
            return causa.getMessage();
        }
        LOG.log(Level.SEVERE, "Error inesperado", causa);
        return MSG_GENERICO;
    }
}
