package cl.duoc.biblioteca.conexion;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;



    public class ConexionBD {

        // Informacion de el puerto/servicio de mi Oracle Sql para que se conecte con Java
        private static final String URL = "jdbc:oracle:thin:@localhost:1521/xe";
        private static final String USUARIO = "curso";
        private static final String CLAVE = "12345";


        private ConexionBD() {
            // Constructor privado para evitar instanciación innecesaria
        }

        public static Connection getConnection() throws SQLException {
            return DriverManager.getConnection(URL, USUARIO, CLAVE);
        }

        public static void main(String[] args) {
            // try-with-resources: abre la conexión y la cierra sola al terminar
            try (Connection conn = getConnection()) {
                if (conn != null && !conn.isClosed()) {
                    System.out.println("¡Conexión exitosa a Oracle SQL Developer!");
                }
            } catch (SQLException e) {
                System.err.println("Error al conectar con Oracle: " + e.getMessage());
            }
        }
    }




