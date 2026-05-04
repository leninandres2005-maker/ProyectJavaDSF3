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
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Landr
 */
public class PanelMisMateriasEst extends javax.swing.JPanel {

    /**
     * Creates new form PanelMate
     */
    

    
    private final String estudiante;
    private final boolean modoNotas;
    private boolean mostrandoMaterias = true;

    public PanelMisMateriasEst() {
        this("lenin");
    }

    public PanelMisMateriasEst(String estudiante) {
        this(estudiante, true);
    }

    public PanelMisMateriasEst(String estudiante, boolean modoNotas) {
        this.estudiante = estudiante == null ? "" : estudiante.trim().toLowerCase();
        this.modoNotas = modoNotas;
        initComponents();
        cargarMateriasConAsistencias();
        configurarEventos();
    }

    private void cargarMateriasConAsistencias() {
        DefaultTableModel modelo = new DefaultTableModel();
        modelo.addColumn("ID");
        modelo.addColumn("Carrera");
        modelo.addColumn("Materia");
        modelo.addColumn("Código");
        modelo.addColumn("Modalidad");
        modelo.addColumn("Docente");

        String sql = "SELECT Id_materias, Carrera, Materias, Codigo, Modalidad, Docente "
            + "FROM base_estudiantes.materias ORDER BY Carrera, Materias";

        try (Connection con = Database.conectar()) {
            if (con == null) {
                return;
            }
            asegurarColumnaMateria(con);
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelo.addRow(new Object[] {
                        rs.getInt("Id_materias"),
                        rs.getString("Carrera"),
                        rs.getString("Materias"),
                        rs.getString("Codigo"),
                        rs.getString("Modalidad"),
                        rs.getString("Docente")
                    });
                }
            }
            TablaMaterias.setModel(modelo);
            ocultarColumnaId();
            mostrandoMaterias = true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar materias: " + e.getMessage());
        }
    }

    private void configurarEventos() {
        TablaMaterias.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (!mostrandoMaterias) {
                    return;
                }
                int fila = TablaMaterias.getSelectedRow();
                if (fila == -1) {
                    return;
                }
                int idMateria = Integer.parseInt(String.valueOf(TablaMaterias.getValueAt(fila, 0)));
                String materia = String.valueOf(TablaMaterias.getValueAt(fila, 2));
                if (modoNotas) {
                    cargarDetalleNotas(idMateria, materia);
                } else {
                    cargarDetalleAsistencia(idMateria, materia);
                }
            }
        });
    }

    private void cargarDetalleNotas(int idMateria, String materia) {
        DefaultTableModel modelo = new DefaultTableModel();
        modelo.addColumn("Materia");
        modelo.addColumn("Nota 1 /30");
        modelo.addColumn("Nota 2 /30");
        modelo.addColumn("Nota 3 /40");
        modelo.addColumn("Total");
        modelo.addColumn("%");
        modelo.addColumn("Estado");
        modelo.addColumn("Supletorio");
        modelo.addColumn("Resultado Final");

        try (Connection con = Database.conectar()) {
            if (con == null) {
                return;
            }
            asegurarTablaNotas(con);
            int idEstudiante = obtenerIdEstudiante(con);
            if (idEstudiante == -1) {
                TablaMaterias.setModel(modelo);
                JOptionPane.showMessageDialog(this, "No se encontró el perfil del estudiante.");
                return;
            }

            String sql = "SELECT nota1, nota2, nota3, sumtotal, promedio, status, supletorio "
                    + "FROM base_estudiantes.materia_notas WHERE id_notas = ? AND idmateria_notas = ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idEstudiante);
                ps.setInt(2, idMateria);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        double nota1 = rs.getDouble("nota1");
                        double nota2 = rs.getDouble("nota2");
                        double nota3 = rs.getDouble("nota3");
                        double total = nota1 + nota2 + nota3;
                        double supletorio = rs.getDouble("supletorio");
                        modelo.addRow(new Object[] {
                            materia,
                            nota1,
                            nota2,
                            nota3,
                            total,
                            total + "%",
                            calcularEstadoNotas(total),
                            supletorio,
                            calcularResultadoFinal(total, supletorio)
                        });
                    } else {
                        modelo.addRow(new Object[] {
                            materia, 0, 0, 0, 0, "0%", "Sin calificar", 0, "Sin calificar"
                        });
                    }
                }
            }
            TablaMaterias.setModel(modelo);
            mostrandoMaterias = false;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar notas de la materia: " + e.getMessage());
        }
    }

    private void asegurarTablaNotas(Connection con) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "CREATE TABLE IF NOT EXISTS base_estudiantes.materia_notas ("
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
                + "PRIMARY KEY (idmateria_notas, id_notas))")) {
            ps.executeUpdate();
        }
        asegurarColumnaNota(con, "docente", "ALTER TABLE base_estudiantes.materia_notas ADD COLUMN docente VARCHAR(100) NOT NULL DEFAULT ''");
        asegurarColumnaNota(con, "supletorio", "ALTER TABLE base_estudiantes.materia_notas ADD COLUMN supletorio DECIMAL(5,2) NULL DEFAULT 0");
    }

    private void asegurarColumnaNota(Connection con, String columna, String sqlAlter) throws SQLException {
        try (ResultSet columnas = con.getMetaData().getColumns("base_estudiantes", null, "materia_notas", columna)) {
            if (columnas.next()) {
                return;
            }
        }
        try (PreparedStatement ps = con.prepareStatement(sqlAlter)) {
            ps.executeUpdate();
        }
    }

    private String calcularEstadoNotas(double total) {
        if (total >= 70) {
            return "Aprobado";
        }
        if (total >= 40) {
            return "Supletorio";
        }
        return "Reprobado";
    }

    private String calcularResultadoFinal(double total, double supletorio) {
        if (total >= 70) {
            return "Aprobado";
        }
        if (total < 40) {
            return "Reprobado";
        }
        return supletorio >= 70 ? "Aprobado por supletorio" : "Reprobado en supletorio";
    }

    private void cargarDetalleAsistencia(int idMateria, String materia) {
        DefaultTableModel modelo = new DefaultTableModel();
        modelo.addColumn("Título de clase");
        modelo.addColumn("Fecha");
        modelo.addColumn("Asistencia");
        modelo.addColumn("Total");
        modelo.addColumn("%");
        modelo.addColumn("Estado");

        try (Connection con = Database.conectar()) {
            if (con == null) {
                return;
            }
            asegurarColumnaMateria(con);
            int idEstudiante = obtenerIdEstudiante(con);
            if (idEstudiante == -1) {
                TablaMaterias.setModel(modelo);
                JOptionPane.showMessageDialog(this, "No se encontró el perfil del estudiante.");
                return;
            }

            String filtroMateria = "%" + materia.toLowerCase() + "%";
            String sql = "SELECT nombre_clase, contenido, fecha, estado "
                + "FROM base_estudiantes.asistencias "
                + "WHERE LOWER(Asistenciascol) = LOWER(?) "
                + "AND (LOWER(nombre_clase) LIKE ? OR LOWER(contenido) LIKE ?) "
                + "ORDER BY CAST(orden AS UNSIGNED)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, estudiante);
                ps.setString(2, filtroMateria);
                ps.setString(3, filtroMateria);
                int presentes = 0;
                int totalClases = 0;
                java.util.List<Object[]> filas = new java.util.ArrayList<>();
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String estado = rs.getString("estado");
                        boolean asistio = "P".equalsIgnoreCase(estado);
                        if (asistio) {
                            presentes++;
                        }
                        totalClases++;
                        filas.add(new Object[] {
                            tituloClase(rs.getString("contenido"), rs.getString("nombre_clase")),
                            rs.getString("fecha"),
                            asistio ? "Asistió" : "No asistió"
                        });
                    }
                }
                int porcentaje = calcularPorcentajeValor(presentes, totalClases);
                String estadoFinal = calcularEstadoAcademico(porcentaje);
                for (Object[] filaClase : filas) {
                    modelo.addRow(new Object[] {
                        filaClase[0],
                        filaClase[1],
                        filaClase[2],
                        presentes + " / " + totalClases,
                        porcentaje + "%",
                        estadoFinal
                    });
                }
            }
            TablaMaterias.setModel(modelo);
            mostrandoMaterias = false;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar asistencias de la materia: " + e.getMessage());
        }
    }

    private int obtenerIdEstudiante(Connection con) throws SQLException {
        String filtro = "%" + estudiante + "%";
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT idUsuarios FROM base_estudiantes.usuarios "
                + "WHERE LOWER(rol)='estudiante' "
                + "AND (LOWER(CONCAT(nombre, ' ', apellidos)) LIKE ? OR LOWER(correo) LIKE ? OR LOWER(username) LIKE ?) "
                + "ORDER BY nombre, apellidos LIMIT 1")) {
            ps.setString(1, filtro);
            ps.setString(2, filtro);
            ps.setString(3, filtro);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("idUsuarios");
                }
            }
        }
        return -1;
    }

    private String tituloClase(String contenido, String nombreClase) {
        String tema = contenido == null ? "" : contenido.trim();
        if (!tema.isEmpty()) {
            return tema;
        }
        return nombreClase == null ? "" : nombreClase.trim();
    }

    private int calcularPorcentajeValor(int presentes, int totalClases) {
        int total = totalClases > 0 ? totalClases : 1;
        return (presentes * 100) / total;
    }

    private String calcularEstadoAcademico(int porcentaje) {
        return porcentaje >= 70 ? "Aprobado" : "Reprobado";
    }

    private void asegurarColumnaMateria(Connection con) throws SQLException {
        // Compatibilidad: la tabla nueva de asistencias ya no usa id_materia_asistencia.
    }

    private void ocultarColumnaId() {
        if (TablaMaterias.getColumnModel().getColumnCount() > 0) {
            TablaMaterias.getColumnModel().getColumn(0).setMinWidth(0);
            TablaMaterias.getColumnModel().getColumn(0).setMaxWidth(0);
            TablaMaterias.getColumnModel().getColumn(0).setPreferredWidth(0);
        }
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
        jScrollPane1 = new javax.swing.JScrollPane();
        TablaMaterias = new javax.swing.JTable();

        BG.setBackground(new java.awt.Color(204, 255, 255));

        TablaMaterias.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(TablaMaterias);

        javax.swing.GroupLayout BGLayout = new javax.swing.GroupLayout(BG);
        BG.setLayout(BGLayout);
        BGLayout.setHorizontalGroup(
            BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(BGLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 830, Short.MAX_VALUE)
                .addGap(24, 24, 24))
        );
        BGLayout.setVerticalGroup(
            BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(BGLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 570, Short.MAX_VALUE)
                .addGap(22, 22, 22))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(BG, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(BG, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

   


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel BG;
    private javax.swing.JTable TablaMaterias;
    private javax.swing.JScrollPane jScrollPane1;
    // End of variables declaration//GEN-END:variables
}
