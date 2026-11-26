package ec.edu.monster;

import ec.edu.monster.controlador.PaisController;
import ec.edu.monster.controlador.ReporteController;
import ec.edu.monster.modelo.Conexion;
import ec.edu.monster.modelo.ConsumoAPI;
import ec.edu.monster.modelo.Entorno;
import ec.edu.monster.modelo.PaisDAO;
import ec.edu.monster.vista.VentanaPrincipal;
import ec.edu.monster.vista.componentes.Tema;
import javax.swing.SwingUtilities;

public class Aplicacion {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Tema.instalar();
            PaisDAO dao = new PaisDAO(new Conexion());
            PaisController paises = new PaisController(dao, new ConsumoAPI(new Entorno()));
            VentanaPrincipal ventana = new VentanaPrincipal(paises, new ReporteController(dao));
            ventana.setVisible(true);
            // La pantalla de inicio es la lista de países
            ventana.irAPaises();
        });
    }
}
