package registroclase;

import conection.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PerfilDAO {

    private String ultimoError = "";

    public String getUltimoError() {
        return ultimoError;
    }

    public PerfilUsuario cargarPerfil(String username, String rol) {
        ultimoError = "";
        Database.inicializarUsuarios();

        /*
         * Codigo anterior:
         * el perfil mezclaba usuarios + estudiantes + fotos_perfil.
         * Ahora todo sale de base_estudiantes.usuarios.
         */
        String sql = "SELECT idUsuarios, username, rol, activo, nombre, apellidos, correo, titulo, "
                + "dni, direccion, edad, fecha_nacimiento, ciudad, pais, telefono, fotoperfil "
                + "FROM base_estudiantes.usuarios WHERE username=?";

        try (Connection con = Database.conectar();
                PreparedStatement ps = con != null ? con.prepareStatement(sql) : null) {
            if (ps == null) {
                return null;
            }
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new PerfilUsuario(
                            rs.getInt("idUsuarios"),
                            rs.getString("username"),
                            Database.nombreRol(rs.getString("rol")),
                            rs.getString("nombre"),
                            rs.getString("apellidos"),
                            rs.getString("correo"),
                            rs.getString("titulo"),
                            Database.activoComoBoolean(rs.getString("activo")) ? "Si" : "No",
                            rs.getString("dni"),
                            rs.getString("direccion"),
                            rs.getString("edad"),
                            rs.getString("fecha_nacimiento"),
                            rs.getString("ciudad"),
                            rs.getString("pais"),
                            rs.getString("telefono"),
                            rs.getBytes("fotoperfil"));
                }
            }
        } catch (SQLException e) {
            ultimoError = e.getMessage();
            System.out.println("Error al cargar perfil: " + ultimoError);
        }
        return null;
    }

    public boolean actualizarPerfil(String usernameActual, String rol, String nombre,
            String apellidos, String correo, String titulo, String dni, String direccion,
            String edad, String fechaNacimiento, String ciudad, String pais, String telefono,
            byte[] foto) {
        ultimoError = "";
        Database.inicializarUsuarios();

        String sql = "UPDATE base_estudiantes.usuarios "
                + "SET nombre=?, apellidos=?, correo=?, titulo=?, dni=?, direccion=?, edad=?, "
                + "fecha_nacimiento=?, ciudad=?, pais=?, telefono=?, fotoperfil=? "
                + "WHERE username=?";

        try (Connection con = Database.conectar();
                PreparedStatement ps = con != null ? con.prepareStatement(sql) : null) {
            if (ps == null) {
                ultimoError = "No hay conexion con la base de datos.";
                return false;
            }
            int i = 1;
            ps.setString(i++, nombre);
            ps.setString(i++, apellidos);
            ps.setString(i++, correo);
            ps.setString(i++, titulo);
            ps.setString(i++, dni);
            ps.setString(i++, direccion);
            ps.setString(i++, edad);
            ps.setString(i++, fechaNacimiento);
            ps.setString(i++, ciudad);
            ps.setString(i++, pais);
            ps.setString(i++, telefono);
            ps.setBytes(i++, foto);
            ps.setString(i, usernameActual);
            boolean actualizado = ps.executeUpdate() > 0;
            if (!actualizado) {
                ultimoError = "No se encontro el usuario '" + usernameActual + "' para actualizar.";
            }
            return actualizado;
        } catch (SQLException e) {
            ultimoError = e.getMessage();
            System.out.println("Error al actualizar perfil: " + ultimoError);
            return false;
        }
    }
}
