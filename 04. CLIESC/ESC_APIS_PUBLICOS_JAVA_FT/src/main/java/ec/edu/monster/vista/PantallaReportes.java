package ec.edu.monster.vista;

import ec.edu.monster.controlador.ReporteController.Reporte;
import ec.edu.monster.modelo.Pais;
import ec.edu.monster.vista.componentes.Capa;
import ec.edu.monster.vista.componentes.Columna;
import ec.edu.monster.vista.componentes.Globo;
import ec.edu.monster.vista.componentes.Insignia;
import ec.edu.monster.vista.componentes.Tabla;
import ec.edu.monster.vista.componentes.Tema;
import ec.edu.monster.vista.componentes.ZonaEstado;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.Map;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Países por región, globo y datos destacados. */
class PantallaReportes extends Pantalla {

    PantallaReportes(VentanaPrincipal ventana, Reporte reporte) {
        super(ventana);
        if (reporte.conteo().isEmpty()) {
            contenido.add(ZonaEstado.mensaje(ZonaEstado.Tipo.INFO,
                    "Aún no hay países; importe primero desde Inicio"));
            return;
        }
        Map.Entry<String, Integer> primera = reporte.conteo().entrySet().iterator().next();
        Columna.agregar(contenido, regiones(reporte.conteo(), primera.getValue()), 0);

        JPanel datos = new JPanel(new GridLayout(1, 2, 24, 0));
        datos.setOpaque(false);
        datos.add(destacado("map-trifold", "Región con más países",
                primera.getKey() + " · " + primera.getValue()));
        Pais poblado = reporte.masPoblado();
        if (poblado != null) {
            datos.add(destacado("users-three", "País más poblado",
                    poblado.getNombre() + " · " + Tema.numero(poblado.getPoblacion()) + " hab."));
        }
        Columna.agregar(contenido, datos, 28);
    }

    @Override
    String titulo() {
        return "Reportes";
    }

    @Override
    String icono() {
        return "chart-bar";
    }

    @Override
    String activa() {
        return "reportes";
    }

    @Override
    int anchoMaximo() {
        return 1248;
    }

    private JPanel regiones(Map<String, Integer> conteo, int maximo) {
        Object[][] filas = conteo.entrySet().stream()
                .map(e -> new Object[]{e.getKey(), e.getValue(), e.getValue()})
                .toArray(Object[][]::new);
        Tabla tabla = new Tabla(new Object[]{"Región", "Países", ""}, filas, Integer.MAX_VALUE);
        tabla.alinear(1, SwingConstants.RIGHT);
        tabla.renderizar(2, new Tabla.Barra(maximo));
        tabla.tabla().getColumnModel().getColumn(0).setPreferredWidth(200);
        tabla.tabla().getColumnModel().getColumn(1).setPreferredWidth(100);
        tabla.tabla().getColumnModel().getColumn(2).setPreferredWidth(200);

        Capa globo = new Capa(new BorderLayout(), Tema.CREMA_PAPEL, Tema.RADIO_CAPA, 4, 16);
        globo.add(new Globo());
        globo.setPreferredSize(new Dimension(300, 316));

        // Cada columna se alinea arriba y conserva su propio alto
        JPanel izquierda = new JPanel(new BorderLayout());
        izquierda.setOpaque(false);
        izquierda.add(tabla, BorderLayout.NORTH);
        JPanel derecha = new JPanel(new BorderLayout());
        derecha.setOpaque(false);
        derecha.add(globo, BorderLayout.NORTH);

        JPanel fila = new JPanel(new BorderLayout(24, 0));
        fila.setOpaque(false);
        fila.add(izquierda, BorderLayout.CENTER);
        fila.add(derecha, BorderLayout.EAST);
        return fila;
    }

    private JPanel destacado(String icono, String etiqueta, String valor) {
        Capa tarjeta = new Capa(new BorderLayout(16, 0), Tema.CREMA_PAPEL, Tema.RADIO_CAPA, 4, 20);
        tarjeta.add(new Insignia(icono, 56, 32, Tema.VINO), BorderLayout.WEST);
        JPanel textos = new JPanel(new GridLayout(2, 1));
        textos.setOpaque(false);
        JLabel pequeno = new JLabel(etiqueta);
        pequeno.setFont(Tema.fuente(14));
        pequeno.setForeground(Tema.TEXTO_SEC);
        JLabel grande = new JLabel();
        grande.putClientProperty("html.disable", Boolean.TRUE);
        grande.setText(valor);
        grande.setToolTipText(valor);
        grande.setFont(Tema.negrita(20));
        textos.add(pequeno);
        textos.add(grande);
        tarjeta.add(textos, BorderLayout.CENTER);
        return tarjeta;
    }
}
