package co.edu.upn.arena.modelo;

import java.time.LocalDate;

public class Partido {

    private int id;
    private int equipoLocalId;
    private int equipoVisitanteId;
    private String equipoLocal;
    private String equipoVisitante;
    private LocalDate fecha;
    private Integer puntosLocal;
    private Integer puntosVisitante;
    private String estado;

    public Partido(int id, int equipoLocalId, int equipoVisitanteId,
                   String equipoLocal, String equipoVisitante,
                   LocalDate fecha, Integer puntosLocal,
                   Integer puntosVisitante, String estado) {
        this.id = id;
        this.equipoLocalId = equipoLocalId;
        this.equipoVisitanteId = equipoVisitanteId;
        this.equipoLocal = equipoLocal;
        this.equipoVisitante = equipoVisitante;
        this.fecha = fecha;
        this.puntosLocal = puntosLocal;
        this.puntosVisitante = puntosVisitante;
        this.estado = estado;
    }

    public int getId() {
        return id;
    }

    public int getEquipoLocalId() {
        return equipoLocalId;
    }

    public int getEquipoVisitanteId() {
        return equipoVisitanteId;
    }

    public String getEquipoLocal() {
        return equipoLocal;
    }

    public String getEquipoVisitante() {
        return equipoVisitante;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public Integer getPuntosLocal() {
        return puntosLocal;
    }

    public Integer getPuntosVisitante() {
        return puntosVisitante;
    }

    public String getEstado() {
        return estado;
    }

    public void setPuntosLocal(Integer puntosLocal) {
        this.puntosLocal = puntosLocal;
    }

    public void setPuntosVisitante(Integer puntosVisitante) {
        this.puntosVisitante = puntosVisitante;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
