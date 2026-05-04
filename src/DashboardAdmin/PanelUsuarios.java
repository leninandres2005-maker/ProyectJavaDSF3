package DashboardAdmin;

import conection.Database;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

public class PanelUsuarios extends JPanel {

    private final JTable tablaUsuarios = new JTable();
    private final JTextField usuario = new JTextField();
    private final JTextField contrasena = new JTextField();
    private final JTextField nombre = new JTextField();
    private final JTextField apellidos = new JTextField();
    private final JTextField correo = new JTextField();
    private final JTextField titulo = new JTextField();
    private final JTextField dni = new JTextField();
    private final JTextField direccion = new JTextField();
    private final JTextField edad = new JTextField();
    private final JTextField fechaNacimiento = new JTextField();
    private final JTextField ciudad = new JTextField();
    private final JTextField pais = new JTextField();
    private final JTextField telefono = new JTextField();
    private final JComboBox<String> rol = new JComboBox<>(new String[]{"Administrador", "Docente", "Estudiante"});
    private final JComboBox<String> estudiante = new JComboBox<>();
    private final JCheckBox activo = new JCheckBox("Activo", true);
    private final Map<String, String> estudiantes = new LinkedHashMap<>();
    private String usuarioSeleccionado;

    public PanelUsuarios() {
        Database.inicializarUsuarios();
        construirVista();
        cargarEstudiantes();
        cargarTabla();
    }

    private void construirVista() {
        setLayout(new BorderLayout(6, 6));
        setBackground(new Color(204, 255, 255));
        setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        JPanel formulario = new JPanel(new GridLayout(16, 2, 8, 6));
        formulario.setBackground(new Color(204, 255, 255));
        formulario.add(new JLabel("Usuario:"));
        formulario.add(usuario);
        formulario.add(new JLabel("Contrasena:"));
        formulario.add(contrasena);
        formulario.add(new JLabel("Nombre:"));
        formulario.add(nombre);
        formulario.add(new JLabel("Apellidos:"));
        formulario.add(apellidos);
        formulario.add(new JLabel("Correo:"));
        formulario.add(correo);
        formulario.add(new JLabel("Titulo:"));
        formulario.add(titulo);
        formulario.add(new JLabel("DNI:"));
        formulario.add(dni);
        formulario.add(new JLabel("Direccion:"));
        formulario.add(direccion);
        formulario.add(new JLabel("Edad:"));
        formulario.add(edad);
        formulario.add(new JLabel("Fecha nacimiento:"));
        formulario.add(fechaNacimiento);
        formulario.add(new JLabel("Ciudad:"));
        formulario.add(ciudad);
        formulario.add(new JLabel("Pais:"));
        formulario.add(pais);
        formulario.add(new JLabel("Telefono:"));
        formulario.add(telefono);
        formulario.add(new JLabel("Rol:"));
        formulario.add(rol);
        formulario.add(new JLabel("Plantilla estudiante:"));
        formulario.add(estudiante);
        formulario.add(new JLabel("Estado:"));
        formulario.add(activo);

        JPanel botones = new JPanel(new GridLayout(1, 4, 6, 0));
        botones.setBackground(new Color(204, 255, 255));
        JButton agregar = crearBoton("Agregar");
        JButton editar = crearBoton("Editar");
        JButton borrar = crearBoton("Borrar");
        JButton limpiar = crearBoton("Limpiar");
        botones.add(agregar);
        botones.add(editar);
        botones.add(borrar);
        botones.add(limpiar);

        JPanel superior = new JPanel(new BorderLayout(0, 8));
        superior.setBackground(new Color(204, 255, 255));
        superior.add(formulario, BorderLayout.CENTER);
        superior.add(botones, BorderLayout.SOUTH);

        add(superior, BorderLayout.NORTH);
        add(new JScrollPane(tablaUsuarios), BorderLayout.CENTER);
        tablaUsuarios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaUsuarios.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        estudiante.addActionListener(e -> completarUsuarioDesdeEstudiante());
        tablaUsuarios.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarSeleccion();
            }
        });
        agregar.addActionListener(e -> agregarUsuario());
        editar.addActionListener(e -> editarUsuario());
        borrar.addActionListener(e -> borrarUsuario());
        limpiar.addActionListener(e -> limpiarCampos());
    }

    private JButton crearBoton(String texto) {
        JButton boton = new JButton(texto);
        boton.setBackground(new Color(153, 204, 255));
        boton.setFont(new java.awt.Font("Segoe UI", 1, 14));
        boton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        return boton;
    }

    private void cargarEstudiantes() {
        estudiantes.clear();
        estudiante.removeAllItems();
        estudiante.addItem("Sin plantilla");
        String sql = "SELECT username, nombre, apellidos, correo "
                + "FROM base_estudiantes.usuarios "
                + "WHERE LOWER(rol)='estudiante' ORDER BY nombre, apellidos";
        try (Connection con = Database.conectar();
                Statement st = con != null ? con.createStatement() : null;
                ResultSet rs = st != null ? st.executeQuery(sql) : null) {
            if (rs == null) {
                return;
            }
            while (rs.next()) {
                String mail = valor(rs.getString("correo"), rs.getString("username"));
                String item = mail + " - " + valor(rs.getString("nombre"), "") + " "
                        + valor(rs.getString("apellidos"), "");
                estudiantes.put(item, rs.getString("username"));
                estudiante.addItem(item.trim());
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar estudiantes: " + e.getMessage());
        }
    }

    private void cargarTabla() {
        DefaultTableModel modelo = new DefaultTableModel();
        modelo.addColumn("Usuario");
        modelo.addColumn("Contrasena");
        modelo.addColumn("Nombre");
        modelo.addColumn("Apellidos");
        modelo.addColumn("Correo");
        modelo.addColumn("Titulo");
        modelo.addColumn("DNI");
        modelo.addColumn("Direccion");
        modelo.addColumn("Edad");
        modelo.addColumn("Fecha nacimiento");
        modelo.addColumn("Ciudad");
        modelo.addColumn("Pais");
        modelo.addColumn("Telefono");
        modelo.addColumn("Rol");
        modelo.addColumn("Plantilla");
        modelo.addColumn("Activo");

        /*
         * SQL anterior:
         * consultaba usuarios + estudiantes con LEFT JOIN por id_estudiante.
         */
        String sql = "SELECT username, contra, nombre, apellidos, correo, titulo, dni, direccion, "
                + "edad, fecha_nacimiento, ciudad, pais, telefono, rol, activo "
                + "FROM base_estudiantes.usuarios ORDER BY rol, username";

        try (Connection con = Database.conectar();
                Statement st = con != null ? con.createStatement() : null;
                ResultSet rs = st != null ? st.executeQuery(sql) : null) {
            if (rs == null) {
                return;
            }
            while (rs.next()) {
                String rolActual = Database.nombreRol(rs.getString("rol"));
                modelo.addRow(new Object[]{
                    rs.getString("username"),
                    rs.getString("contra"),
                    valor(rs.getString("nombre"), ""),
                    valor(rs.getString("apellidos"), ""),
                    valor(rs.getString("correo"), rs.getString("username")),
                    valor(rs.getString("titulo"), ""),
                    valor(rs.getString("dni"), ""),
                    valor(rs.getString("direccion"), ""),
                    valor(rs.getString("edad"), ""),
                    valor(rs.getString("fecha_nacimiento"), ""),
                    valor(rs.getString("ciudad"), ""),
                    valor(rs.getString("pais"), ""),
                    valor(rs.getString("telefono"), ""),
                    rolActual,
                    rolActual.equals("Estudiante") ? "Estudiante" : "",
                    Database.activoComoBoolean(rs.getString("activo")) ? "Si" : "No"
                });
            }
            tablaUsuarios.setModel(modelo);
            ajustarAnchosTabla();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar usuarios: " + e.getMessage());
        }
    }

    private String valor(String texto, String defecto) {
        return texto == null || texto.trim().isEmpty() ? defecto : texto.trim();
    }

    private void completarUsuarioDesdeEstudiante() {
        Object seleccionado = estudiante.getSelectedItem();
        if (seleccionado == null || "Sin plantilla".equals(seleccionado.toString())) {
            return;
        }
        String[] partes = seleccionado.toString().split(" - ", 2);
        String mail = partes[0].trim();
        usuario.setText(mail);
        correo.setText(mail);
        contrasena.setText("12345");
        rol.setSelectedItem("Estudiante");
        if (partes.length > 1) {
            String[] nombres = partes[1].trim().split("\\s+", 2);
            nombre.setText(nombres.length > 0 ? nombres[0] : "");
            apellidos.setText(nombres.length > 1 ? nombres[1] : "");
        }
        titulo.setText("s/n");
        dni.setText("");
        direccion.setText("");
        edad.setText("");
        fechaNacimiento.setText("");
        ciudad.setText("");
        pais.setText("");
        telefono.setText("");
    }

    private void cargarSeleccion() {
        int fila = tablaUsuarios.getSelectedRow();
        if (fila == -1) {
            return;
        }
        usuarioSeleccionado = tablaUsuarios.getValueAt(fila, 0).toString();
        usuario.setText(usuarioSeleccionado);
        contrasena.setText(tablaUsuarios.getValueAt(fila, 1).toString());
        nombre.setText(tablaUsuarios.getValueAt(fila, 2).toString());
        apellidos.setText(tablaUsuarios.getValueAt(fila, 3).toString());
        correo.setText(tablaUsuarios.getValueAt(fila, 4).toString());
        titulo.setText(tablaUsuarios.getValueAt(fila, 5).toString());
        dni.setText(tablaUsuarios.getValueAt(fila, 6).toString());
        direccion.setText(tablaUsuarios.getValueAt(fila, 7).toString());
        edad.setText(tablaUsuarios.getValueAt(fila, 8).toString());
        fechaNacimiento.setText(tablaUsuarios.getValueAt(fila, 9).toString());
        ciudad.setText(tablaUsuarios.getValueAt(fila, 10).toString());
        pais.setText(tablaUsuarios.getValueAt(fila, 11).toString());
        telefono.setText(tablaUsuarios.getValueAt(fila, 12).toString());
        rol.setSelectedItem(tablaUsuarios.getValueAt(fila, 13).toString());
        activo.setSelected("Si".equals(tablaUsuarios.getValueAt(fila, 15).toString()));
        estudiante.setSelectedItem("Sin plantilla");
    }

    private void agregarUsuario() {
        if (!validarCampos(true)) {
            return;
        }

        /*
         * SQL anterior:
         * INSERT incluia id_estudiante y columnas antiguas.
         */
        String sql = "INSERT INTO base_estudiantes.usuarios "
                + "(username, contra, rol, activo, nombre, apellidos, correo, titulo, dni, direccion, "
                + "edad, fecha_nacimiento, ciudad, pais, telefono) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = Database.conectar();
                PreparedStatement ps = con != null ? con.prepareStatement(sql) : null) {
            if (ps == null) {
                return;
            }
            llenarParametros(ps, true);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Usuario registrado correctamente");
            cargarEstudiantes();
            cargarTabla();
            limpiarCampos();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al agregar usuario: " + e.getMessage());
        }
    }

    private void editarUsuario() {
        if (usuarioSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un usuario para editar");
            return;
        }
        if (!validarCampos(false)) {
            return;
        }

        String sql = contrasena.getText().trim().isEmpty()
                ? "UPDATE base_estudiantes.usuarios "
                + "SET username=?, rol=?, activo=?, nombre=?, apellidos=?, correo=?, titulo=?, dni=?, direccion=?, "
                + "edad=?, fecha_nacimiento=?, ciudad=?, pais=?, telefono=? "
                + "WHERE username=?"
                : "UPDATE base_estudiantes.usuarios "
                + "SET username=?, contra=?, rol=?, activo=?, nombre=?, apellidos=?, correo=?, titulo=?, dni=?, direccion=?, "
                + "edad=?, fecha_nacimiento=?, ciudad=?, pais=?, telefono=? "
                + "WHERE username=?";

        try (Connection con = Database.conectar();
                PreparedStatement ps = con != null ? con.prepareStatement(sql) : null) {
            if (ps == null) {
                return;
            }
            if (contrasena.getText().trim().isEmpty()) {
                ps.setString(1, usuario.getText().trim());
                ps.setString(2, Database.normalizarRol(rol.getSelectedItem().toString()));
                ps.setString(3, Database.activoComoTexto(activo.isSelected()));
                ps.setString(4, nombre.getText().trim());
                ps.setString(5, apellidos.getText().trim());
                ps.setString(6, correo.getText().trim());
                ps.setString(7, titulo.getText().trim());
                ps.setString(8, dni.getText().trim());
                ps.setString(9, direccion.getText().trim());
                setEnteroOpcional(ps, 10, edad.getText().trim());
                setFechaOpcional(ps, 11, fechaNacimiento.getText().trim());
                ps.setString(12, ciudad.getText().trim());
                ps.setString(13, pais.getText().trim());
                ps.setString(14, telefono.getText().trim());
                ps.setString(15, usuarioSeleccionado);
            } else {
                llenarParametros(ps, true);
                ps.setString(16, usuarioSeleccionado);
            }
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Usuario actualizado correctamente");
            cargarEstudiantes();
            cargarTabla();
            limpiarCampos();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al editar usuario: " + e.getMessage());
        }
    }

    private void borrarUsuario() {
        if (usuarioSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un usuario para borrar");
            return;
        }
        int confirmar = JOptionPane.showConfirmDialog(this,
                "Estas seguro de eliminar este usuario?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirmar != JOptionPane.YES_OPTION) {
            return;
        }
        try (Connection con = Database.conectar();
                PreparedStatement ps = con != null ? con.prepareStatement(
                        "DELETE FROM base_estudiantes.usuarios WHERE username=?") : null) {
            if (ps == null) {
                return;
            }
            ps.setString(1, usuarioSeleccionado);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Usuario eliminado correctamente");
            cargarEstudiantes();
            cargarTabla();
            limpiarCampos();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al borrar usuario: " + e.getMessage());
        }
    }

    private boolean validarCampos(boolean requiereContrasena) {
        if (usuario.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El usuario es obligatorio");
            return false;
        }
        if (correo.getText().trim().isEmpty()) {
            correo.setText(usuario.getText().trim());
        }
        if (requiereContrasena && contrasena.getText().trim().isEmpty()) {
            contrasena.setText("12345");
        }
        if (nombre.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El nombre es obligatorio");
            return false;
        }
        if (rol.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "El rol es obligatorio");
            return false;
        }
        if (!edad.getText().trim().isEmpty()) {
            try {
                Integer.parseInt(edad.getText().trim());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Edad debe ser un numero entero");
                return false;
            }
        }
        if (!fechaNacimiento.getText().trim().isEmpty() && fechaNormalizada() == null) {
            JOptionPane.showMessageDialog(this, "Fecha nacimiento debe tener formato yyyy-MM-dd");
            return false;
        }
        return true;
    }

    private void llenarParametros(PreparedStatement ps, boolean incluirContrasena) throws SQLException {
        ps.setString(1, usuario.getText().trim());
        int siguiente = 2;
        if (incluirContrasena) {
            ps.setString(siguiente++, contrasena.getText().trim());
        }
        ps.setString(siguiente++, Database.normalizarRol(rol.getSelectedItem().toString()));
        ps.setString(siguiente++, Database.activoComoTexto(activo.isSelected()));
        ps.setString(siguiente++, nombre.getText().trim());
        ps.setString(siguiente++, apellidos.getText().trim());
        ps.setString(siguiente++, correo.getText().trim());
        ps.setString(siguiente++, titulo.getText().trim());
        ps.setString(siguiente++, dni.getText().trim());
        ps.setString(siguiente++, direccion.getText().trim());
        setEnteroOpcional(ps, siguiente++, edad.getText().trim());
        setFechaOpcional(ps, siguiente++, fechaNacimiento.getText().trim());
        ps.setString(siguiente++, ciudad.getText().trim());
        ps.setString(siguiente++, pais.getText().trim());
        ps.setString(siguiente, telefono.getText().trim());
    }

    private void setEnteroOpcional(PreparedStatement ps, int indice, String valor) throws SQLException {
        if (valor.isEmpty()) {
            ps.setNull(indice, Types.INTEGER);
            return;
        }
        ps.setInt(indice, Integer.parseInt(valor));
    }

    private void setFechaOpcional(PreparedStatement ps, int indice, String valor) throws SQLException {
        String fecha = fechaNormalizada();
        if (valor.isEmpty()) {
            ps.setNull(indice, Types.TIMESTAMP);
            return;
        }
        ps.setString(indice, fecha);
    }

    private String fechaNormalizada() {
        String valor = fechaNacimiento.getText().trim();
        if (valor.isEmpty()) {
            return "";
        }
        try {
            String soloFecha = valor.length() >= 10 ? valor.substring(0, 10) : valor;
            return LocalDate.parse(soloFecha).atStartOfDay().toString().replace('T', ' ');
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private void ajustarAnchosTabla() {
        int[] anchos = {140, 100, 140, 140, 190, 100, 100, 160, 70, 140, 120, 100, 110, 110, 110, 70};
        for (int i = 0; i < anchos.length && i < tablaUsuarios.getColumnModel().getColumnCount(); i++) {
            TableColumn columna = tablaUsuarios.getColumnModel().getColumn(i);
            columna.setPreferredWidth(anchos[i]);
        }
    }

    private void limpiarCampos() {
        usuarioSeleccionado = null;
        usuario.setText("");
        contrasena.setText("12345");
        nombre.setText("");
        apellidos.setText("");
        correo.setText("");
        titulo.setText("");
        dni.setText("");
        direccion.setText("");
        edad.setText("");
        fechaNacimiento.setText("");
        ciudad.setText("");
        pais.setText("");
        telefono.setText("");
        rol.setSelectedItem("Estudiante");
        estudiante.setSelectedItem("Sin plantilla");
        activo.setSelected(true);
        tablaUsuarios.clearSelection();
    }
}
