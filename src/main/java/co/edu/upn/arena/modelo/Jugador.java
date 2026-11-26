package co.edu.upn.arena.modelo;

public class Jugador {

    private int id;
    private String nombre;
    private String correo;
    private String nickname;

    public Jugador(int id, String nombre, String correo, String nickname) {
        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
        this.nickname = nickname;
    }

    public Jugador(String nombre, String correo, String nickname) {
        this.nombre = nombre;
        this.correo = correo;
        this.nickname = nickname;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public String getNickname() {
        return nickname;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }
    @Override
    public String toString() {
    return nombre + " (" + nickname + ")";
}
}
