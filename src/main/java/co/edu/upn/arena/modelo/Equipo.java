package co.edu.upn.arena.modelo;

public class Equipo {

    private int id;
    private String nombre;
    private String juego;

    // Constructor completo
    public Equipo(int id, String nombre, String juego) {
        this.id = id;
        this.nombre = nombre;
        this.juego = juego;
    }

    // Constructor para crear un equipo nuevo
    public Equipo(String nombre, String juego) {
        this.nombre = nombre;
        this.juego = juego;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getJuego() {
        return juego;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setJuego(String juego) {
        this.juego = juego;
    }

    // Mostrar el equipo en las listas de JavaFX
    @Override
    public String toString() {
        return nombre + " · " + juego;
    }
}
