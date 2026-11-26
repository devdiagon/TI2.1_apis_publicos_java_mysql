package ec.edu.monster.vista;

import ec.edu.monster.vista.componentes.Columna;
import ec.edu.monster.vista.componentes.Hoja;
import ec.edu.monster.vista.componentes.ZonaEstado;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;

/** Base de las pantallas: equivale a la etiqueta ui:pantalla de la web. */
abstract class Pantalla {

    protected final VentanaPrincipal ventana;
    protected final JPanel contenido = Columna.panel();
    protected final ZonaEstado estado = new ZonaEstado();

    Pantalla(VentanaPrincipal ventana) {
        this.ventana = ventana;
    }

    abstract String titulo();

    abstract String icono();

    /** Elemento activo de la navegación: paises, buscar, reportes o ninguno. */
    abstract String activa();

    abstract int anchoMaximo();

    final JComponent construir() {
        return new Hoja(titulo(), icono(), contenido, estado);
    }

    /** Botón que activa la tecla Enter. */
    JButton botonPorDefecto() {
        return null;
    }

    /** Acción de la tecla Esc. */
    Runnable alCancelar() {
        return null;
    }

    void alMostrar() {
    }
}
