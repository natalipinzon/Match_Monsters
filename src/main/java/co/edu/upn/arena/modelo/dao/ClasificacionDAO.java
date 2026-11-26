package co.edu.upn.arena.modelo.dao;

import co.edu.upn.arena.modelo.Clasificacion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ClasificacionDAO {

    public List<Clasificacion> calcularClasificacion() {

        List<Clasificacion> clasificacion = new ArrayList<>();

        String sqlEquipos = """
            SELECT id, nombre
            FROM equipos
            ORDER BY nombre
            """;

        String sqlPartidos = """
            SELECT equipo_local_id,
                   equipo_visitante_id,
                   goles_local,
                   goles_visitante
            FROM partidos
            WHERE estado = 'Finalizado'
            """;

        try (Connection conexion = ConexionBD.conectar()) {

            // Cargar todos los equipos.
            try (PreparedStatement sentenciaEquipos =
                    conexion.prepareStatement(sqlEquipos);
                 ResultSet resultadoEquipos =
                    sentenciaEquipos.executeQuery()) {

                while (resultadoEquipos.next()) {

                    int equipoId = resultadoEquipos.getInt("id");
                    String nombre = resultadoEquipos.getString("nombre");

                    clasificacion.add(
                        new Clasificacion(equipoId, nombre)
                    );
                }
            }

            // Procesar los partidos finalizados.
            try (PreparedStatement sentenciaPartidos =
                    conexion.prepareStatement(sqlPartidos);
                 ResultSet resultadoPartidos =
                    sentenciaPartidos.executeQuery()) {

                while (resultadoPartidos.next()) {

                    int localId = resultadoPartidos.getInt("equipo_local_id");
                    int visitanteId = resultadoPartidos.getInt("equipo_visitante_id");

                    int golesLocal = resultadoPartidos.getInt("goles_local");
                    int golesVisitante = resultadoPartidos.getInt("goles_visitante");

                    Clasificacion equipoLocal =
                        buscarEquipo(clasificacion, localId);

                    Clasificacion equipoVisitante =
                        buscarEquipo(clasificacion, visitanteId);

                    if (equipoLocal == null || equipoVisitante == null) {
                        continue;
                    }

                    if (golesLocal > golesVisitante) {

                        equipoLocal.registrarVictoria(
                            golesLocal, golesVisitante);
                        equipoVisitante.registrarDerrota(golesVisitante); // <-- Agrega golesVisitante aquí (línea 82)
                    } else if (golesLocal < golesVisitante) {

                        equipoLocal.registrarDerrota(golesLocal); // <-- Agrega golesLocal aquí (línea 85)
                        equipoVisitante.registrarVictoria(
                            golesVisitante, golesLocal
                        );

                    }


                }
            }

            // Ordenar por goles, diferencia de goles y goles a favor.
                        clasificacion.sort(
                Comparator.comparingInt(Clasificacion::getPuntos)
                    .reversed()
                    .thenComparing(Clasificacion::getNombreEquipo)
            );


            // Asignar posiciones.
            for (int i = 0; i < clasificacion.size(); i++) {
                clasificacion.get(i).setPosicion(i + 1);
            }

        } catch (SQLException e) {

            System.out.println(
                "Error al calcular clasificacion: " + e.getMessage()
            );
        }

        return clasificacion;
    }

    private Clasificacion buscarEquipo(
            List<Clasificacion> equipos, int equipoId) {

        for (Clasificacion equipo : equipos) {

            if (equipo.getEquipoId() == equipoId) {
                return equipo;
            }
        }

        return null;
    }
}
