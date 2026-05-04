/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package DashboardDocente;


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
public class PanelMisMaterias extends javax.swing.JPanel {

    /**
     * Creates new form PanelMate
     */
    

    private final String docente;
    private final List<Integer> idsEstudiantesNotas = new ArrayList<>();
    private boolean mostrandoMaterias = true;
    private boolean cargandoNotas = false;
    private int idMateriaActual = -1;
    private String materiaActual = "";
    private String docenteActual = "";

    public PanelMisMaterias() {
        this("docente");
    }

    public PanelMisMaterias(String docente) {
        this.docente = docente == null ? "" : docente.trim();
        initComponents();
        cargarTabla();
        configurarEventos();
    }

    private void cargarTabla() {
        DefaultTableModel modelo = new DefaultTableModel();
        modelo.addColumn("ID");
        modelo.addColumn("Carrera");
        modelo.addColumn("Materia");
        modelo.addColumn("Codigo");
        modelo.addColumn("Modalidad");
        modelo.addColumn("Docente");

        String sql = "SELECT Id_materias, Carrera, Materias, Codigo, Modalidad, Docente "
            + "FROM base_estudiantes.materias ORDER BY Carrera, Materias";

        try (Connection con = Database.conectar();
             PreparedStatement ps = con != null ? con.prepareStatement(sql) : null;
             ResultSet rs = ps != null ? ps.executeQuery() : null) {
            if (con == null || ps == null || rs == null) {
                return;
            }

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
                String docenteMateria = String.valueOf(TablaMaterias.getValueAt(fila, 5));
                cargarNotasMateria(idMateria, materia, docenteMateria);
            }
        });
    }

    private void cargarNotasMateria(int idMateria, String materia, String docenteMateria) {
        idMateriaActual = idMateria;
        materiaActual = materia;
        docenteActual = docenteMateria;
        idsEstudiantesNotas.clear();
        cargandoNotas = true;

        DefaultTableModel modelo = new DefaultTableModel(
                new Object[] {"ID", "Estudiante", "Email", "Nota 1 /30", "Nota 2 /30",
                    "Nota 3 /40", "Total", "%", "Estado", "Supletorio", "Resultado Final"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column >= 3 && column <= 5 || column == 9;
            }
        };

        try (Connection con = Database.conectar()) {
            if (con == null) {
                return;
            }
            asegurarTablaNotas(con);
            String sql = "SELECT u.idUsuarios, u.nombre, u.apellidos, COALESCE(NULLIF(u.correo, ''), u.username) AS correo, "
                    + "n.nota1, n.nota2, n.nota3, n.supletorio "
                    + "FROM base_estudiantes.usuarios u "
                    + "LEFT JOIN base_estudiantes.materia_notas n "
                    + "ON n.id_notas = u.idUsuarios AND n.idmateria_notas = ? "
                    + "WHERE LOWER(u.rol)='estudiante' "
                    + "ORDER BY u.nombre, u.apellidos";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idMateria);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int idEstudiante = rs.getInt("idUsuarios");
                        idsEstudiantesNotas.add(idEstudiante);
                        double nota1 = rs.getDouble("nota1");
                        double nota2 = rs.getDouble("nota2");
                        double nota3 = rs.getDouble("nota3");
                        double supletorio = rs.getDouble("supletorio");
                        double total = nota1 + nota2 + nota3;
                        modelo.addRow(new Object[] {
                            idEstudiante,
                            construirNombreCompleto(rs.getString("nombre"), rs.getString("apellidos")),
                            rs.getString("correo"),
                            nota1,
                            nota2,
                            nota3,
                            total,
                            total + "%",
                            calcularEstado(total),
                            supletorio,
                            calcularResultadoFinal(total, supletorio)
                        });
                    }
                }
            }
            TablaMaterias.setModel(modelo);
            ocultarColumnaId();
            mostrandoMaterias = false;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar notas: " + e.getMessage());
        } finally {
            cargandoNotas = false;
        }

        modelo.addTableModelListener(e -> {
            if (cargandoNotas || e.getType() != javax.swing.event.TableModelEvent.UPDATE) {
                return;
            }
            int fila = e.getFirstRow();
            int columna = e.getColumn();
            if (fila < 0 || columna < 3 || columna > 9 || columna == 6 || columna == 7 || columna == 8) {
                return;
            }
            actualizarFilaNota(modelo, fila, columna);
        });
    }

    private void actualizarFilaNota(DefaultTableModel modelo, int fila, int columna) {
        double maximo = columna == 3 || columna == 4 ? 30 : columna == 5 ? 40 : 100;
        double valor = leerNota(modelo.getValueAt(fila, columna));
        if (valor < 0 || valor > maximo) {
            JOptionPane.showMessageDialog(this, "La nota no puede ser menor a 0 ni mayor a " + maximo + ".");
            valor = Math.max(0, Math.min(valor, maximo));
            modelo.setValueAt(valor, fila, columna);
            return;
        }

        double nota1 = leerNota(modelo.getValueAt(fila, 3));
        double nota2 = leerNota(modelo.getValueAt(fila, 4));
        double nota3 = leerNota(modelo.getValueAt(fila, 5));
        double supletorio = leerNota(modelo.getValueAt(fila, 9));
        double total = nota1 + nota2 + nota3;

        cargandoNotas = true;
        modelo.setValueAt(total, fila, 6);
        modelo.setValueAt(total + "%", fila, 7);
        modelo.setValueAt(calcularEstado(total), fila, 8);
        modelo.setValueAt(calcularResultadoFinal(total, supletorio), fila, 10);
        cargandoNotas = false;

        guardarNota(fila, nota1, nota2, nota3, total, supletorio);
    }

    private void guardarNota(int fila, double nota1, double nota2, double nota3, double total, double supletorio) {
        if (fila >= idsEstudiantesNotas.size()) {
            return;
        }
        int idEstudiante = idsEstudiantesNotas.get(fila);
        String nombre = String.valueOf(TablaMaterias.getValueAt(fila, 1));
        String sql = "INSERT INTO base_estudiantes.materia_notas "
                + "(idmateria_notas, materia, docente, id_notas, nota1, nota2, nota3, sumtotal, promedio, status, supletorio) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?,?) "
                + "ON DUPLICATE KEY UPDATE materia=VALUES(materia), docente=VALUES(docente), "
                + "nota1=VALUES(nota1), nota2=VALUES(nota2), nota3=VALUES(nota3), sumtotal=VALUES(sumtotal), "
                + "promedio=VALUES(promedio), status=VALUES(status), supletorio=VALUES(supletorio)";

        try (Connection con = Database.conectar();
             PreparedStatement ps = con != null ? con.prepareStatement(sql) : null) {
            if (con == null || ps == null) {
                return;
            }
            ps.setInt(1, idMateriaActual);
            ps.setString(2, materiaActual);
            ps.setString(3, docenteActual);
            ps.setInt(4, idEstudiante);
            ps.setDouble(5, nota1);
            ps.setDouble(6, nota2);
            ps.setDouble(7, nota3);
            ps.setDouble(8, total);
            ps.setDouble(9, total);
            ps.setString(10, calcularEstado(total));
            ps.setDouble(11, supletorio);
            ps.executeUpdate();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al guardar nota: " + e.getMessage());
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
        asegurarColumna(con, "docente", "ALTER TABLE base_estudiantes.materia_notas ADD COLUMN docente VARCHAR(100) NOT NULL DEFAULT ''");
        asegurarColumna(con, "supletorio", "ALTER TABLE base_estudiantes.materia_notas ADD COLUMN supletorio DECIMAL(5,2) NULL DEFAULT 0");
    }

    private void asegurarColumna(Connection con, String columna, String sqlAlter) throws SQLException {
        try (ResultSet columnas = con.getMetaData().getColumns("base_estudiantes", null, "materia_notas", columna)) {
            if (columnas.next()) {
                return;
            }
        }
        try (PreparedStatement ps = con.prepareStatement(sqlAlter)) {
            ps.executeUpdate();
        }
    }

    private double leerNota(Object valor) {
        try {
            return Double.parseDouble(String.valueOf(valor).trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String calcularEstado(double total) {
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

    private String construirNombreCompleto(String nombre, String apellido) {
        String n = nombre == null ? "" : nombre.trim();
        String a = apellido == null ? "" : apellido.trim();
        return (n + " " + a).trim();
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
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 874, Short.MAX_VALUE)
                .addContainerGap())
        );
        BGLayout.setVerticalGroup(
            BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 599, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(BG, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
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
