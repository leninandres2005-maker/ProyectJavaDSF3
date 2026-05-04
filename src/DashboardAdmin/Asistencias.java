/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package DashboardAdmin;

import conection.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Landr
 */
public class Asistencias extends javax.swing.JPanel {

    /**
     * Creates new form PanelMate
     * 
     * 
     */
    private DefaultTableModel modelo;
    private final List<Integer> idsEstudiantes = new ArrayList<>();
    private final List<Integer> idsClases = new ArrayList<>();
    private final List<String> correosEstudiantes = new ArrayList<>();

    public Asistencias() {
        initComponents();
        NuevaClase.setVisible(false);
        configurarTabla();
        cargarTablaDesdeBD();
        configurarEventosTabla();
    }

    private void configurarTabla() {
        String[] columnas = { "Alumno", "Email", "Total", "%", "Estado" };
        modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        TablaAsistencias.setModel(modelo);
        TablaAsistencias.setColumnSelectionAllowed(true);
        TablaAsistencias.getTableHeader().setReorderingAllowed(false);

        TablaAsistencias.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(
                    javax.swing.JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (sel) {
                    setBackground(t.getSelectionBackground());
                    setForeground(t.getSelectionForeground());
                } else if ("✗".equals(v)) {
                    setBackground(new java.awt.Color(255, 150, 150));
                    setForeground(java.awt.Color.BLACK);
                } else if ("✓".equals(v)) {
                    setBackground(new java.awt.Color(170, 235, 170));
                    setForeground(java.awt.Color.BLACK);
                } else {
                    setBackground(java.awt.Color.WHITE);
                    setForeground(java.awt.Color.BLACK);
                }
                return this;
            }
        });
    }

    private void configurarEventosTabla() {
        TablaAsistencias.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int fila = TablaAsistencias.getSelectedRow();
                int columna = TablaAsistencias.getSelectedColumn();
                if (fila == -1) {
                    return;
                }
                if (columna >= 2 && columna <= modelo.getColumnCount() - 4) {
                    alternarAsistencia(fila, columna);
                    return;
                }
                NombreEstudiante.setText(String.valueOf(modelo.getValueAt(fila, 0)));
                Emails.setText(String.valueOf(modelo.getValueAt(fila, 1)));
            }
        });
    }

    private void cargarTablaDesdeBD() {
        idsEstudiantes.clear();
        idsClases.clear();
        correosEstudiantes.clear();

        List<String> columnasDinamicas = new ArrayList<>();
        columnasDinamicas.add("Alumno");
        columnasDinamicas.add("Email");

        try (Connection con = Database.conectar()) {
            if (con == null) {
                return;
            }

            try (PreparedStatement psClases = con.prepareStatement(
                    "SELECT CAST(orden AS UNSIGNED) AS id_clase, nombre_clase "
                    + "FROM base_estudiantes.asistencias "
                    + "GROUP BY orden, nombre_clase ORDER BY CAST(orden AS UNSIGNED)");
                    ResultSet rsClases = psClases.executeQuery()) {
                while (rsClases.next()) {
                    idsClases.add(rsClases.getInt("id_clase"));
                    columnasDinamicas.add(rsClases.getString("nombre_clase"));
                }
            }

            columnasDinamicas.add("Total");
            columnasDinamicas.add("%");
            columnasDinamicas.add("Estado");

            modelo = new DefaultTableModel(columnasDinamicas.toArray(new String[0]), 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            try (PreparedStatement psEstudiantes = con.prepareStatement(
                    "SELECT idUsuarios, nombre, apellidos, COALESCE(NULLIF(correo, ''), username) AS correo "
                            + "FROM base_estudiantes.usuarios "
                            + "WHERE LOWER(rol)='estudiante' ORDER BY nombre, apellidos");
                    ResultSet rsEstudiantes = psEstudiantes.executeQuery()) {
                while (rsEstudiantes.next()) {
                    int idEstudiante = rsEstudiantes.getInt("idUsuarios");
                    idsEstudiantes.add(idEstudiante);
                    correosEstudiantes.add(rsEstudiantes.getString("correo"));

                    Object[] fila = new Object[columnasDinamicas.size()];
                    fila[0] = construirNombreCompleto(rsEstudiantes.getString("nombre"),
                            rsEstudiantes.getString("apellidos"));
                    fila[1] = rsEstudiantes.getString("correo");

                    int presentes = 0;
                    for (int i = 0; i < idsClases.size(); i++) {
                        String estado = obtenerEstadoAsistencia(con, rsEstudiantes.getString("correo"), idsClases.get(i));
                        fila[i + 2] = estado;
                        if ("✓".equals(estado)) {
                            presentes++;
                        }
                    }

                    int porcentaje = calcularPorcentajeValor(presentes, idsClases.size());
                    fila[columnasDinamicas.size() - 3] = presentes;
                    fila[columnasDinamicas.size() - 2] = porcentaje + "%";
                    fila[columnasDinamicas.size() - 1] = calcularEstadoAcademico(porcentaje);
                    modelo.addRow(fila);
                }
            }

            TablaAsistencias.setModel(modelo);
            TablaAsistencias.setColumnSelectionAllowed(true);
            TablaAsistencias.getTableHeader().setReorderingAllowed(false);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar asistencias: " + e.getMessage());
        }
    }

    private String obtenerEstadoAsistencia(Connection con, String correoEstudiante, int idClase) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT estado FROM base_estudiantes.asistencias "
                        + "WHERE LOWER(Asistenciascol)=LOWER(?) AND CAST(orden AS UNSIGNED)=? LIMIT 1")) {
            ps.setString(1, correoEstudiante);
            ps.setInt(2, idClase);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && "P".equalsIgnoreCase(rs.getString("estado"))) {
                    return "✓";
                }
            }
        }
        return "✗";
    }

    private String calcularPorcentaje(int presentes, int totalClases) {
        return calcularPorcentajeValor(presentes, totalClases) + "%";
    }

    private int calcularPorcentajeValor(int presentes, int totalClases) {
        int total = totalClases > 0 ? totalClases : 1;
        return (presentes * 100) / total;
    }

    private String calcularEstadoAcademico(int porcentaje) {
        return porcentaje >= 70 ? "Aprobado" : "Reprobado";
    }

    private String construirNombreCompleto(String nombre, String apellido) {
        String n = nombre == null ? "" : nombre.trim();
        String a = apellido == null ? "" : apellido.trim();
        return (n + " " + a).trim();
    }

    private String[] separarNombreCompleto(String nombreCompleto) {
        String limpio = nombreCompleto.trim().replaceAll("\\s+", " ");
        if (limpio.isEmpty()) {
            return new String[] { "", "" };
        }
        int espacio = limpio.indexOf(' ');
        if (espacio == -1) {
            return new String[] { limpio, "" };
        }
        return new String[] { limpio.substring(0, espacio), limpio.substring(espacio + 1) };
    }

    private void limpiarCampos() {
        NombreEstudiante.setText("");
        Emails.setText("");
        TablaAsistencias.clearSelection();
    }

    private void recalcularTotales() {
        int totalColumnas = modelo.getColumnCount();
        int columnasClase = totalColumnas - 5; // Alumno, Email, ..clases.., Total, %, Estado

        for (int i = 0; i < modelo.getRowCount(); i++) {
            int presentes = 0;
            for (int j = 2; j < 2 + columnasClase; j++) {
                Object val = modelo.getValueAt(i, j);
                if ("✓".equals(val))
                    presentes++;
            }
            int total = columnasClase > 0 ? columnasClase : 1;
            int porcentaje = (presentes * 100) / total;
            modelo.setValueAt(presentes, i, totalColumnas - 3);
            modelo.setValueAt(porcentaje + "%", i, totalColumnas - 2);
            modelo.setValueAt(calcularEstadoAcademico(porcentaje), i, totalColumnas - 1);
        }
    }

    private void alternarAsistencia(int fila, int columna) {
        int indiceClase = columna - 2;
        if (fila >= idsEstudiantes.size() || indiceClase >= idsClases.size()) {
            return;
        }

        String valorActual = String.valueOf(modelo.getValueAt(fila, columna));
        String nuevoValor = "✓".equals(valorActual) ? "✗" : "✓";
        String estadoBD = "✓".equals(nuevoValor) ? "P" : "F";

        try (Connection con = Database.conectar();
                PreparedStatement ps = con != null ? con.prepareStatement(
                        "UPDATE base_estudiantes.asistencias SET estado=? "
                                + "WHERE LOWER(Asistenciascol)=LOWER(?) AND CAST(orden AS UNSIGNED)=?")
                        : null) {
            if (con == null || ps == null) {
                return;
            }
            ps.setString(1, estadoBD);
            ps.setString(2, correosEstudiantes.get(fila));
            ps.setInt(3, idsClases.get(indiceClase));
            ps.executeUpdate();

            modelo.setValueAt(nuevoValor, fila, columna);
            recalcularTotales();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al actualizar asistencia: " + e.getMessage());
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated
    // Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        BG = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        TablaAsistencias = new javax.swing.JTable();
        NombreEstudiante = new javax.swing.JTextField();
        Emails = new javax.swing.JTextField();
        NuevaClase = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        AgregarEstudiantes = new javax.swing.JButton();
        EliminarEstudiante = new javax.swing.JButton();
        EliminarClase = new javax.swing.JButton();

        BG.setBackground(new java.awt.Color(204, 255, 255));

        TablaAsistencias.setFont(new java.awt.Font("Times New Roman", 0, 12)); // NOI18N
        TablaAsistencias.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][] {
                        { null, null, null, null, null },
                        { null, null, null, null, null },
                        { null, null, null, null, null },
                        { null, null, null, null, null }
                },
                new String[] {
                        "Title 1", "Title 2", "Title 3", "Title 4", "Title 5"
                }));
        jScrollPane2.setViewportView(TablaAsistencias);

        NombreEstudiante.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        NombreEstudiante.setDragEnabled(true);

        Emails.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        Emails.setDragEnabled(true);

        NuevaClase.setBackground(new java.awt.Color(153, 204, 255));
        NuevaClase.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        NuevaClase.setText("Nueva Clase");
        NuevaClase.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED, null,
                java.awt.Color.white, null, null));
        NuevaClase.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        NuevaClase.addActionListener(this::NuevaClaseActionPerformed);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setText("Nombres: ");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setText("Email:");

        AgregarEstudiantes.setBackground(new java.awt.Color(153, 204, 255));
        AgregarEstudiantes.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        AgregarEstudiantes.setText("Agregar estudiante");
        AgregarEstudiantes.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED,
                null, java.awt.Color.white, null, null));
        AgregarEstudiantes.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        AgregarEstudiantes.addActionListener(this::AgregarEstudiantesActionPerformed);

        EliminarEstudiante.setBackground(new java.awt.Color(153, 204, 255));
        EliminarEstudiante.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        EliminarEstudiante.setText("Eliminar estudiante");
        EliminarEstudiante.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED,
                null, java.awt.Color.white, null, null));
        EliminarEstudiante.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        EliminarEstudiante.addActionListener(this::EliminarEstudianteActionPerformed);

        EliminarClase.setBackground(new java.awt.Color(153, 204, 255));
        EliminarClase.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        EliminarClase.setText("Eliminar clase");
        EliminarClase.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED, null,
                java.awt.Color.white, null, null));
        EliminarClase.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        EliminarClase.addActionListener(this::EliminarClaseActionPerformed);

        javax.swing.GroupLayout BGLayout = new javax.swing.GroupLayout(BG);
        BG.setLayout(BGLayout);
        BGLayout.setHorizontalGroup(
                BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jScrollPane2)
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, BGLayout.createSequentialGroup()
                                .addContainerGap()
                                .addGroup(BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(BGLayout.createSequentialGroup()
                                                .addGroup(BGLayout
                                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                                        .addGroup(BGLayout.createSequentialGroup()
                                                                .addComponent(jLabel2,
                                                                        javax.swing.GroupLayout.DEFAULT_SIZE, 141,
                                                                        Short.MAX_VALUE)
                                                                .addGap(18, 18, 18)
                                                                .addComponent(Emails,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 363,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE))
                                                        .addGroup(BGLayout.createSequentialGroup()
                                                                .addComponent(jLabel1,
                                                                        javax.swing.GroupLayout.DEFAULT_SIZE,
                                                                        javax.swing.GroupLayout.DEFAULT_SIZE,
                                                                        Short.MAX_VALUE)
                                                                .addGap(18, 18, 18)
                                                                .addComponent(NombreEstudiante,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 363,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE)))
                                                .addGap(103, 103, 103))
                                        .addGroup(BGLayout.createSequentialGroup()
                                                .addComponent(AgregarEstudiantes,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 182,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addGap(27, 27, 27)
                                                .addComponent(EliminarEstudiante,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 182,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED,
                                                        javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                                .addGroup(BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(NuevaClase, javax.swing.GroupLayout.PREFERRED_SIZE, 182,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(EliminarClase, javax.swing.GroupLayout.PREFERRED_SIZE, 182,
                                                javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(62, 62, 62)));
        BGLayout.setVerticalGroup(
                BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(BGLayout.createSequentialGroup()
                                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE,
                                        javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(26, 26, 26)
                                .addGroup(BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(NombreEstudiante, javax.swing.GroupLayout.PREFERRED_SIZE, 33,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 33,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(NuevaClase, javax.swing.GroupLayout.PREFERRED_SIZE, 37,
                                                javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(18, 18, 18)
                                .addGroup(BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(Emails, javax.swing.GroupLayout.PREFERRED_SIZE, 33,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 33,
                                                javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(18, 18, 18)
                                .addGroup(BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(EliminarEstudiante, javax.swing.GroupLayout.PREFERRED_SIZE, 37,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(AgregarEstudiantes, javax.swing.GroupLayout.PREFERRED_SIZE, 37,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(EliminarClase, javax.swing.GroupLayout.PREFERRED_SIZE, 37,
                                                javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addContainerGap(40, Short.MAX_VALUE)));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(BG, javax.swing.GroupLayout.Alignment.TRAILING,
                                javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE,
                                Short.MAX_VALUE));
        layout.setVerticalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(BG, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE,
                                Short.MAX_VALUE));
    }// </editor-fold>//GEN-END:initComponents

    private void NuevaClaseActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_NuevaClaseActionPerformed
        int ordenNuevaClase = idsClases.size() + 1;
        String nombreClase = "Clase " + ordenNuevaClase;

        try (Connection con = Database.conectar();
                PreparedStatement psClase = con != null ? con.prepareStatement(
                        "INSERT INTO base_estudiantes.asistencias "
                        + "(idAsistencias, estado, nombre_clase, orden, fecha, hora, contenido, Asistenciascol) "
                        + "VALUES ((SELECT COALESCE(MAX(a.idAsistencias), 0) + 1 FROM base_estudiantes.asistencias a), ?, ?, ?, ?, ?, ?, ?)")
                        : null) {
            if (con == null || psClase == null) {
                return;
            }
            try (PreparedStatement psUsuarios = con.prepareStatement(
                    "SELECT username FROM base_estudiantes.usuarios WHERE LOWER(rol)='estudiante'");
                    ResultSet rsUsuarios = psUsuarios.executeQuery()) {
                while (rsUsuarios.next()) {
                    psClase.setString(1, "F");
                    psClase.setString(2, nombreClase);
                    psClase.setString(3, String.valueOf(ordenNuevaClase));
                    psClase.setString(4, "");
                    psClase.setString(5, "");
                    psClase.setString(6, "");
                    psClase.setString(7, rsUsuarios.getString("username"));
                    psClase.executeUpdate();
                }
            }

            cargarTablaDesdeBD();
            recalcularTotales();
            JOptionPane.showMessageDialog(this, nombreClase + " agregada.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al crear la clase: " + e.getMessage());
        }

    }// GEN-LAST:event_NuevaClaseActionPerformed

    private void AgregarEstudiantesActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_AgregarEstudiantesActionPerformed

        String nombre = NombreEstudiante.getText().trim();
        String email = Emails.getText().trim();

        if (nombre.isEmpty() || nombre.equals("Nombres y Apellidos") ||
                email.isEmpty() || email.equals("Emails")) {
            JOptionPane.showMessageDialog(this, "Complete todos los campos correctamente.");
            return;
        }

        String[] partesNombre = separarNombreCompleto(nombre);
        int filaSeleccionada = TablaAsistencias.getSelectedRow();

        try (Connection con = Database.conectar()) {
            if (con == null) {
                return;
            }

            if (filaSeleccionada >= 0 && filaSeleccionada < idsEstudiantes.size()) {
                String correoAnterior = String.valueOf(modelo.getValueAt(filaSeleccionada, 1));
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE base_estudiantes.usuarios "
                        + "SET username=?, nombre=?, apellidos=?, correo=? WHERE idUsuarios=?")) {
                    ps.setString(1, email);
                    ps.setString(2, partesNombre[0]);
                    ps.setString(3, partesNombre[1]);
                    ps.setString(4, email);
                    ps.setInt(5, idsEstudiantes.get(filaSeleccionada));
                    ps.executeUpdate();
                }
                try (PreparedStatement psAsistencias = con.prepareStatement(
                        "UPDATE base_estudiantes.asistencias SET Asistenciascol=? WHERE LOWER(Asistenciascol)=LOWER(?)")) {
                    psAsistencias.setString(1, email);
                    psAsistencias.setString(2, correoAnterior);
                    psAsistencias.executeUpdate();
                }
                cargarTablaDesdeBD();
                limpiarCampos();
                JOptionPane.showMessageDialog(this, "Estudiante actualizado correctamente.");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO base_estudiantes.usuarios "
                    + "(username, contra, rol, activo, nombre, apellidos, correo, titulo, dni, direccion, edad, fecha_nacimiento, ciudad, pais, fotoperfil) "
                    + "VALUES (?, '12345', 'estudiante', 'si', ?, ?, ?, 's/n', NULL, NULL, NULL, NULL, NULL, NULL, NULL)")) {
                ps.setString(1, email);
                ps.setString(2, partesNombre[0]);
                ps.setString(3, partesNombre[1]);
                ps.setString(4, email);
                ps.executeUpdate();
            }
            for (int i = 0; i < idsClases.size(); i++) {
                try (PreparedStatement psDatosClase = con.prepareStatement(
                        "SELECT nombre_clase, orden, fecha, hora, contenido "
                        + "FROM base_estudiantes.asistencias WHERE CAST(orden AS UNSIGNED)=? LIMIT 1")) {
                    psDatosClase.setInt(1, idsClases.get(i));
                    try (ResultSet rsDatosClase = psDatosClase.executeQuery()) {
                        if (rsDatosClase.next()) {
                            try (PreparedStatement psNuevaAsistencia = con.prepareStatement(
                                    "INSERT INTO base_estudiantes.asistencias "
                                    + "(idAsistencias, estado, nombre_clase, orden, fecha, hora, contenido, Asistenciascol) "
                                    + "VALUES ((SELECT COALESCE(MAX(a.idAsistencias), 0) + 1 FROM base_estudiantes.asistencias a), ?, ?, ?, ?, ?, ?, ?)")) {
                                psNuevaAsistencia.setString(1, "F");
                                psNuevaAsistencia.setString(2, rsDatosClase.getString("nombre_clase"));
                                psNuevaAsistencia.setString(3, rsDatosClase.getString("orden"));
                                psNuevaAsistencia.setString(4, rsDatosClase.getString("fecha"));
                                psNuevaAsistencia.setString(5, rsDatosClase.getString("hora"));
                                psNuevaAsistencia.setString(6, rsDatosClase.getString("contenido"));
                                psNuevaAsistencia.setString(7, email);
                                psNuevaAsistencia.executeUpdate();
                            }
                        }
                    }
                }
            }

            cargarTablaDesdeBD();
            limpiarCampos();
            JOptionPane.showMessageDialog(this, "Estudiante agregado correctamente.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al agregar estudiante: " + e.getMessage());
        }
    }// GEN-LAST:event_AgregarEstudiantesActionPerformed

    private void EliminarClaseActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_EliminarClaseActionPerformed
        int colSeleccionada = TablaAsistencias.getSelectedColumn();
        int totalCols = modelo.getColumnCount();

        // Solo permitir eliminar columnas de clase (índice 2 hasta totalCols-3)
        if (colSeleccionada < 2 || colSeleccionada > totalCols - 4) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione una columna de clase para eliminar (haga clic en su encabezado).");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Eliminar la clase: " + modelo.getColumnName(colSeleccionada) + "?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            int indiceClase = colSeleccionada - 2;
            int idClase = idsClases.get(indiceClase);
            String nombreClase = modelo.getColumnName(colSeleccionada);
            try (Connection con = Database.conectar();
                    PreparedStatement psEliminar = con != null ? con.prepareStatement(
                            "DELETE FROM base_estudiantes.asistencias WHERE orden=? AND nombre_clase=?") : null) {
                if (con == null || psEliminar == null) {
                    return;
                }
                psEliminar.setString(1, String.valueOf(idClase));
                psEliminar.setString(2, nombreClase);
                psEliminar.executeUpdate();
                reordenarClases(con);
                cargarTablaDesdeBD();
                recalcularTotales();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error al eliminar clase: " + e.getMessage());
            }
        }
    }// GEN-LAST:event_EliminarClaseActionPerformed

    private void EliminarEstudianteActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_EliminarEstudianteActionPerformed
        int filaSeleccionada = TablaAsistencias.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un estudiante de la tabla.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Eliminar al estudiante: " + modelo.getValueAt(filaSeleccionada, 0) + "?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            String correo = String.valueOf(modelo.getValueAt(filaSeleccionada, 1));
            try (Connection con = Database.conectar();
                    PreparedStatement ps = con != null ? con.prepareStatement(
                            "DELETE FROM base_estudiantes.usuarios WHERE idUsuarios=? AND LOWER(rol)='estudiante'") : null;
                    PreparedStatement psAsistencias = con != null ? con.prepareStatement(
                            "DELETE FROM base_estudiantes.asistencias WHERE LOWER(Asistenciascol)=LOWER(?)") : null) {
                if (con == null || ps == null) {
                    return;
                }
                ps.setInt(1, idsEstudiantes.get(filaSeleccionada));
                ps.executeUpdate();
                if (psAsistencias != null) {
                    psAsistencias.setString(1, correo);
                    psAsistencias.executeUpdate();
                }
                cargarTablaDesdeBD();
                limpiarCampos();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error al eliminar estudiante: " + e.getMessage());
            }
        }
    }// GEN-LAST:event_EliminarEstudianteActionPerformed

    private void reordenarClases(Connection con) throws SQLException {
        try (PreparedStatement psConsulta = con.prepareStatement(
                "SELECT orden, nombre_clase FROM base_estudiantes.asistencias "
                + "GROUP BY orden, nombre_clase ORDER BY CAST(orden AS UNSIGNED)");
                ResultSet rs = psConsulta.executeQuery()) {
            int orden = 1;
            while (rs.next()) {
                String nombreActual = rs.getString("nombre_clase");
                String sufijoTema = "";
                int separador = nombreActual == null ? -1 : nombreActual.indexOf(" - ");
                if (separador >= 0) {
                    sufijoTema = nombreActual.substring(separador);
                }
                try (PreparedStatement psUpdate = con.prepareStatement(
                        "UPDATE base_estudiantes.asistencias SET orden=?, nombre_clase=? WHERE orden=? AND nombre_clase=?")) {
                    psUpdate.setString(1, String.valueOf(orden));
                    psUpdate.setString(2, "Clase " + orden + sufijoTema);
                    psUpdate.setString(3, rs.getString("orden"));
                    psUpdate.setString(4, nombreActual);
                    psUpdate.executeUpdate();
                }
                orden++;
            }
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton AgregarEstudiantes;
    private javax.swing.JPanel BG;
    private javax.swing.JButton EliminarClase;
    private javax.swing.JButton EliminarEstudiante;
    private javax.swing.JTextField Emails;
    private javax.swing.JTextField NombreEstudiante;
    private javax.swing.JButton NuevaClase;
    private javax.swing.JTable TablaAsistencias;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JScrollPane jScrollPane2;
    // End of variables declaration//GEN-END:variables
}
