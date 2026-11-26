package ec.edu.monster.controlador;

import ec.edu.monster.modelo.Pais;
import ec.edu.monster.modelo.PaisDAO;
import java.util.LinkedHashMap;
import java.util.Map;

public class ReporteController {

    /** conteo está ordenado de mayor a menor; masPoblado es null si no hay países. */
    public record Reporte(Map<String, Integer> conteo, Pais masPoblado) {
    }

    private final PaisDAO dao;

    public ReporteController(PaisDAO dao) {
        this.dao = dao;
    }

    public Reporte generar() {
        Map<String, Integer> conteo = new LinkedHashMap<>();
        dao.contarPorRegion().forEach((region, total) ->
                conteo.put(Pais.REGIONES.getOrDefault(region, region), total));
        return new Reporte(conteo, conteo.isEmpty() ? null : dao.masPoblado().orElse(null));
    }
}
