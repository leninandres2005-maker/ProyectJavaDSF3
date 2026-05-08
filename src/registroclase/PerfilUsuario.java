package registroclase;

public class PerfilUsuario {

    private final int idPerfil;
    private final String username;
    private final String rol;
    private final String nombre;
    private final String apellidos;
    private final String correo;
    private final String titulo;
    private final String activo;
    private final String dni;
    private final String direccion;
    private final String edad;
    private final String fechaNacimiento;
    private final String ciudad;
    private final String pais;
    private final String telefono;
    private final byte[] foto;

    public PerfilUsuario(int idPerfil, String username, String rol, String nombre,
            String apellidos, String correo, String titulo, String activo,
            String dni, String direccion, String edad, String fechaNacimiento,
            String ciudad, String pais, String telefono, byte[] foto) {
        this.idPerfil = idPerfil;
        this.username = username;
        this.rol = rol;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.correo = correo;
        this.titulo = titulo;
        this.activo = activo;
        this.dni = dni;
        this.direccion = direccion;
        this.edad = edad;
        this.fechaNacimiento = fechaNacimiento;
        this.ciudad = ciudad;
        this.pais = pais;
        this.telefono = telefono;
        this.foto = foto;
    }

    public int getIdPerfil() {
        return idPerfil;
    }

    public String getUsername() {
        return username;
    }

    public String getRol() {
        return rol;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public String getCorreo() {
        return correo;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getActivo() {
        return activo;
    }

    public String getDni() {
        return dni;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getEdad() {
        return edad;
    }

    public String getFechaNacimiento() {
        return fechaNacimiento;
    }

    public String getCiudad() {
        return ciudad;
    }

    public String getPais() {
        return pais;
    }

    public String getTelefono() {
        return telefono;
    }

    public byte[] getFoto() {
        return foto;
    }
}
