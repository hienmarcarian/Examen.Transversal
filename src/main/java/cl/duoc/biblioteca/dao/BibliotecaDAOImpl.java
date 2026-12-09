package cl.duoc.biblioteca.dao;

import cl.duoc.biblioteca.conexion.ConexionBD;
import cl.duoc.biblioteca.model.Libro;
import cl.duoc.biblioteca.model.MaterialBibliografico;
import cl.duoc.biblioteca.model.Revista;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

    // Implementación JDBC del patrón DAO para Oracle Database
    public class BibliotecaDAOImpl implements BibliotecaDAO {

        @Override
        public void insertar(MaterialBibliografico material) throws SQLException {
            Connection conn = null;
            PreparedStatement ps = null;
            String sql = "INSERT INTO MATERIAL_BIBLIOGRAFICO (CODIGO, TITULO, TIPO, RESULTADO) VALUES (?, ?, ?, ?)";
            // Aqui yo llamo a mi sql con los datos de la tabla

            try {
                conn = ConexionBD.getConnection();
                ps = conn.prepareStatement(sql);

                ps.setString(1, material.getCodigo());
                ps.setString(2, material.getTitulo());

                // aqui obtengo el nombre de la subclase ("Libro" o "Revista")
                String tipo = material.getClass().getSimpleName();
                ps.setString(3, tipo);

                if ("Libro".equals(tipo)) {
                    Libro libro = (Libro) material;
                    ps.setString(4, libro.getPaginas() + " páginas");
                } else {
                    Revista revista = (Revista) material;
                    ps.setString(4, "Edición " + revista.getNumeroEdicion());
                }

                ps.executeUpdate();
            } finally {
                // este es el cierre de recursos en orden inverso
                if (ps != null) {
                    ps.close();
                }
                if (conn != null) {
                    conn.close();
                }
            }
        }

        @Override
        public void actualizar(MaterialBibliografico material) throws SQLException {
            Connection conn = null;
            PreparedStatement ps = null;
            String sql = "UPDATE MATERIAL_BIBLIOGRAFICO SET TITULO = ?, TIPO = ?, RESULTADO = ? WHERE CODIGO = ?";
            // aqui es extraccion de datos String de las columnas de la tabla sql

            try {
                conn = ConexionBD.getConnection();
                ps = conn.prepareStatement(sql);

                ps.setString(1, material.getTitulo());

                String tipo = material.getClass().getSimpleName();
                ps.setString(2, tipo);

                if ("Libro".equals(tipo)) {
                    Libro libro = (Libro) material;
                    ps.setString(3, libro.getPaginas() + " páginas");
                } else {
                    Revista revista = (Revista) material;
                    ps.setString(3, "Edición " + revista.getNumeroEdicion());
                }

                ps.setString(4, material.getCodigo());
                ps.executeUpdate();
            } finally {
                if (ps != null) {
                    ps.close();
                }
                if (conn != null) {
                    conn.close();
                }
            }
        }

        @Override
        public void eliminar(String codigo) throws SQLException {
            Connection conn = null;
            PreparedStatement ps = null;
            String sql = "DELETE FROM MATERIAL_BIBLIOGRAFICO WHERE CODIGO = ?";

            try {
                conn = ConexionBD.getConnection();
                ps = conn.prepareStatement(sql);

                ps.setString(1, codigo);
                ps.executeUpdate();
            } finally {
                if (ps != null) {
                    ps.close();
                }
                if (conn != null) {
                    conn.close();
                }
            }
        }

        @Override
        public List<MaterialBibliografico> listarTodos() throws SQLException {
            List<MaterialBibliografico> lista = new ArrayList<>();
            Connection conn = null;
            PreparedStatement ps = null;
            ResultSet rs = null;
            String sql = "SELECT ID, CODIGO, TITULO, TIPO, RESULTADO FROM MATERIAL_BIBLIOGRAFICO ORDER BY ID ASC";

            try {
                conn = ConexionBD.getConnection();  // aqui abre la conexion a sql
                ps = conn.prepareStatement(sql);  // aqui es prepara la consulta sql
                rs = ps.executeQuery();  // aqui con el SELECT(sql) guarda las filas obtenidas en el resultado.


                while (rs.next()) {
                    lista.add(mapearMaterial(rs));
                }
            } finally {
                if (rs != null) {
                    rs.close();
                }
                if (ps != null) {
                    ps.close();
                }
                if (conn != null) {
                    conn.close();
                }
            }
            return lista;
        }

        @Override
        public List<MaterialBibliografico> buscar(String filtro) throws SQLException {
            List<MaterialBibliografico> lista = new ArrayList<>();
            Connection conn = null;
            PreparedStatement ps = null;
            ResultSet rs = null;
            String sql = "SELECT ID, CODIGO, TITULO, TIPO, RESULTADO FROM MATERIAL_BIBLIOGRAFICO " +
                    "WHERE LOWER(CODIGO) LIKE ? OR LOWER(TITULO) LIKE ? ORDER BY ID ASC";

            try {
                conn = ConexionBD.getConnection();
                ps = conn.prepareStatement(sql);

                String patron = "%" + filtro.trim().toLowerCase() + "%";
                ps.setString(1, patron);
                ps.setString(2, patron);
                rs = ps.executeQuery();

                while (rs.next()) {
                    lista.add(mapearMaterial(rs));
                }
            } finally {
                if (rs != null) {
                    rs.close();
                }
                if (ps != null) {
                    ps.close();
                }
                if (conn != null) {
                    conn.close();
                }
            }
            return lista;
        }

        @Override
        public boolean existeCodigo(String codigo) throws SQLException {
            Connection conn = null;
            PreparedStatement ps = null;
            ResultSet rs = null;
            String sql = "SELECT COUNT(*) FROM MATERIAL_BIBLIOGRAFICO WHERE LOWER(CODIGO) = LOWER(?)";

            try {
                conn = ConexionBD.getConnection();
                ps = conn.prepareStatement(sql);

                ps.setString(1, codigo.trim());
                rs = ps.executeQuery();

                if (rs.next()) {
                    return rs.getInt(1) > 0;  // se decide el resultado real (true o false)
                }
            } finally {
                if (rs != null) {
                    rs.close();
                }
                if (ps != null) {
                    ps.close();
                }
                if (conn != null) {
                    conn.close();
                }
            }
            return false; // Solo llega aquí si el resultado viene completamente vacío.
        }

        // Se Reconstruye un objeto Libro o Revista a partir de una fila de Oracle
        private MaterialBibliografico mapearMaterial(ResultSet rs) throws SQLException {
            long id = rs.getLong("ID");
            String codigo = rs.getString("CODIGO");
            String titulo = rs.getString("TITULO");
            String tipo = rs.getString("TIPO");
            String resultado = rs.getString("RESULTADO");

            // Extrae solo los dígitos numéricos desde RESULTADO (ej: "120 páginas" -> 120)
            int valorNumerico = Integer.parseInt(resultado.replaceAll("[^0-9]", ""));

            if ("Libro".equalsIgnoreCase(tipo)) {
                return new Libro(id, codigo, titulo, valorNumerico);
            } else {
                return new Revista(id, codigo, titulo, valorNumerico);
            }
        }
    }







