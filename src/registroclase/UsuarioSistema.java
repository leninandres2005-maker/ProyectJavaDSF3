package registroclase;

public class UsuarioSistema {

    private final String username;
    private final String rol;

    public UsuarioSistema(String username, String rol) {
        this.username = username;
        this.rol = rol;
    }

    public String getUsername() {
        return username;
    }

    public String getRol() {
        return rol;
    }
}
