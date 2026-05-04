/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package DashboradEstudiante;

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
public class PanelMiAsistencia extends javax.swing.JPanel {

    /**
     * Creates new form PanelMate
     * 
     * 
     */
    private final String estudiante;
    private DefaultTableModel modelo;
    private final List<Integer> idsClases = new ArrayList<>();

    public PanelMiAsistencia() {
        this("lenin");
    }

    public PanelMiAsistencia(String estudiante) {
        this.estudiante = estudiante == null ? "" : estudiante.trim().toLowerCase();
        initComponents();
        configurarTabla();
        cargarTablaDesdeBD();
    }

    private void configurarTabla() {
        modelo = new DefaultTableModel(new String[] {"Alumno", "Email", "Total", "%", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        TablaAsistencias.setModel(modelo);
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

    private void cargarTablaDesdeBD() {
        idsClases.clear();
        List<String> columnas = new ArrayList<>();
        columnas.add("Alumno");
        columnas.add("Email");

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
                    columnas.add(rsClases.getString("nombre_clase"));
                }
            }

            columnas.add("Total");
            columnas.add("%");
            columnas.add("Estado");
            modelo = new DefaultTableModel(columnas.toArray(new String[0]), 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            String filtro = "%" + estudiante + "%";
            try (PreparedStatement psEstudiante = con.prepareStatement(
                    "SELECT idUsuarios, nombre, apellidos, COALESCE(NULLIF(correo, ''), username) AS correo "
                    + "FROM base_estudiantes.usuarios "
                    + "WHERE LOWER(rol)='estudiante' "
                    + "AND (LOWER(CONCAT(nombre, ' ', apellidos)) LIKE ? OR LOWER(correo) LIKE ? OR LOWER(username) LIKE ?) "
                    + "ORDER BY nombre, apellidos")) {
                psEstudiante.setString(1, filtro);
                psEstudiante.setString(2, filtro);
                psEstudiante.setString(3, filtro);
                try (ResultSet rsEstudiante = psEstudiante.executeQuery()) {
                    while (rsEstudiante.next()) {
                        int idEstudiante = rsEstudiante.getInt("idUsuarios");
                        Object[] fila = new Object[columnas.size()];
                        fila[0] = construirNombreCompleto(rsEstudiante.getString("nombre"), rsEstudiante.getString("apellidos"));
                        fila[1] = rsEstudiante.getString("correo");

                        int presentes = 0;
                        for (int i = 0; i < idsClases.size(); i++) {
                            String estado = obtenerEstadoAsistencia(con, rsEstudiante.getString("correo"), idsClases.get(i));
                            fila[i + 2] = estado;
                            if ("✓".equals(estado)) {
                                presentes++;
                            }
                        }

                        int porcentaje = calcularPorcentajeValor(presentes, idsClases.size());
                        fila[columnas.size() - 3] = presentes;
                        fila[columnas.size() - 2] = porcentaje + "%";
                        fila[columnas.size() - 1] = calcularEstadoAcademico(porcentaje);
                        modelo.addRow(fila);
                    }
                }
            }

            TablaAsistencias.setModel(modelo);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar mi asistencia: " + e.getMessage());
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

    
    

   



    

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        BG = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        TablaAsistencias = new javax.swing.JTable();

        BG.setBackground(new java.awt.Color(204, 255, 255));

        TablaAsistencias.setFont(new java.awt.Font("Times New Roman", 0, 12)); // NOI18N
        TablaAsistencias.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane2.setViewportView(TablaAsistencias);

        javax.swing.GroupLayout BGLayout = new javax.swing.GroupLayout(BG);
        BG.setLayout(BGLayout);
        BGLayout.setHorizontalGroup(
            BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, BGLayout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 835, Short.MAX_VALUE)
                .addGap(23, 23, 23))
        );
        BGLayout.setVerticalGroup(
            BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(BGLayout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 594, Short.MAX_VALUE)
                .addGap(21, 21, 21))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(BG, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(BG, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

 


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel BG;
    private javax.swing.JTable TablaAsistencias;
    private javax.swing.JScrollPane jScrollPane2;
    // End of variables declaration//GEN-END:variables
}
