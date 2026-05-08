/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package DashboardDocente;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.BorderFactory;
import javax.swing.border.LineBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.imageio.ImageIO;
import registroclase.PerfilDAO;
import registroclase.PerfilUsuario;

/**
 *
 * @author Landr
 */
public class Perfil extends javax.swing.JPanel {

    private final PerfilDAO perfilDAO = new PerfilDAO();
    private String usernameActual;
    private String rolActual;
    private byte[] fotoActual;
    private final JTextField txtUsuario = new JTextField();
    private final JTextField txtEstado = new JTextField();
    private final JTextField txtDni = new JTextField();
    private final JTextField txtDireccion = new JTextField();
    private final JTextField txtEdad = new JTextField();
    private final JTextField txtFechaNacimiento = new JTextField();
    private final JTextField txtCiudad = new JTextField();
    private final JTextField txtPais = new JTextField();
    private final JTextField txtTelefono = new JTextField();

    /**
     * Creates new form PanelMate
     */
    public Perfil() {
        this("docente", "Docente");
    }

    public Perfil(String username, String rol) {
        this.usernameActual = username;
        this.rolActual = rol;
        initComponents();
        configurarVista();
        cargarPerfil();
    }

    private void configurarVista() {
        BG.removeAll();
        BG.setLayout(new BorderLayout(12, 12));
        BG.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        text.setPreferredSize(new Dimension(0, 60));
        BG.add(text, BorderLayout.NORTH);

        FotoPerfil.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        FotoPerfil.setVerticalAlignment(javax.swing.SwingConstants.CENTER);
        FotoPerfil.setBorder(new LineBorder(new Color(102, 153, 255), 2, true));
        FotoPerfil.setPreferredSize(new Dimension(280, 220));
        jTextField5.setEditable(false);
        txtUsuario.setEditable(false);
        txtEstado.setEditable(false);
        Actualizar.addActionListener(this::ActualizarActionPerformed);

        JPanel fotoPanel = new JPanel(new BorderLayout(0, 10));
        fotoPanel.setBackground(BG.getBackground());
        fotoPanel.setPreferredSize(new Dimension(330, 280));
        fotoPanel.add(FotoPerfil, BorderLayout.CENTER);
        fotoPanel.add(SubirFoto, BorderLayout.SOUTH);

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBackground(BG.getBackground());
        int fila = 0;
        agregarCampo(formulario, fila++, "Usuario:", txtUsuario, false);
        agregarCampo(formulario, fila++, "Correo:", jTextField1, true);
        agregarCampo(formulario, fila++, "Nombre:", jTextField2, true);
        agregarCampo(formulario, fila++, "Apellidos:", jTextField3, true);
        agregarCampo(formulario, fila++, "Titulo:", jTextField4, true);
        agregarCampo(formulario, fila++, "DNI:", txtDni, true);
        agregarCampo(formulario, fila++, "Direccion:", txtDireccion, true);
        agregarCampo(formulario, fila++, "Edad:", txtEdad, true);
        agregarCampo(formulario, fila++, "Fecha nacimiento:", txtFechaNacimiento, true);
        agregarCampo(formulario, fila++, "Ciudad:", txtCiudad, true);
        agregarCampo(formulario, fila++, "Pais:", txtPais, true);
        agregarCampo(formulario, fila++, "Telefono:", txtTelefono, true);
        agregarCampo(formulario, fila++, "Rol:", jTextField5, false);
        agregarCampo(formulario, fila, "Activo:", txtEstado, false);

        JPanel cuerpo = new JPanel(new BorderLayout(28, 8));
        cuerpo.setBackground(BG.getBackground());
        cuerpo.add(fotoPanel, BorderLayout.WEST);
        cuerpo.add(formulario, BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(cuerpo);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        BG.add(scroll, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new BorderLayout(0, 10));
        acciones.setBackground(BG.getBackground());
        acciones.add(text6, BorderLayout.NORTH);
        Actualizar.setPreferredSize(new Dimension(0, 48));
        acciones.add(Actualizar, BorderLayout.SOUTH);
        BG.add(acciones, BorderLayout.SOUTH);

        BG.revalidate();
        BG.repaint();
    }

    private void agregarCampo(JPanel panel, int fila, String etiqueta, JTextField campo, boolean editable) {
        JLabel label = new JLabel(etiqueta);
        label.setFont(new java.awt.Font("Segoe UI", 1, 18));
        campo.setEditable(editable);
        campo.setPreferredSize(new Dimension(420, 28));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.insets = new Insets(5, 0, 5, 14);
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(label, gbc);

        gbc = new GridBagConstraints();
        gbc.gridx = 1;
        gbc.gridy = fila;
        gbc.insets = new Insets(5, 0, 5, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        panel.add(campo, gbc);
    }

    private void cargarPerfil() {
        PerfilUsuario perfil = perfilDAO.cargarPerfil(usernameActual, rolActual);
        if (perfil == null) {
            txtUsuario.setText(usernameActual);
            jTextField1.setText(usernameActual);
            jTextField5.setText(rolActual);
            txtEstado.setText("");
            limpiarCamposAdministrados();
            mostrarFoto(null);
            text6.setText("No se encontró información del perfil.");
            return;
        }
        usernameActual = perfil.getUsername();
        rolActual = perfil.getRol();
        fotoActual = perfil.getFoto();
        txtUsuario.setText(usernameActual);
        jTextField1.setText(valor(perfil.getCorreo(), usernameActual));
        jTextField2.setText(valor(perfil.getNombre(), ""));
        jTextField3.setText(valor(perfil.getApellidos(), ""));
        jTextField4.setText(valor(perfil.getTitulo(), rolActual));
        txtDni.setText(valor(perfil.getDni(), ""));
        txtDireccion.setText(valor(perfil.getDireccion(), ""));
        txtEdad.setText(valor(perfil.getEdad(), ""));
        txtFechaNacimiento.setText(valor(perfil.getFechaNacimiento(), ""));
        txtCiudad.setText(valor(perfil.getCiudad(), ""));
        txtPais.setText(valor(perfil.getPais(), ""));
        txtTelefono.setText(valor(perfil.getTelefono(), ""));
        jTextField5.setText(rolActual);
        txtEstado.setText(valor(perfil.getActivo(), ""));
        text6.setText("Perfil vinculado al ID " + perfil.getIdPerfil() + " de " + rolActual.toLowerCase() + ".");
        mostrarFoto(fotoActual);
    }

    private void limpiarCamposAdministrados() {
        txtDni.setText("");
        txtDireccion.setText("");
        txtEdad.setText("");
        txtFechaNacimiento.setText("");
        txtCiudad.setText("");
        txtPais.setText("");
        txtTelefono.setText("");
    }

    private String valor(String texto, String porDefecto) {
        return texto == null || texto.trim().isEmpty() ? porDefecto : texto.trim();
    }

    private void mostrarFoto(byte[] foto) {
        if (foto == null || foto.length == 0) {
            FotoPerfil.setIcon(null);
            FotoPerfil.setText("Sin foto");
            return;
        }
        ImageIcon imagen = new ImageIcon(foto);
        Icon icono = new ImageIcon(imagen.getImage().getScaledInstance(
                Math.max(FotoPerfil.getWidth(), 134),
                Math.max(FotoPerfil.getHeight(), 156),
                Image.SCALE_SMOOTH));
        FotoPerfil.setText("");
        FotoPerfil.setIcon(icono);
    }

    private void ActualizarActionPerformed(java.awt.event.ActionEvent evt) {
        String correo = jTextField1.getText().trim();
        String nombre = jTextField2.getText().trim();
        String apellidos = jTextField3.getText().trim();
        String titulo = jTextField4.getText().trim();
        String dni = txtDni.getText().trim();
        String direccion = txtDireccion.getText().trim();
        String edad = txtEdad.getText().trim();
        String fechaNacimiento = txtFechaNacimiento.getText().trim();
        String ciudad = txtCiudad.getText().trim();
        String pais = txtPais.getText().trim();
        String telefono = txtTelefono.getText().trim();

        if (correo.isEmpty() || nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Correo y nombre son obligatorios para guardar el perfil.");
            return;
        }

        if ("Estudiante".equalsIgnoreCase(rolActual) && apellidos.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "El estudiante debe tener nombre y apellidos.");
            return;
        }

        if (!edad.isEmpty() && !edad.matches("\\d+")) {
            JOptionPane.showMessageDialog(this, "Edad debe ser un numero entero.");
            return;
        }

        if (!fechaNacimiento.isEmpty() && !fechaValida(fechaNacimiento)) {
            JOptionPane.showMessageDialog(this, "Fecha nacimiento debe tener formato yyyy-MM-dd.");
            return;
        }

        boolean actualizado = perfilDAO.actualizarPerfil(
                usernameActual, rolActual, nombre, apellidos, correo, titulo,
                dni, direccion, edad, fechaNacimiento, ciudad, pais, telefono, fotoActual);
        if (!actualizado) {
            String detalle = perfilDAO.getUltimoError();
            JOptionPane.showMessageDialog(this,
                    detalle == null || detalle.isBlank()
                            ? "No se pudo actualizar el perfil."
                            : "No se pudo actualizar el perfil:\n" + detalle);
            return;
        }

        JOptionPane.showMessageDialog(this, "Perfil actualizado correctamente.");
        cargarPerfil();
    }

    private boolean fechaValida(String fecha) {
        try {
            LocalDate.parse(fecha.length() >= 10 ? fecha.substring(0, 10) : fecha);
            return true;
        } catch (DateTimeParseException e) {
            return false;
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
        text = new javax.swing.JLabel();
        text1 = new javax.swing.JLabel();
        text2 = new javax.swing.JLabel();
        text3 = new javax.swing.JLabel();
        text4 = new javax.swing.JLabel();
        text5 = new javax.swing.JLabel();
        text6 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jTextField2 = new javax.swing.JTextField();
        jTextField3 = new javax.swing.JTextField();
        jTextField4 = new javax.swing.JTextField();
        jTextField5 = new javax.swing.JTextField();
        FotoPerfil = new javax.swing.JLabel();
        SubirFoto = new javax.swing.JButton();
        Actualizar = new javax.swing.JButton();

        BG.setBackground(new java.awt.Color(153, 204, 255));

        text.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        text.setText("Datos Personales");
        text.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 12), new java.awt.Color(255, 255, 255))); // NOI18N
        text.setFocusable(false);
        text.setHorizontalTextPosition(javax.swing.SwingConstants.LEADING);
        text.setIconTextGap(70);

        text1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        text1.setText("Correo");

        text2.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        text2.setText("Rol");

        text3.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        text3.setText("Nombre:");

        text4.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        text4.setText("Apellidos");

        text5.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        text5.setText("Titulo");

        text6.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N

        FotoPerfil.setText("Perfil");

        SubirFoto.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        SubirFoto.setText("Subir foto");
        SubirFoto.addActionListener(this::SubirFotoActionPerformed);

        Actualizar.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        Actualizar.setText("Actualizar informacion");

        javax.swing.GroupLayout BGLayout = new javax.swing.GroupLayout(BG);
        BG.setLayout(BGLayout);
        BGLayout.setHorizontalGroup(
            BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, BGLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(text6, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(757, 757, 757))
            .addGroup(BGLayout.createSequentialGroup()
                .addGroup(BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(BGLayout.createSequentialGroup()
                        .addGroup(BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, BGLayout.createSequentialGroup()
                                .addGap(91, 91, 91)
                                .addComponent(text2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGap(11, 11, 11))
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, BGLayout.createSequentialGroup()
                                .addGap(83, 83, 83)
                                .addGroup(BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(text4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(text5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                            .addGroup(BGLayout.createSequentialGroup()
                                .addGap(83, 83, 83)
                                .addGroup(BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(BGLayout.createSequentialGroup()
                                        .addComponent(text1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addGap(19, 19, 19))
                                    .addComponent(text3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                        .addGap(36, 36, 36)
                        .addGroup(BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jTextField4)
                            .addComponent(jTextField1)
                            .addComponent(jTextField2)
                            .addComponent(jTextField3)
                            .addComponent(jTextField5)))
                    .addGroup(BGLayout.createSequentialGroup()
                        .addGap(83, 83, 83)
                        .addComponent(FotoPerfil, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(66, 66, 66)
                        .addComponent(SubirFoto, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(262, 262, 262))
                    .addGroup(BGLayout.createSequentialGroup()
                        .addGap(315, 315, 315)
                        .addComponent(Actualizar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(144, 144, 144)))
                .addGap(227, 227, 227))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, BGLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(text, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        BGLayout.setVerticalGroup(
            BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(BGLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(text, javax.swing.GroupLayout.PREFERRED_SIZE, 67, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(BGLayout.createSequentialGroup()
                        .addComponent(FotoPerfil, javax.swing.GroupLayout.DEFAULT_SIZE, 159, Short.MAX_VALUE)
                        .addGap(3, 3, 3))
                    .addGroup(BGLayout.createSequentialGroup()
                        .addGap(133, 133, 133)
                        .addComponent(SubirFoto, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGroup(BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(text1)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(25, 25, 25)
                .addGroup(BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(text3)
                    .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(text4)
                    .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(text5)
                    .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(BGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(text2)
                    .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(text6)
                .addGap(88, 88, 88)
                .addComponent(Actualizar, javax.swing.GroupLayout.PREFERRED_SIZE, 3, Short.MAX_VALUE)
                .addGap(92, 92, 92))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(BG, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(BG, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(29, 29, 29))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void SubirFotoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_SubirFotoActionPerformed
        JFileChooser archivo = new JFileChooser();
        archivo.setDialogTitle("Seleccionar Foto de Perfil");
        archivo.setFileFilter(new FileNameExtensionFilter("JPG, PNG & GIF", "jpg", "png", "gif"));

        int s = archivo.showOpenDialog(this);
        if (s != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File seleccionado = archivo.getSelectedFile();
        try {
            fotoActual = prepararFotoPerfil(seleccionado);
            mostrarFoto(fotoActual);
            text6.setText("Foto lista para guardarse en la base de datos.");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo leer la imagen seleccionada: " + e.getMessage());
        }
    }//GEN-LAST:event_SubirFotoActionPerformed

    private byte[] prepararFotoPerfil(File archivo) throws IOException {
        BufferedImage original = ImageIO.read(archivo);
        if (original == null) {
            return Files.readAllBytes(archivo.toPath());
        }

        int maximo = 600;
        double escala = Math.min(1.0, Math.min(
                (double) maximo / original.getWidth(),
                (double) maximo / original.getHeight()));
        int ancho = Math.max(1, (int) Math.round(original.getWidth() * escala));
        int alto = Math.max(1, (int) Math.round(original.getHeight() * escala));

        BufferedImage reducida = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = reducida.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, ancho, alto);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(original, 0, 0, ancho, alto, null);
        g.dispose();

        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        ImageIO.write(reducida, "jpg", salida);
        return salida.toByteArray();
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton Actualizar;
    private javax.swing.JPanel BG;
    private javax.swing.JLabel FotoPerfil;
    private javax.swing.JButton SubirFoto;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField4;
    private javax.swing.JTextField jTextField5;
    private javax.swing.JLabel text;
    private javax.swing.JLabel text1;
    private javax.swing.JLabel text2;
    private javax.swing.JLabel text3;
    private javax.swing.JLabel text4;
    private javax.swing.JLabel text5;
    private javax.swing.JLabel text6;
    // End of variables declaration//GEN-END:variables
}
