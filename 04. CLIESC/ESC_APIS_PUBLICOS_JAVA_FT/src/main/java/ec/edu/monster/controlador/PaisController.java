package ec.edu.monster.controlador;

import ec.edu.monster.excepciones.ExcepcionMonster;
import ec.edu.monster.modelo.ConsumoAPI;
import ec.edu.monster.modelo.Pais;
import ec.edu.monster.modelo.PaisDAO;
import java.util.List;

/** Reglas de las pantallas de países. No conoce la interfaz gráfica. */
public class PaisController {

    private final PaisDAO dao;
    private final ConsumoAPI api;

    public PaisController(PaisDAO dao, ConsumoAPI api) {
        this.dao = dao;
        this.api = api;
    }

    public List<Pais> listar(String region, String texto) {
        return dao.listar(region, texto);
    }

    public Pais buscarPorId(int id) {
        return dao.buscarPorId(id).orElseThrow(() -> new ExcepcionMonster("El país no existe"));
    }

    public List<Pais> buscarEnApi(String nombre) {
        return api.buscarPorNombre(nombre);
    }

    /** Guarda un país nuevo (id 0) o actualiza el existente; devuelve el mensaje de éxito. */
    public String guardar(Pais pais) {
        pais.setNombre(limpio(pais.getNombre()));
        pais.setCapital(limpio(pais.getCapital()));
        pais.setRegion(limpio(pais.getRegion()));
        pais.setMoneda(limpio(pais.getMoneda()));
        validar(pais);
        if (pais.getId() == 0) {
            dao.guardar(pais);
            return "País guardado";
        }
        dao.actualizar(pais);
        return "País actualizado";
    }

    public String eliminar(int id) {
        dao.eliminar(id);
        return "País eliminado";
    }

    public String importar() {
        int total = dao.importar(api.obtenerTodos());
        return "Importación finalizada: " + total + " países";
    }

    /** Población escrita en el formulario; -1 si no es un entero válido. */
    public static long poblacionDe(String texto) {
        String limpio = limpio(texto);
        return limpio != null && limpio.matches("\\d{1,18}") ? Long.parseLong(limpio) : -1;
    }

    private void validar(Pais pais) {
        obligatorio(pais.getNombre(), "El nombre es obligatorio");
        obligatorio(pais.getRegion(), "La región es obligatoria");
        longitud(pais.getNombre(), "El nombre");
        longitud(pais.getCapital(), "La capital");
        longitud(pais.getRegion(), "La región");
        longitud(pais.getMoneda(), "La moneda");
        if (pais.getPoblacion() < 0) {
            throw new ExcepcionMonster("La población debe ser un número entero mayor o igual a 0");
        }
    }

    private void obligatorio(String valor, String mensaje) {
        if (valor == null) {
            throw new ExcepcionMonster(mensaje);
        }
    }

    private void longitud(String valor, String campo) {
        if (valor != null && valor.length() > Pais.LONGITUD_MAXIMA) {
            throw new ExcepcionMonster(campo + " no puede superar " + Pais.LONGITUD_MAXIMA + " caracteres");
        }
    }

    private static String limpio(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }
}
