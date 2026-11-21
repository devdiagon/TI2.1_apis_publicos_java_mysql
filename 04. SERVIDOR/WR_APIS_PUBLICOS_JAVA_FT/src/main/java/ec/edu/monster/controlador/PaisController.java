package ec.edu.monster.controlador;

import ec.edu.monster.excepciones.ExcepcionMonster;
import ec.edu.monster.modelo.ConsumoAPI;
import ec.edu.monster.modelo.Conexion;
import ec.edu.monster.modelo.Entorno;
import ec.edu.monster.modelo.Pais;
import ec.edu.monster.modelo.PaisDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/paises/*")
public class PaisController extends ControladorBase {

    private static final String PENDIENTE = "paisPendiente";

    private PaisDAO dao;
    private ConsumoAPI api;

    @Override
    public void init() {
        dao = new PaisDAO(new Conexion());
        api = new ConsumoAPI(new Entorno());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String ruta = rutaDe(req);
        switch (ruta) {
            case "":
                listar(req, resp);
                break;
            case "/nuevo":
                formulario(req, resp, new Pais());
                break;
            case "/buscar-api":
                buscarEnApi(req, resp);
                break;
            default:
                formulario(req, resp, dao.buscarPorId(entero(ruta.substring(1)))
                        .orElseThrow(() -> new ExcepcionMonster("El país no existe")));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        switch (rutaDe(req)) {
            case "/guardar":
                guardar(req, resp);
                break;
            case "/eliminar":
                eliminar(req, resp);
                break;
            case "/importar":
                importar(req, resp);
                break;
            default:
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void listar(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String region = req.getParameter("region");
        String texto = req.getParameter("texto");
        req.setAttribute("paises", dao.listar(region, texto));
        req.setAttribute("regiones", Pais.REGIONES);
        req.setAttribute("region", region);
        req.setAttribute("texto", texto);
        mostrar(req, resp, "paises");
    }

    private void formulario(HttpServletRequest req, HttpServletResponse resp, Pais pais)
            throws ServletException, IOException {
        Object pendiente = req.getSession().getAttribute(PENDIENTE);
        if (pendiente instanceof Pais) {
            pais = (Pais) pendiente;
            req.getSession().removeAttribute(PENDIENTE);
        }
        req.setAttribute("pais", pais);
        req.setAttribute("regiones", Pais.REGIONES);
        mostrar(req, resp, "pais-form");
    }

    private void buscarEnApi(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String nombre = req.getParameter("nombre");
        req.setAttribute("nombre", nombre);
        req.setAttribute("regiones", Pais.REGIONES);
        if (nombre != null && !nombre.isBlank()) {
            req.setAttribute("resultados", api.buscarPorNombre(nombre));
        }
        mostrar(req, resp, "buscar-api");
    }

    private void guardar(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String id = req.getParameter("id");
        boolean nuevo = id == null || id.isBlank();
        volverEnCasoDeError(req, nuevo ? "/paises/nuevo" : "/paises/" + id.trim());

        Pais pais = leerFormulario(req);
        if (!nuevo) {
            pais.setId(entero(id));
        }
        req.getSession().setAttribute(PENDIENTE, pais);
        validar(pais);
        if (nuevo) {
            dao.guardar(pais);
        } else {
            dao.actualizar(pais);
        }
        req.getSession().removeAttribute(PENDIENTE);
        avisar(req, "exito", nuevo ? "País guardado" : "País actualizado");
        redirigir(req, resp, "/paises");
    }

    private void eliminar(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        volverEnCasoDeError(req, "/paises");
        dao.eliminar(entero(req.getParameter("id")));
        avisar(req, "exito", "País eliminado");
        redirigir(req, resp, "/paises");
    }

    private void importar(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int total = dao.importar(api.obtenerTodos());
        avisar(req, "exito", "Importación finalizada: " + total + " países");
        redirigir(req, resp, "/paises");
    }

    private Pais leerFormulario(HttpServletRequest req) {
        Pais pais = new Pais();
        pais.setNombre(limpio(req.getParameter("nombre")));
        pais.setCapital(limpio(req.getParameter("capital")));
        pais.setRegion(limpio(req.getParameter("region")));
        pais.setMoneda(limpio(req.getParameter("moneda")));
        String poblacion = limpio(req.getParameter("poblacion"));
        if (poblacion != null && poblacion.matches("\\d{1,18}")) {
            pais.setPoblacion(Long.parseLong(poblacion));
        } else {
            pais.setPoblacion(-1);
        }
        return pais;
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

    private String limpio(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }

    private int entero(String texto) {
        try {
            return Integer.parseInt(texto == null ? "" : texto.trim());
        } catch (NumberFormatException e) {
            throw new ExcepcionMonster("Identificador inválido");
        }
    }
    
    private String rutaDe(HttpServletRequest req) {
        String info = req.getPathInfo();
        if (info == null || "/".equals(info)) {
            return "";
        }
        return info.endsWith("/") ? info.substring(0, info.length() - 1) : info;
    }
}
