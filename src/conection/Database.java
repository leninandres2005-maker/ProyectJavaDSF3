package conection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {

    private static final String URL = "jdbc:mysql://localhost:3306/base_estudiantes";
    private static final String USUARIO = "root";
    private static final String CONTRASENA = "";

    public static Connection conectar() {
        Connection conexion = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conexion = DriverManager.getConnection(URL, USUARIO, CONTRASENA);
            System.out.println("Conexion exitosa!");
        } catch (ClassNotFoundException e) {
            System.out.println("Driver no encontrado: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Error al conectar: " + e.getMessage());
        }
        return conexion;
    }

    public static void inicializarUsuarios() {
        try (Connection con = conectar()) {
            if (con == null) {
                return;
            }
            crearTablaUsuarios(con);
            migrarTablaUsuariosLegacy(con);
            asegurarColumnasUsuarios(con);
            crearTablaMaterias(con);
            crearTablaAsistencias(con);
            crearTablaMateriaNotas(con);
            crearUsuariosBase(con);
        } catch (SQLException e) {
            System.out.println("Error al inicializar usuarios: " + e.getMessage());
        }
    }

    private static void crearTablaUsuarios(Connection con) throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS base_estudiantes.usuarios ("
                + "idUsuarios INT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
                + "username VARCHAR(150) NOT NULL,"
                + "contra VARCHAR(120) NOT NULL,"
                + "rol VARCHAR(45) NOT NULL,"
                + "activo VARCHAR(10) NOT NULL DEFAULT 'si',"
                + "nombre VARCHAR(120) NULL,"
                + "apellidos VARCHAR(120) NULL,"
                + "correo VARCHAR(150) NULL,"
                + "titulo VARCHAR(150) NULL,"
                + "dni VARCHAR(30) NOT NULL DEFAULT '',"
                + "fotoperfil LONGBLOB NULL,"
                + "direccion VARCHAR(120) NOT NULL DEFAULT '',"
                + "telefono VARCHAR(30) NOT NULL DEFAULT '',"
                + "edad VARCHAR(10) NOT NULL DEFAULT '',"
                + "fecha_nacimiento VARCHAR(45) NOT NULL DEFAULT '',"
                + "ciudad VARCHAR(60) NOT NULL DEFAULT '',"
                + "pais VARCHAR(60) NOT NULL DEFAULT '',"
                + "UNIQUE KEY uk_usuarios_username (username)"
                + ")";
        try (Statement st = con.createStatement()) {
            st.execute(sql);
        }
    }

    private static void asegurarColumnasUsuarios(Connection con) throws SQLException {
        asegurarColumna(con, "username", "VARCHAR(150) NOT NULL");
        asegurarColumna(con, "contra", "VARCHAR(120) NOT NULL");
        asegurarColumna(con, "rol", "VARCHAR(45) NOT NULL");
        asegurarColumna(con, "activo", "VARCHAR(10) NOT NULL DEFAULT 'si'");
        asegurarColumna(con, "nombre", "VARCHAR(120) NULL");
        asegurarColumna(con, "apellidos", "VARCHAR(120) NULL");
        asegurarColumna(con, "correo", "VARCHAR(150) NULL");
        asegurarColumna(con, "titulo", "VARCHAR(150) NULL");
        asegurarColumna(con, "dni", "VARCHAR(30) NOT NULL DEFAULT ''");
        asegurarColumna(con, "fotoperfil", "LONGBLOB NULL");
        asegurarColumna(con, "direccion", "VARCHAR(120) NOT NULL DEFAULT ''");
        asegurarColumna(con, "telefono", "VARCHAR(30) NOT NULL DEFAULT ''");
        asegurarColumna(con, "edad", "VARCHAR(10) NOT NULL DEFAULT ''");
        asegurarColumna(con, "fecha_nacimiento", "VARCHAR(45) NOT NULL DEFAULT ''");
        asegurarColumna(con, "ciudad", "VARCHAR(60) NOT NULL DEFAULT ''");
        asegurarColumna(con, "pais", "VARCHAR(60) NOT NULL DEFAULT ''");
        asegurarFotoPerfilNullable(con);
        asegurarIdUsuarios(con);
        agregarIndiceSiNoExiste(con, "uk_usuarios_username", "username");
    }

    private static void migrarTablaUsuariosLegacy(Connection con) throws SQLException {
        renombrarColumnaSiExiste(con, "id_usuario", "idUsuarios", "INT NOT NULL AUTO_INCREMENT");
        renombrarColumnaSiExiste(con, "contrasena", "contra", "VARCHAR(120) NOT NULL");

        modificarColumnaSiExiste(con, "username", "VARCHAR(150) NOT NULL");
        modificarColumnaSiExiste(con, "contra", "VARCHAR(120) NOT NULL");
        modificarColumnaSiExiste(con, "rol", "VARCHAR(45) NOT NULL");
        modificarColumnaSiExiste(con, "activo", "VARCHAR(10) NOT NULL DEFAULT 'si'");
        normalizarColumnaActivo(con);
        modificarColumnaSiExiste(con, "nombre", "VARCHAR(120) NULL");
        modificarColumnaSiExiste(con, "apellidos", "VARCHAR(120) NULL");
        modificarColumnaSiExiste(con, "correo", "VARCHAR(150) NULL");
        modificarColumnaSiExiste(con, "titulo", "VARCHAR(150) NULL");
        modificarColumnaSiExiste(con, "dni", "VARCHAR(30) NOT NULL DEFAULT ''");
        modificarColumnaSiExiste(con, "fotoperfil", "LONGBLOB NULL");
        modificarColumnaSiExiste(con, "direccion", "VARCHAR(120) NOT NULL DEFAULT ''");
        modificarColumnaSiExiste(con, "telefono", "VARCHAR(30) NOT NULL DEFAULT ''");
        modificarColumnaSiExiste(con, "edad", "VARCHAR(10) NOT NULL DEFAULT ''");
        ajustarColumnaFechaNacimiento(con);
        modificarColumnaSiExiste(con, "ciudad", "VARCHAR(60) NOT NULL DEFAULT ''");
        modificarColumnaSiExiste(con, "pais", "VARCHAR(60) NOT NULL DEFAULT ''");
    }

    private static void asegurarIdUsuarios(Connection con) throws SQLException {
        if (existeColumna(con, "idUsuarios")) {
            return;
        }
        if (existeColumna(con, "id_usuario")) {
            renombrarColumnaSiExiste(con, "id_usuario", "idUsuarios", "INT NOT NULL AUTO_INCREMENT");
            return;
        }
        try (Statement st = con.createStatement()) {
            st.execute("ALTER TABLE base_estudiantes.usuarios "
                    + "ADD COLUMN idUsuarios INT NOT NULL AUTO_INCREMENT PRIMARY KEY FIRST");
        }
    }

    private static void asegurarColumna(Connection con, String columna, String definicion) throws SQLException {
        try {
            if (existeColumna(con, columna)) {
                return;
            }
            try (Statement st = con.createStatement()) {
                st.execute("ALTER TABLE base_estudiantes.usuarios ADD COLUMN " + columna + " " + definicion);
            }
        } catch (SQLException e) {
            System.out.println("No se pudo asegurar la columna " + columna + ": " + e.getMessage());
        }
    }

    private static void renombrarColumnaSiExiste(Connection con, String origen, String destino, String definicion) throws SQLException {
        if (!existeColumna(con, origen) || existeColumna(con, destino)) {
            return;
        }
        try (Statement st = con.createStatement()) {
            st.execute("ALTER TABLE base_estudiantes.usuarios CHANGE COLUMN "
                    + origen + " " + destino + " " + definicion);
        } catch (SQLException e) {
            System.out.println("No se pudo renombrar la columna " + origen + ": " + e.getMessage());
        }
    }

    private static boolean modificarColumnaSiExiste(Connection con, String columna, String definicion) throws SQLException {
        if (!existeColumna(con, columna)) {
            return false;
        }
        try (Statement st = con.createStatement()) {
            st.execute("ALTER TABLE base_estudiantes.usuarios MODIFY COLUMN " + columna + " " + definicion);
            return true;
        } catch (SQLException e) {
            System.out.println("No se pudo ajustar la columna " + columna + ": " + e.getMessage());
            return false;
        }
    }

    private static void ajustarColumnaFechaNacimiento(Connection con) throws SQLException {
        if (!existeColumna(con, "fecha_nacimiento")) {
            return;
        }
        boolean ajustada = modificarColumnaSiExiste(con, "fecha_nacimiento", "VARCHAR(45) NULL DEFAULT ''");
        if (!ajustada) {
            return;
        }
        try (Statement st = con.createStatement()) {
            st.executeUpdate("UPDATE base_estudiantes.usuarios "
                    + "SET fecha_nacimiento='' "
                    + "WHERE fecha_nacimiento IS NULL "
                    + "OR TRIM(fecha_nacimiento) IN ('0', '000', '0000-00-00', '0000-00-00 00:00:00')");
        } catch (SQLException e) {
            System.out.println("No se pudo normalizar fecha_nacimiento: " + e.getMessage());
        }
        modificarColumnaSiExiste(con, "fecha_nacimiento", "VARCHAR(45) NOT NULL DEFAULT ''");
    }

    private static boolean existeColumna(Connection con, String columna) throws SQLException {
        String sql = "SELECT COUNT(*) FROM information_schema.COLUMNS "
                + "WHERE TABLE_SCHEMA='base_estudiantes' AND TABLE_NAME='usuarios' AND COLUMN_NAME=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, columna);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public static boolean existeColumnaUsuarios(String columna) {
        try (Connection con = conectar()) {
            if (con == null) {
                return false;
            }
            return existeColumna(con, columna);
        } catch (SQLException e) {
            System.out.println("No se pudo verificar la columna " + columna + ": " + e.getMessage());
            return false;
        }
    }

    private static void agregarIndiceSiNoExiste(Connection con, String indice, String columna) throws SQLException {
        String sql = "SELECT COUNT(*) FROM information_schema.STATISTICS "
                + "WHERE TABLE_SCHEMA='base_estudiantes' AND TABLE_NAME='usuarios' AND INDEX_NAME=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, indice);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return;
                }
            }
        }
        try (Statement st = con.createStatement()) {
            st.execute("ALTER TABLE base_estudiantes.usuarios ADD UNIQUE " + indice + " (" + columna + ")");
        } catch (SQLException e) {
            System.out.println("No se pudo crear indice de usuarios: " + e.getMessage());
        }
    }

    private static void asegurarFotoPerfilNullable(Connection con) throws SQLException {
        String sql = "SELECT IS_NULLABLE FROM information_schema.COLUMNS "
                + "WHERE TABLE_SCHEMA='base_estudiantes' AND TABLE_NAME='usuarios' AND COLUMN_NAME='fotoperfil'";
        try (PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) {
                return;
            }
            if ("YES".equalsIgnoreCase(rs.getString("IS_NULLABLE"))) {
                return;
            }
        }

        try (Statement st = con.createStatement()) {
            st.execute("ALTER TABLE base_estudiantes.usuarios MODIFY COLUMN fotoperfil LONGBLOB NULL");
        } catch (SQLException e) {
            System.out.println("No se pudo ajustar fotoperfil para permitir NULL: " + e.getMessage());
        }
    }

    private static void normalizarColumnaActivo(Connection con) {
        if (!tieneColumnaUsuarios(con, "activo")) {
            return;
        }
        String sql = "UPDATE base_estudiantes.usuarios "
                + "SET activo = CASE "
                + "WHEN activo IS NULL OR TRIM(activo) IN ('', '0', 'false', 'FALSE', 'no', 'NO') THEN 'no' "
                + "ELSE 'si' END";
        try (Statement st = con.createStatement()) {
            st.executeUpdate(sql);
        } catch (SQLException e) {
            System.out.println("No se pudo normalizar el estado activo: " + e.getMessage());
        }
    }

    private static boolean tieneColumnaUsuarios(Connection con, String columna) {
        try {
            return existeColumna(con, columna);
        } catch (SQLException e) {
            return false;
        }
    }

    private static void crearUsuariosBase(Connection con) throws SQLException {
        crearUsuarioBase(con, "admin", "1234", "admin", "admin", "admin", "admin",
                "s/n", "000", "admin", "00", "2000-01-01", "ed", "ed");
        crearUsuarioBase(con, "docente", "12345", "docente", "docente", "docente", "docente",
                "s/n", "000", "docente", "000", "2000-01-01", "guayaqu", "ec");
    }

    private static void crearTablaMaterias(Connection con) throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS base_estudiantes.materias ("
                + "Id_materias INT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
                + "Carrera VARCHAR(120) NOT NULL,"
                + "Materias VARCHAR(150) NOT NULL,"
                + "Codigo VARCHAR(50) NULL,"
                + "Modalidad VARCHAR(50) NULL,"
                + "Docente VARCHAR(120) NULL"
                + ")";
        try (Statement st = con.createStatement()) {
            st.execute(sql);
        }
    }

    private static void crearTablaAsistencias(Connection con) throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS base_estudiantes.asistencias ("
                + "idAsistencias INT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
                + "estado VARCHAR(45) NOT NULL,"
                + "nombre_clase VARCHAR(150) NOT NULL,"
                + "orden VARCHAR(45) NOT NULL,"
                + "fecha VARCHAR(45) NOT NULL,"
                + "hora VARCHAR(45) NOT NULL,"
                + "contenido VARCHAR(255) NOT NULL,"
                + "Asistenciascol VARCHAR(120) NOT NULL"
                + ")";
        try (Statement st = con.createStatement()) {
            st.execute(sql);
        }
    }

    private static void crearTablaMateriaNotas(Connection con) throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS base_estudiantes.materia_notas ("
                + "idmateria_notas INT NOT NULL,"
                + "materia VARCHAR(100) NOT NULL,"
                + "docente VARCHAR(100) NOT NULL,"
                + "id_notas INT NOT NULL,"
                + "nota1 DECIMAL(5,2) NULL DEFAULT 0,"
                + "nota2 DECIMAL(5,2) NULL DEFAULT 0,"
                + "nota3 DECIMAL(5,2) NULL DEFAULT 0,"
                + "sumtotal DECIMAL(5,2) NULL DEFAULT 0,"
                + "promedio DECIMAL(5,2) NULL DEFAULT 0,"
                + "status VARCHAR(45) NULL,"
                + "supletorio DECIMAL(5,2) NULL DEFAULT 0,"
                + "PRIMARY KEY (idmateria_notas, id_notas)"
                + ")";
        try (Statement st = con.createStatement()) {
            st.execute(sql);
        }
    }

    private static void crearUsuarioBase(Connection con, String username, String contra, String rol,
            String nombre, String apellidos, String correo, String titulo, String dni,
            String direccion, String edad, String fechaNacimiento, String ciudad, String pais) throws SQLException {
        if (existeUsuario(con, username)) {
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE base_estudiantes.usuarios "
                    + "SET contra=?, rol=?, activo='si', nombre=?, apellidos=?, correo=?, titulo=?, "
                    + "dni=?, direccion=?, edad=?, fecha_nacimiento=?, ciudad=?, pais=? "
                    + "WHERE username=?")) {
                ps.setString(1, contra);
                ps.setString(2, normalizarRol(rol));
                ps.setString(3, nombre);
                ps.setString(4, apellidos);
                ps.setString(5, correo);
                ps.setString(6, titulo);
                ps.setString(7, dni);
                ps.setString(8, direccion);
                ps.setString(9, edad);
                ps.setString(10, fechaNacimiento);
                ps.setString(11, ciudad);
                ps.setString(12, pais);
                ps.setString(13, username);
                ps.executeUpdate();
            }
            return;
        }

        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO base_estudiantes.usuarios "
                + "(username, contra, rol, activo, nombre, apellidos, correo, titulo, dni, direccion, edad, fecha_nacimiento, ciudad, pais) "
                + "VALUES (?, ?, ?, 'si', ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            ps.setString(1, username);
            ps.setString(2, contra);
            ps.setString(3, normalizarRol(rol));
            ps.setString(4, nombre);
            ps.setString(5, apellidos);
            ps.setString(6, correo);
            ps.setString(7, titulo);
            ps.setString(8, dni);
            ps.setString(9, direccion);
            ps.setString(10, edad);
            ps.setString(11, fechaNacimiento);
            ps.setString(12, ciudad);
            ps.setString(13, pais);
            ps.executeUpdate();
        }
    }

    private static boolean existeUsuario(Connection con, String username) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT username FROM base_estudiantes.usuarios WHERE username=?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public static String normalizarRol(String rol) {
        if (rol == null) {
            return "";
        }
        String limpio = rol.trim().toLowerCase();
        return switch (limpio) {
            case "administrador" -> "admin";
            case "docente" -> "docente";
            case "estudiante" -> "estudiante";
            default -> limpio;
        };
    }

    public static String nombreRol(String rol) {
        return switch (normalizarRol(rol)) {
            case "admin" -> "Administrador";
            case "docente" -> "Docente";
            case "estudiante" -> "Estudiante";
            default -> rol == null ? "" : rol.trim();
        };
    }

    public static boolean activoComoBoolean(String activo) {
        return activo != null && activo.trim().equalsIgnoreCase("si");
    }

    public static String activoComoTexto(boolean activo) {
        return activo ? "si" : "no";
    }

    public static boolean esAdministrador(String rol) {
        return "admin".equals(normalizarRol(rol));
    }
}
