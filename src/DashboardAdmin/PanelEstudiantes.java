package DashboardAdmin;

import conection.Database;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

public class PanelEstudiantes extends JPanel {

    private static final Color FONDO = new Color(204, 255, 255);
    private static final Color BOTON = new Color(153, 204, 255);
    private static final String CLAVE_TEMPORAL = "12345";

    private final JTable tablaEstudiantes = new JTable();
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
    private Integer estudianteSeleccionado;

    public PanelEstudiantes() {
        construirVista();
        cargarTabla();
    }

    private void construirVista() {
        setLayout(new BorderLayout(6, 6));
        setBackground(FONDO);
        setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        JPanel formulario = new JPanel(new GridLayout(11, 2, 8, 6));
        formulario.setBackground(FONDO);
        agregarCampo(formulario, "Nombre:", nombre);
        agregarCampo(formulario, "Apellidos:", apellidos);
        agregarCampo(formulario, "Correo:", correo);
        agregarCampo(formulario, "Titulo:", titulo);
        agregarCampo(formulario, "Cedula:", dni);
        agregarCampo(formulario, "Direccion:", direccion);
        agregarCampo(formulario, "Edad:", edad);
        agregarCampo(formulario, "Fecha nacimiento:", fechaNacimiento);
        agregarCampo(formulario, "Ciudad:", ciudad);
        agregarCampo(formulario, "Pais:", pais);
        agregarCampo(formulario, "Telefono:", telefono);

        JPanel botones = new JPanel(new GridLayout(1, 4, 6, 0));
        botones.setBackground(FONDO);
        JButton agregar = crearBoton("Agregar");
        JButton editar = crearBoton("Editar");
        JButton borrar = crearBoton("Borrar");
        JButton limpiar = crearBoton("Limpiar");
        botones.add(agregar);
        botones.add(editar);
        botones.add(borrar);
        botones.add(limpiar);

        JPanel superior = new JPanel(new BorderLayout(0, 8));
        superior.setBackground(FONDO);
        superior.add(formulario, BorderLayout.CENTER);
        superior.add(botones, BorderLayout.SOUTH);

        add(superior, BorderLayout.NORTH);
        add(new JScrollPane(tablaEstudiantes), BorderLayout.CENTER);

        tablaEstudiantes.setFont(new java.awt.Font("Segoe UI", 0, 14));
        tablaEstudiantes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaEstudiantes.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tablaEstudiantes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarSeleccion();
            }
        });

        agregar.addActionListener(e -> agregarEstudiante());
        editar.addActionListener(e -> editarEstudiante());
        borrar.addActionListener(e -> borrarEstudiante());
        limpiar.addActionListener(e -> limpiarCampos());
    }

    private void agregarCampo(JPanel panel, String etiqueta, JTextField campo) {
        JLabel label = new JLabel(etiqueta);
        label.setFont(new java.awt.Font("Segoe UI", 1, 18));
        campo.setFont(new java.awt.Font("Segoe UI", 2, 12));
        panel.add(label);
        panel.add(campo);
    }

    private JButton crearBoton(String texto) {
        JButton boton = new JButton(texto);
        boton.setBackground(BOTON);
        boton.setFont(new java.awt.Font("Segoe UI", 1, 14));
        boton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        return boton;
    }

    private void cargarTabla() {
        DefaultTableModel modelo = new DefaultTableModel(new Object[]{
            "ID", "Nombre", "Apellidos", "Correo", "Titulo", "Cedula",
            "Direccion", "Edad", "Fecha nacimiento", "Ciudad", "Pais", "Telefono"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        String sql = "SELECT idUsuarios, nombre, apellidos, correo, titulo, dni, direccion, "
                + "edad, fecha_nacimiento, ciudad, pais, telefono "
                + "FROM base_estudiantes.usuarios "
                + "WHERE LOWER(rol)='estudiante' ORDER BY nombre, apellidos";

        try (Connection con = Database.conectar();
                PreparedStatement ps = con != null ? con.prepareStatement(sql) : null;
                ResultSet rs = ps != null ? ps.executeQuery() : null) {
            if (rs == null) {
                return;
            }
            while (rs.next()) {
                modelo.addRow(new Object[]{
                    rs.getInt("idUsuarios"),
                    valor(rs.getString("nombre")),
                    valor(rs.getString("apellidos")),
                    valor(rs.getString("correo")),
                    valor(rs.getString("titulo")),
                    valor(rs.getString("dni")),
                    valor(rs.getString("direccion")),
                    valor(rs.getString("edad")),
                    valor(rs.getString("fecha_nacimiento")),
                    valor(rs.getString("ciudad")),
                    valor(rs.getString("pais")),
                    valor(rs.getString("telefono"))
                });
            }
            tablaEstudiantes.setModel(modelo);
            ajustarAnchosTabla();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar estudiantes: " + e.getMessage());
        }
    }

    private void cargarSeleccion() {
        int fila = tablaEstudiantes.getSelectedRow();
        if (fila == -1) {
            return;
        }
        estudianteSeleccionado = Integer.valueOf(tablaEstudiantes.getValueAt(fila, 0).toString());
        nombre.setText(celda(fila, 1));
        apellidos.setText(celda(fila, 2));
        correo.setText(celda(fila, 3));
        titulo.setText(celda(fila, 4));
        dni.setText(celda(fila, 5));
        direccion.setText(celda(fila, 6));
        edad.setText(celda(fila, 7));
        fechaNacimiento.setText(celda(fila, 8));
        ciudad.setText(celda(fila, 9));
        pais.setText(celda(fila, 10));
        telefono.setText(celda(fila, 11));
    }

    private void agregarEstudiante() {
        if (!validarCampos()) {
            return;
        }

        String sql = "INSERT INTO base_estudiantes.usuarios "
                + "(username, contra, rol, activo, nombre, apellidos, correo, titulo, "
                + "dni, direccion, edad, fecha_nacimiento, ciudad, pais, telefono) "
                + "VALUES (?, ?, 'estudiante', 'si', ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = Database.conectar();
                PreparedStatement ps = con != null ? con.prepareStatement(sql) : null) {
            if (ps == null) {
                return;
            }
            llenarParametros(ps, con, true);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Estudiante registrado correctamente");
            cargarTabla();
            limpiarCampos();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al agregar estudiante: " + e.getMessage());
        }
    }

    private void editarEstudiante() {
        if (estudianteSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un estudiante para editar");
            return;
        }
        if (!validarCampos()) {
            return;
        }

        String sql = "UPDATE base_estudiantes.usuarios "
                + "SET username=?, nombre=?, apellidos=?, correo=?, titulo=?, dni=?, "
                + "direccion=?, edad=?, fecha_nacimiento=?, ciudad=?, pais=?, telefono=? "
                + "WHERE idUsuarios=? AND LOWER(rol)='estudiante'";

        try (Connection con = Database.conectar();
                PreparedStatement ps = con != null ? con.prepareStatement(sql) : null) {
            if (ps == null) {
                return;
            }
            llenarParametros(ps, con, false);
            ps.setInt(13, estudianteSeleccionado);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Estudiante actualizado correctamente");
            cargarTabla();
            limpiarCampos();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al editar estudiante: " + e.getMessage());
        }
    }

    private void borrarEstudiante() {
        if (estudianteSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un estudiante para borrar");
            return;
        }
        int confirmar = JOptionPane.showConfirmDialog(this,
                "Estas seguro de eliminar este estudiante?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirmar != JOptionPane.YES_OPTION) {
            return;
        }

        try (Connection con = Database.conectar();
                PreparedStatement ps = con != null ? con.prepareStatement(
                        "DELETE FROM base_estudiantes.usuarios WHERE idUsuarios=? AND LOWER(rol)='estudiante'") : null) {
            if (ps == null) {
                return;
            }
            ps.setInt(1, estudianteSeleccionado);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Estudiante eliminado correctamente");
            cargarTabla();
            limpiarCampos();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al borrar estudiante: " + e.getMessage());
        }
    }

    private void llenarParametros(PreparedStatement ps, Connection con, boolean incluirContrasena) throws SQLException {
        ps.setString(1, texto(correo));
        int siguiente = 2;
        if (incluirContrasena) {
            ps.setString(siguiente++, CLAVE_TEMPORAL);
        }
        ps.setString(siguiente++, texto(nombre));
        ps.setString(siguiente++, texto(apellidos));
        ps.setString(siguiente++, texto(correo));
        ps.setString(siguiente++, texto(titulo));
        setDni(ps, siguiente++, texto(dni), con);
        ps.setString(siguiente++, texto(direccion));
        setEnteroOpcional(ps, siguiente++, texto(edad));
        setFechaOpcional(ps, siguiente++, texto(fechaNacimiento));
        ps.setString(siguiente++, texto(ciudad));
        ps.setString(siguiente++, texto(pais));
        ps.setString(siguiente, texto(telefono));
    }

    private boolean validarCampos() {
        if (texto(nombre).isEmpty() || texto(apellidos).isEmpty()
                || texto(correo).isEmpty() || texto(dni).isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Nombre, apellidos, correo y cedula son obligatorios");
            return false;
        }
        if (!texto(edad).isEmpty()) {
            try {
                Integer.parseInt(texto(edad));
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Edad debe ser un numero entero");
                return false;
            }
        }
        if (!texto(fechaNacimiento).isEmpty() && fechaNormalizada() == null) {
            JOptionPane.showMessageDialog(this,
                    "Fecha nacimiento debe tener formato yyyy-MM-dd");
            return false;
        }
        return true;
    }

    private void setDni(PreparedStatement ps, int indice, String valor, Connection con) throws SQLException {
        String tipo = tipoColumna(con, "dni");
        if ("int".equals(tipo)) {
            try {
                long numero = Long.parseLong(valor);
                if (numero > Integer.MAX_VALUE || numero < Integer.MIN_VALUE) {
                    throw new NumberFormatException();
                }
                ps.setLong(indice, numero);
            } catch (NumberFormatException e) {
                throw new SQLException("La columna dni es INT y no acepta esa cedula. "
                        + "Usa un numero menor o cambia dni a VARCHAR/BIGINT en MySQL.");
            }
            return;
        }
        ps.setString(indice, valor);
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
        String valor = texto(fechaNacimiento);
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

    private String tipoColumna(Connection con, String columna) throws SQLException {
        String sql = "SELECT DATA_TYPE FROM information_schema.COLUMNS "
                + "WHERE TABLE_SCHEMA='base_estudiantes' AND TABLE_NAME='usuarios' AND COLUMN_NAME=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, columna);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("DATA_TYPE").toLowerCase() : "";
            }
        }
    }

    private void ajustarAnchosTabla() {
        int[] anchos = {0, 130, 130, 180, 100, 95, 150, 60, 140, 100, 100, 110};
        for (int i = 0; i < anchos.length && i < tablaEstudiantes.getColumnModel().getColumnCount(); i++) {
            TableColumn columna = tablaEstudiantes.getColumnModel().getColumn(i);
            columna.setMinWidth(anchos[i]);
            columna.setPreferredWidth(anchos[i]);
            columna.setMaxWidth(i == 0 ? 0 : 500);
        }
    }

    private void limpiarCampos() {
        estudianteSeleccionado = null;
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
        tablaEstudiantes.clearSelection();
    }

    private String celda(int fila, int columna) {
        Object valor = tablaEstudiantes.getValueAt(fila, columna);
        return valor == null ? "" : valor.toString();
    }

    private String texto(JTextField campo) {
        return campo.getText().trim();
    }

    private String valor(String texto) {
        return texto == null ? "" : texto;
    }
}
