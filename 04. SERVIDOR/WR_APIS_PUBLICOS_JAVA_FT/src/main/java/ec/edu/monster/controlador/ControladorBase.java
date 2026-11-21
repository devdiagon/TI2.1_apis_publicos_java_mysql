package ec.edu.monster.controlador;

import ec.edu.monster.excepciones.ExcepcionMonster;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

public abstract class ControladorBase extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(ControladorBase.class.getName());
    private static final String MSG_GENERICO = "Error interno del servidor";
    private static final String RETORNO = "retorno";

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        try {
            super.service(req, resp);
        } catch (ExcepcionMonster e) {
            if (e.getCause() != null) {
                LOG.log(Level.WARNING, e.getMessage(), e.getCause());
            }
            manejarError(req, resp, e.getMessage(), HttpServletResponse.SC_OK);
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Error inesperado", e);
            manejarError(req, resp, MSG_GENERICO, HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    protected void volverEnCasoDeError(HttpServletRequest req, String ruta) {
        req.setAttribute(RETORNO, ruta);
    }

    protected void mostrar(HttpServletRequest req, HttpServletResponse resp, String vista)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/vistas/" + vista + ".jsp").forward(req, resp);
    }

    protected void redirigir(HttpServletRequest req, HttpServletResponse resp, String ruta)
            throws IOException {
        resp.sendRedirect(req.getContextPath() + ruta);
    }
    
    protected void avisar(HttpServletRequest req, String tipo, String mensaje) {
        req.getSession().setAttribute("tipo", tipo);
        req.getSession().setAttribute("mensaje", mensaje);
    }

    private void manejarError(HttpServletRequest req, HttpServletResponse resp, String mensaje, int estado)
            throws ServletException, IOException {
        if ("POST".equals(req.getMethod())) {
            avisar(req, "error", mensaje);
            Object retorno = req.getAttribute(RETORNO);
            redirigir(req, resp, retorno != null ? retorno.toString() : "/paises");
        } else {
            resp.setStatus(estado);
            req.setAttribute("mensajeError", mensaje);
            mostrar(req, resp, "error");
        }
    }
}
