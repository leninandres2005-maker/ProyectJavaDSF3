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
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Landr
 */
public class Clases extends javax.swing.JPanel {

    /**
     * Creates new form PanelMate
     */

    DefaultTableModel modelo = new DefaultTableModel();
    private final boolean permitirAgregar;
    private final boolean permitirEditar;
    private final boolean permitirEliminar;

    public Clases() {
        this(false, true, true);
    }

    public Clases(boolean permitirAgregar, boolean permitirEditar, boolean permitirEliminar) {
        this.permitirAgregar = permitirAgregar;
        this.permitirEditar = permitirEditar;
        this.permitirEliminar = permitirEliminar;
        initComponents();
        NewClass.setVisible(permitirAgregar);
        DeleteClass.setVisible(permitirEliminar);
        DeleteClass1.setVisible(permitirEditar);
        if (!permitirAgregar) {
            TitlleRegistro.setText("Calendario de Asistencias");
        }
        DeleteClass1.addActionListener(this::ActualizarClaseActionPerformed);
        cargarTabla();
        TablaClass.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int fila = TablaClass.getSelectedRow();
                if (fila == -1) {
                    return;
                }
                Fecha.setText(TablaClass.getValueAt(fila, 2).toString());
                Fecha1.setText(TablaClass.getValueAt(fila, 3).toString());
                Fecha2.setText(TablaClass.getValueAt(fila, 4).toString());
            }
        });
    }

    /**
     * 
     */
    private void cargarTabla() {
        modelo = new DefaultTableModel();
        modelo.addColumn("ID");
        modelo.addColumn("Clase");
        modelo.addColumn("Fecha");
        modelo.addColumn("Horas");
        modelo.addColumn("Contenido");

        try (Connection con = Database.conectar();
                PreparedStatement ps = con != null ? con.prepareStatement(
                        /*
                         * SQL anterior:
                         * SELECT id_clase_asistencia, nombre_clase, fecha, horas, contenido
                         * FROM base_estudiantes.asistencias_clases ORDER BY orden
                         */
                        "SELECT CAST(orden AS UNSIGNED) AS id_clase, nombre_clase, fecha, hora, contenido "
                                + "FROM base_estudiantes.asistencias "
                                + "GROUP BY orden, nombre_clase, fecha, hora, contenido "
                                + "ORDER BY CAST(orden AS UNSIGNED)")
                        : null;
                ResultSet rs = ps != null ? ps.executeQuery() : null) {
            if (con == null || ps == null || rs == null) {
                return;
            }
            while (rs.next()) {
                modelo.addRow(new Object[] {
                        rs.getInt("id_clase"),
                        rs.getString("nombre_clase"),
                        rs.getString("fecha"),
                        rs.getString("hora"),
                        rs.getString("contenido")
                });
            }
            TablaClass.setModel(modelo);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar clases: " + e.getMessage());
        }
    }

    private String textoLimpio(javax.swing.JTextField campo, String placeholder) {
        String valor = campo.getText().trim();
        return valor.equalsIgnoreCase(placeholder) ? "" : valor;
    }

    private void limpiarCampos() {
        Fecha.setText("Fecha");
        Fecha1.setText("Horas");
        Fecha2.setText("Contenido");
        TablaClass.clearSelection();
    }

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
                        "UPDATE base_estudiantes.asistencias "
                        + "SET orden=?, nombre_clase=? WHERE orden=? AND nombre_clase=?")) {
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

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        BG = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        TablaClass = new javax.swing.JTable();
        NewClass = new javax.swing.JButton();
        DeleteClass = new javax.swing.JButton();
        DeleteClass1 = new javax.swing.JButton();
        TitlleRegistro = new javax.swing.JLabel();
        Fecha = new javax.swing.JTextField();
        Fecha1 = new javax.swing.JTextField();
        Fecha2 = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();

        BG.setBackground(new java.awt.Color(204, 255, 255));

        TablaClass.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4", "Title 5"
            }
        ));
        jScrollPane2.setViewportView(TablaClass);

        NewClass.setBackground(new java.awt.Color(153, 204, 255));
        NewClass.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        NewClass.setText("Crear nueva clase");
        NewClass.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED, null, java.awt.Color.white, null, null));
        NewClass.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        NewClass.addActionListener(this::NewClassActionPerformed);

        DeleteClass.setBackground(new java.awt.Color(153, 204, 255));
        DeleteClass.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        DeleteClass.setText("Borrar ");
        DeleteClass.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED, null, java.awt.Color.white, null, null));
        DeleteClass.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        DeleteClass.addActionListener(this::DeleteClassActionPerformed);

        DeleteClass1.setBackground(new java.awt.Color(153, 204, 255));
        DeleteClass1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        DeleteClass1.setText("Actualizar");
        DeleteClass1.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED, null, java.awt.Color.white, null, null));
        DeleteClass1.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        TitlleRegistro.setFont(new java.awt.Font("Segoe UI Black", 3, 36)); // NOI18N
        TitlleRegistro.setForeground(new java.awt.Color(0, 0, 204));
        TitlleRegistro.setText("Registro de Clases - Ciclos");

        Fecha.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        Fecha.setDragEnabled(true);

        Fecha1.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        Fecha1.setDragEnabled(true);

        Fecha2.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        Fecha2.setDragEnabled(true);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setText("Fecha:");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setText("Contenido:");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setText("Horas:");

        javax.swing.GroupLayout BGLayout = new javax.swing.GroupLayout(BG);
        BG.setLayout(BGLayout);
        BGLayout.setHorizontalGroup(
            BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(BGLayout.createSequentialGroup()
                .addGroup(BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(BGLayout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addComponent(TitlleRegistro, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(BGLayout.createSequentialGroup()
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 584, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addGroup(BGLayout.createSequentialGroup()
                                    .addComponent(jLabel2)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(Fecha2, javax.swing.GroupLayout.PREFERRED_SIZE, 193, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(BGLayout.createSequentialGroup()
                                    .addGroup(BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGap(22, 22, 22)
                                    .addGroup(BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(Fecha1)
                                        .addComponent(Fecha))))
                            .addComponent(NewClass, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(DeleteClass, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(DeleteClass1, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(6, 6, 6)))
                .addContainerGap())
        );
        BGLayout.setVerticalGroup(
            BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(BGLayout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(TitlleRegistro, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(BGLayout.createSequentialGroup()
                        .addGroup(BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(Fecha, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(Fecha1, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(Fecha2, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(NewClass, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(DeleteClass, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(DeleteClass1, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 557, Short.MAX_VALUE)))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(BG, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(BG, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    private void NewClassActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_NewClassActionPerformed
        // TODO add your handling code here:
        if (!permitirAgregar) {
            JOptionPane.showMessageDialog(this, "Solo el docente puede agregar asistencias.");
            return;
        }
        String fecha = textoLimpio(Fecha, "Fecha");
        String horas = textoLimpio(Fecha1, "Horas");
        String contenido = textoLimpio(Fecha2, "Contenido");

        if (fecha.isEmpty() || contenido.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fecha y contenido son obligatorios.");
            return;
        }

        try (Connection con = Database.conectar();
                PreparedStatement psCount = con != null ? con.prepareStatement(
                        "SELECT COUNT(DISTINCT orden) FROM base_estudiantes.asistencias") : null) {
            if (con == null || psCount == null) {
                return;
            }

            int orden = 1;
            try (ResultSet rs = psCount.executeQuery()) {
                if (rs.next()) {
                    orden = rs.getInt(1) + 1;
                }
            }

            try (PreparedStatement psUsuarios = con.prepareStatement(
                    "SELECT username FROM base_estudiantes.usuarios WHERE LOWER(rol)='estudiante'");
                    ResultSet rsUsuarios = psUsuarios.executeQuery()) {
                while (rsUsuarios.next()) {
                    try (PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO base_estudiantes.asistencias "
                            + "(idAsistencias, estado, nombre_clase, orden, fecha, hora, contenido, Asistenciascol) "
                            + "VALUES ((SELECT COALESCE(MAX(a.idAsistencias), 0) + 1 FROM base_estudiantes.asistencias a), ?, ?, ?, ?, ?, ?, ?)")) {
                        ps.setString(1, "F");
                        ps.setString(2, "Clase " + orden);
                        ps.setString(3, String.valueOf(orden));
                        ps.setString(4, fecha);
                        ps.setString(5, horas);
                        ps.setString(6, contenido);
                        ps.setString(7, rsUsuarios.getString("username"));
                        ps.executeUpdate();
                    }
                }
            }

            cargarTabla();
            limpiarCampos();
            JOptionPane.showMessageDialog(this, "Clase agregada correctamente.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al agregar clase: " + e.getMessage());
        }
    }// GEN-LAST:event_NewClassActionPerformed

    private void DeleteClassActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_DeleteClassActionPerformed
        // TODO add your handling code here:
        if (!permitirEliminar) {
            JOptionPane.showMessageDialog(this, "No tiene permisos para eliminar asistencias.");
            return;
        }
        int fila = TablaClass.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona una clase de la tabla.");
            return;
        }

        int confirmar = JOptionPane.showConfirmDialog(this,
                "¿Eliminar la clase seleccionada?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirmar != JOptionPane.YES_OPTION) {
            return;
        }

        int id = Integer.parseInt(String.valueOf(TablaClass.getValueAt(fila, 0)));
        String nombreClase = String.valueOf(TablaClass.getValueAt(fila, 1));
        try (Connection con = Database.conectar();
                PreparedStatement ps = con != null ? con.prepareStatement(
                        "DELETE FROM base_estudiantes.asistencias WHERE orden=? AND nombre_clase=?") : null) {
            if (con == null || ps == null) {
                return;
            }
            ps.setString(1, String.valueOf(id));
            ps.setString(2, nombreClase);
            ps.executeUpdate();
            reordenarClases(con);
            cargarTabla();
            limpiarCampos();
            JOptionPane.showMessageDialog(this, "Clase eliminada correctamente.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al eliminar clase: " + e.getMessage());
        }
    }// GEN-LAST:event_DeleteClassActionPerformed

    private void ActualizarClaseActionPerformed(java.awt.event.ActionEvent evt) {
        if (!permitirEditar) {
            JOptionPane.showMessageDialog(this, "No tiene permisos para editar asistencias.");
            return;
        }
        int fila = TablaClass.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona una clase de la tabla.");
            return;
        }

        String fecha = textoLimpio(Fecha, "Fecha");
        String horas = textoLimpio(Fecha1, "Horas");
        String contenido = textoLimpio(Fecha2, "Contenido");

        if (fecha.isEmpty() || contenido.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fecha y contenido son obligatorios.");
            return;
        }

        int id = Integer.parseInt(String.valueOf(TablaClass.getValueAt(fila, 0)));
        String nombreClase = String.valueOf(TablaClass.getValueAt(fila, 1));
        try (Connection con = Database.conectar();
                PreparedStatement ps = con != null ? con.prepareStatement(
                        "UPDATE base_estudiantes.asistencias SET fecha=?, hora=?, contenido=? "
                                + "WHERE orden=? AND nombre_clase=?")
                        : null) {
            if (con == null || ps == null) {
                return;
            }
            ps.setString(1, fecha);
            ps.setString(2, horas);
            ps.setString(3, contenido);
            ps.setString(4, String.valueOf(id));
            ps.setString(5, nombreClase);
            ps.executeUpdate();

            cargarTabla();
            limpiarCampos();
            JOptionPane.showMessageDialog(this, "Clase actualizada correctamente.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al actualizar clase: " + e.getMessage());
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel BG;
    private javax.swing.JButton DeleteClass;
    private javax.swing.JButton DeleteClass1;
    private javax.swing.JTextField Fecha;
    private javax.swing.JTextField Fecha1;
    private javax.swing.JTextField Fecha2;
    private javax.swing.JButton NewClass;
    private javax.swing.JTable TablaClass;
    private javax.swing.JLabel TitlleRegistro;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JScrollPane jScrollPane2;
    // End of variables declaration//GEN-END:variables
}
