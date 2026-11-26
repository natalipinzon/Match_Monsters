package co.edu.upn.arena.modelo;

public class Clasificacion {

    private int posicion;
    private int equipoId;
    private String nombreEquipo;

    private int partidosJugados;
    private int partidosGanados;
    private int partidosPerdidos;

    private int puntos;

    public Clasificacion(int equipoId, String nombreEquipo) {
        this.equipoId = equipoId;
        this.nombreEquipo = nombreEquipo;
    }

    public int getPosicion() {
        return posicion;
    }

    public void setPosicion(int posicion) {
        this.posicion = posicion;
    }

    public int getEquipoId() {
        return equipoId;
    }

    public String getNombreEquipo() {
        return nombreEquipo;
    }

    public int getPartidosJugados() {
        return partidosJugados;
    }

    public int getPartidosGanados() {
        return partidosGanados;
    }

    public int getPartidosPerdidos() {
        return partidosPerdidos;
    }

    public int getPuntos() {
        return puntos;
    }

    // --- AQUÍ ESTÁN LOS CAMBIOS ---

        public void registrarVictoria(int puntosFavor, int puntosContra) {
        partidosJugados++;
        partidosGanados++;
        this.puntos += puntosFavor; // Suma los goles anotados
    }

    public void registrarDerrota(int puntosFavor) {
        partidosJugados++;
        partidosPerdidos++;
        this.puntos += puntosFavor; // Suma los goles anotados aunque pierda
    }


    public void registrarEmpate(int puntosFavor) {
        partidosJugados++;
        this.puntos += puntosFavor; // Suma los goles si quedan empatados
    }
}
