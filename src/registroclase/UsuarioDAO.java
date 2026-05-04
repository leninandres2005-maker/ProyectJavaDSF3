package registroclase;

import conection.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UsuarioDAO {

    public static UsuarioSistema validar(String username, String contrasena, String rol) {
        Database.inicializarUsuarios();

        /*
         * Codigo anterior:
         * String sql = "SELECT username, rol FROM base_estudiantes.usuarios "
         *      + "WHERE username=? AND contrasena=? AND rol=? AND activo=1";
         */
        String sql = "SELECT username, rol FROM base_estudiantes.usuarios "
                + "WHERE username=? AND contra=? "
                + "AND LOWER(rol)=LOWER(?) "
                + "AND LOWER(COALESCE(activo, 'si'))='si'";

        try (Connection con = Database.conectar();
                PreparedStatement ps = con != null ? con.prepareStatement(sql) : null) {
            if (con == null || ps == null) {
                return null;
            }
            ps.setString(1, username);
            ps.setString(2, contrasena);
            ps.setString(3, Database.normalizarRol(rol));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new UsuarioSistema(
                            rs.getString("username"),
                            Database.nombreRol(rs.getString("rol")));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al validar usuario: " + e.getMessage());
        }
        return null;
    }
}
