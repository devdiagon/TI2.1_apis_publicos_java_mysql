package ec.edu.monster.vista;

import ec.edu.monster.controlador.PaisController;
import ec.edu.monster.modelo.Pais;
import ec.edu.monster.vista.componentes.Boton;
import ec.edu.monster.vista.componentes.Columna;
import ec.edu.monster.vista.componentes.Formulario;
import ec.edu.monster.vista.componentes.Formulario.Opcion;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Alta y edición de un país. */
class PantallaFormulario extends Pantalla {

    private final int id;
    private final JTextField nombre = Formulario.campo("", Pais.LONGITUD_MAXIMA, false);
    private final JTextField capital = Formulario.campo("", Pais.LONGITUD_MAXIMA, false);
    private final JComboBox<Opcion> region = Formulario.selector(Pais.REGIONES, "Seleccione…");
    private final JTextField poblacion = Formulario.campo("Solo dígitos", 0, true);
    private final JTextField moneda = Formulario.campo("", Pais.LONGITUD_MAXIMA, false);
    private final Boton guardar = Boton.primario("Guardar", "floppy-disk");

    PantallaFormulario(VentanaPrincipal ventana, Pais pais) {
        super(ventana);
        id = pais.getId();

        nombre.setText(pais.getNombre());
        capital.setText(pais.getCapital());
        Formulario.seleccionar(region, pais.getRegion());
        poblacion.setText(pais.getPoblacion() >= 0 ? String.valueOf(pais.getPoblacion()) : "");
        moneda.setText(pais.getMoneda());

        Columna.agregar(contenido, Formulario.bloque("Nombre", nombre), 0);
        Columna.agregar(contenido, Formulario.bloque("Capital", capital), 16);
        Columna.agregar(contenido, Formulario.bloque("Región", region), 16);
        Columna.agregar(contenido, Formulario.bloque("Población", poblacion), 16);
        Columna.agregar(contenido, Formulario.bloque("Moneda", moneda), 16);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        botones.setOpaque(false);
        guardar.addActionListener(e -> guardar());
        Boton cancelar = Boton.secundario("Cancelar", "x");
        cancelar.addActionListener(e -> ventana.irAPaises());
        botones.add(guardar);
        botones.add(cancelar);
        Columna.agregar(contenido, botones, 24);

        if (id > 0) {
            Boton eliminar = Boton.secundario("Eliminar", "trash");
            eliminar.addActionListener(e -> eliminar());
            Columna.agregar(contenido, eliminar, 32);
        }
    }

    @Override
    String titulo() {
        return id > 0 ? "Editar país" : "Nuevo país";
    }

    @Override
    String icono() {
        return "pencil-simple-line";
    }

    @Override
    String activa() {
        return "paises";
    }

    @Override
    int anchoMaximo() {
        return 648;
    }

    @Override
    JButton botonPorDefecto() {
        return guardar;
    }

    @Override
    Runnable alCancelar() {
        return ventana::irAPaises;
    }

    @Override
    void alMostrar() {
        nombre.requestFocusInWindow();
    }

    private void guardar() {
        Pais pais = new Pais(nombre.getText(), capital.getText(), Formulario.valor(region),
                PaisController.poblacionDe(poblacion.getText()), moneda.getText());
        pais.setId(id);
        ventana.procesar("Guardando…", () -> ventana.paises.guardar(pais), ventana::irAPaises, ventana::error);
    }

    private void eliminar() {
        if (ventana.confirmar("¿Eliminar este país?")) {
            // Como en la web, un fallo al eliminar regresa a la lista con el mensaje
            ventana.procesar("Eliminando…", () -> ventana.paises.eliminar(id), ventana::irAPaises,
                    mensaje -> {
                        ventana.irAPaises();
                        ventana.error(mensaje);
                    });
        }
    }
}
