package ec.edu.monster.modelo;

import ec.edu.monster.excepciones.ExcepcionMonster;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class PaisDAO {

    private static final int ERROR_DUPLICADO = 1062;

    private static final String COLUMNAS = "id, nombre, capital, region, poblacion, moneda";
    private static final String SQL_INSERTAR =
            "INSERT INTO pais(nombre, capital, region, poblacion, moneda) VALUES(?,?,?,?,?)";
    private static final String SQL_IMPORTAR = SQL_INSERTAR + " AS nuevo"
            + " ON DUPLICATE KEY UPDATE capital = nuevo.capital, region = nuevo.region,"
            + " poblacion = nuevo.poblacion, moneda = nuevo.moneda";
    private static final String SQL_ACTUALIZAR =
            "UPDATE pais SET nombre = ?, capital = ?, region = ?, poblacion = ?, moneda = ? WHERE id = ?";
    private static final String SQL_ELIMINAR = "DELETE FROM pais WHERE id = ?";
    private static final String SQL_POR_ID = "SELECT " + COLUMNAS + " FROM pais WHERE id = ?";
    private static final String SQL_LISTAR = "SELECT " + COLUMNAS + " FROM pais";
    private static final String SQL_POR_REGION =
            "SELECT region, COUNT(*) AS total FROM pais GROUP BY region ORDER BY total DESC, region";
    private static final String SQL_MAS_POBLADO =
            "SELECT " + COLUMNAS + " FROM pais ORDER BY poblacion DESC, nombre LIMIT 1";

    private final Conexion conexion;

    public PaisDAO(Conexion conexion) {
        this.conexion = conexion;
    }

    public void guardar(Pais pais) {
        try (Connection con = conexion.conectar();
                PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            asignar(ps, pais);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw traducir(e, "No se pudo guardar el país");
        }
    }

    public void actualizar(Pais pais) {
        try (Connection con = conexion.conectar();
                PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            asignar(ps, pais);
            ps.setInt(6, pais.getId());
            if (ps.executeUpdate() == 0) {
                throw new ExcepcionMonster("El país no existe");
            }
        } catch (SQLException e) {
            throw traducir(e, "No se pudo actualizar el país");
        }
    }

    public void eliminar(int id) {
        try (Connection con = conexion.conectar();
                PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new ExcepcionMonster("El país no existe");
            }
        } catch (SQLException e) {
            throw traducir(e, "No se pudo eliminar el país");
        }
    }

    public Optional<Pais> buscarPorId(int id) {
        try (Connection con = conexion.conectar();
                PreparedStatement ps = con.prepareStatement(SQL_POR_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw traducir(e, "No se pudo consultar el país");
        }
    }

    public List<Pais> listar(String region, String texto) {
        StringBuilder sql = new StringBuilder(SQL_LISTAR);
        List<String> parametros = new ArrayList<>();
        String separador = " WHERE ";
        if (region != null && !region.isBlank()) {
            sql.append(separador).append("region = ?");
            parametros.add(region.trim());
            separador = " AND ";
        }
        if (texto != null && !texto.isBlank()) {
            sql.append(separador).append("nombre LIKE ?");
            parametros.add("%" + escaparLike(texto.trim()) + "%");
        }
        sql.append(" ORDER BY nombre");

        try (Connection con = conexion.conectar();
                PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < parametros.size(); i++) {
                ps.setString(i + 1, parametros.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Pais> paises = new ArrayList<>();
                while (rs.next()) {
                    paises.add(mapear(rs));
                }
                return paises;
            }
        } catch (SQLException e) {
            throw traducir(e, "No se pudo consultar los países");
        }
    }

    public int importar(List<Pais> paises) {
        try (Connection con = conexion.conectar()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(SQL_IMPORTAR)) {
                for (Pais pais : paises) {
                    asignar(ps, pais);
                    ps.addBatch();
                }
                ps.executeBatch();
                con.commit();
                return paises.size();
            } catch (SQLException | RuntimeException e) {
                revertir(con);
                throw e;
            }
        } catch (SQLException e) {
            throw traducir(e, "No se pudieron importar los países");
        }
    }
    
    public Map<String, Integer> contarPorRegion() {
        try (Connection con = conexion.conectar();
                PreparedStatement ps = con.prepareStatement(SQL_POR_REGION);
                ResultSet rs = ps.executeQuery()) {
            Map<String, Integer> conteo = new LinkedHashMap<>();
            while (rs.next()) {
                conteo.put(rs.getString("region"), rs.getInt("total"));
            }
            return conteo;
        } catch (SQLException e) {
            throw traducir(e, "No se pudo calcular el reporte");
        }
    }

    public Optional<Pais> masPoblado() {
        try (Connection con = conexion.conectar();
                PreparedStatement ps = con.prepareStatement(SQL_MAS_POBLADO);
                ResultSet rs = ps.executeQuery()) {
            return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
        } catch (SQLException e) {
            throw traducir(e, "No se pudo calcular el reporte");
        }
    }

    private void asignar(PreparedStatement ps, Pais pais) throws SQLException {
        ps.setString(1, pais.getNombre());
        ps.setString(2, pais.getCapital());
        ps.setString(3, pais.getRegion());
        ps.setLong(4, pais.getPoblacion());
        ps.setString(5, pais.getMoneda());
    }

    private Pais mapear(ResultSet rs) throws SQLException {
        Pais pais = new Pais();
        pais.setId(rs.getInt("id"));
        pais.setNombre(rs.getString("nombre"));
        pais.setCapital(rs.getString("capital"));
        pais.setRegion(rs.getString("region"));
        pais.setPoblacion(rs.getLong("poblacion"));
        pais.setMoneda(rs.getString("moneda"));
        return pais;
    }

    private String escaparLike(String texto) {
        return texto.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    private void revertir(Connection con) {
        try {
            con.rollback();
        } catch (SQLException e) {
            // Si la reversión falla se deja continuar la excepción original
        }
    }

    private ExcepcionMonster traducir(SQLException e, String mensaje) {
        if (e.getErrorCode() == ERROR_DUPLICADO) {
            return new ExcepcionMonster("Ya existe un país con ese nombre", e);
        }
        return new ExcepcionMonster(mensaje, e);
    }
}
