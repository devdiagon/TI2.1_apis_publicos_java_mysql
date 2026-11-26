package ec.edu.monster.vista;

import ec.edu.monster.modelo.Pais;
import ec.edu.monster.vista.componentes.Boton;
import ec.edu.monster.vista.componentes.Capa;
import ec.edu.monster.vista.componentes.Columna;
import ec.edu.monster.vista.componentes.Formulario;
import ec.edu.monster.vista.componentes.Tema;
import ec.edu.monster.vista.componentes.ZonaEstado;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Consulta un país en la API y permite guardarlo en la base de datos. */
class PantallaBuscarApi extends Pantalla {

    private final JTextField nombre = Formulario.campo("Por ejemplo: Ecuador, Uruguay, Portugal", 0, false);
    private final Boton buscar = Boton.primario("Buscar", "magnifying-glass");
    private final JPanel resultados = Columna.panel();

    PantallaBuscarApi(VentanaPrincipal ventana) {
        super(ventana);
        JPanel fila = new JPanel(new BorderLayout(16, 0));
        fila.setOpaque(false);
        fila.add(Formulario.bloque("Nombre común (en inglés)", nombre), BorderLayout.CENTER);
        JPanel junto = new JPanel(new BorderLayout());
        junto.setOpaque(false);
        junto.add(buscar, BorderLayout.SOUTH);
        fila.add(junto, BorderLayout.EAST);
        buscar.addActionListener(e -> buscar());
        Columna.agregar(contenido, fila, 0);
        Columna.agregar(contenido, resultados, 0);
    }

    @Override
    String titulo() {
        return "Buscar en la API";
    }

    @Override
    String icono() {
        return "cloud-arrow-down";
    }

    @Override
    String activa() {
        return "buscar";
    }

    @Override
    int anchoMaximo() {
        return 728;
    }

    @Override
    JButton botonPorDefecto() {
        return buscar;
    }

    @Override
    void alMostrar() {
        nombre.requestFocusInWindow();
    }

    private void buscar() {
        String texto = nombre.getText();
        if (texto.isBlank()) {
            ventana.error("Escriba el nombre del país");
            return;
        }
        estado.limpiar();
        resultados.removeAll();
        ventana.procesar("Consultando…", () -> ventana.paises.buscarEnApi(texto), this::pintar,
                ventana::irAError);
    }

    private void pintar(List<Pais> paises) {
        resultados.removeAll();
        if (paises.isEmpty()) {
            Columna.agregar(resultados,
                    ZonaEstado.mensaje(ZonaEstado.Tipo.INFO, "No se encontraron países con ese nombre"), 16);
        }
        for (Pais pais : paises) {
            Columna.agregar(resultados, ficha(pais), 24);
        }
        ventana.refrescar();
    }

    private JPanel ficha(Pais pais) {
        Capa ficha = new Capa(new BorderLayout(0, 20), Tema.CREMA_PAPEL, Tema.RADIO_CAPA, 4, 20);
        JPanel datos = new JPanel(new GridBagLayout());
        datos.setOpaque(false);
        dato(datos, 0, "Nombre", pais.getNombre());
        dato(datos, 1, "Capital", pais.getCapital());
        dato(datos, 2, "Región", Pais.REGIONES.getOrDefault(pais.getRegion(), pais.getRegion()));
        dato(datos, 3, "Población", Tema.numero(pais.getPoblacion()));
        dato(datos, 4, "Moneda", pais.getMoneda());
        ficha.add(datos, BorderLayout.CENTER);

        Boton guardar = Boton.primario("Guardar en la base de datos", "floppy-disk");
        guardar.addActionListener(e -> guardar(pais));
        JPanel centrado = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        centrado.setOpaque(false);
        centrado.add(guardar);
        ficha.add(centrado, BorderLayout.SOUTH);
        return ficha;
    }

    private void dato(JPanel datos, int fila, String etiqueta, String valor) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = fila;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(0, 0, 8, 0);

        JLabel rotulo = new JLabel(etiqueta);
        rotulo.setFont(Tema.negrita(14));
        rotulo.setForeground(Tema.TEXTO_SEC);
        rotulo.setPreferredSize(new Dimension(120, 22));
        datos.add(rotulo, g);

        boolean sinDato = valor == null || valor.isBlank();
        JLabel texto = new JLabel();
        texto.putClientProperty("html.disable", Boolean.TRUE);
        texto.setText(sinDato ? "—" : valor);
        texto.setForeground(sinDato ? Tema.TEXTO_SEC : Tema.TEXTO);
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        datos.add(texto, g);
    }

    /** Si no se puede guardar, se pasa al formulario con los datos para corregirlos. */
    private void guardar(Pais pais) {
        // El controlador normaliza el país que recibe: se le entrega una copia
        Pais copia = new Pais(pais.getNombre(), pais.getCapital(), pais.getRegion(),
                pais.getPoblacion(), pais.getMoneda());
        ventana.procesar("Guardando…", () -> ventana.paises.guardar(copia), ventana::irAPaises,
                mensaje -> ventana.irANuevo(pais, mensaje));
    }
}
