package ec.edu.monster.controlador;

import ec.edu.monster.modelo.Conexion;
import ec.edu.monster.modelo.Pais;
import ec.edu.monster.modelo.PaisDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

@WebServlet("/reportes")
public class ReporteController extends ControladorBase {

    private PaisDAO dao;

    @Override
    public void init() {
        dao = new PaisDAO(new Conexion());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Map<String, Integer> conteo = new LinkedHashMap<>();
        dao.contarPorRegion().forEach((region, total) ->
                conteo.put(Pais.REGIONES.getOrDefault(region, region), total));

        req.setAttribute("conteo", conteo);
        if (!conteo.isEmpty()) {
            Map.Entry<String, Integer> primera = conteo.entrySet().iterator().next();
            req.setAttribute("regionTop", primera.getKey());
            req.setAttribute("regionTopTotal", primera.getValue());
            req.setAttribute("masPoblado", dao.masPoblado().orElse(null));
        }
        mostrar(req, resp, "reportes");
    }
}
