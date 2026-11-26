package ec.edu.monster.vista;

import ec.edu.monster.vista.componentes.Boton;
import ec.edu.monster.vista.componentes.Columna;
import ec.edu.monster.vista.componentes.ZonaEstado;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JPanel;

class PantallaError extends Pantalla {

    private final Boton volver = Boton.primario("Volver al inicio", "house");

    PantallaError(VentanaPrincipal ventana, String mensaje) {
        super(ventana);
        contenido.add(ZonaEstado.mensaje(ZonaEstado.Tipo.ERROR, mensaje));
        JPanel fila = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        fila.setOpaque(false);
        volver.addActionListener(e -> ventana.irAPaises());
        fila.add(volver);
        Columna.agregar(contenido, fila, 24);
    }

    @Override
    String titulo() {
        return "Error";
    }

    @Override
    String icono() {
        return "warning-circle";
    }

    @Override
    String activa() {
        return "";
    }

    @Override
    int anchoMaximo() {
        return 648;
    }

    @Override
    JButton botonPorDefecto() {
        return volver;
    }
}
