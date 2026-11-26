package co.edu.upn.arena.modelo.dao;

import co.edu.upn.arena.modelo.Partido;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

public class PartidoDAO {

    // Registrar un partido
    public boolean registrar(Partido partido) {

        String sql = """
            INSERT INTO partidos (
                equipo_local_id,
                equipo_visitante_id,
                fecha,
                estado
            )
            VALUES (?, ?, ?, 'Programado')
            """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, partido.getEquipoLocalId());
            sentencia.setInt(2, partido.getEquipoVisitanteId());
            sentencia.setString(3, partido.getFecha().toString());

            return sentencia.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al registrar partido: " + e.getMessage());
            return false;
        }
    }

    // Consultar todos los partidos
    public List<Partido> listar() {

        List<Partido> partidos = new ArrayList<>();

        String sql = """
            SELECT p.id,
                   p.equipo_local_id,
                   p.equipo_visitante_id,
                   el.nombre AS equipo_local,
                   ev.nombre AS equipo_visitante,
                   p.fecha,
                   p.goles_local,
                   p.goles_visitante,
                   p.estado
            FROM partidos p
            INNER JOIN equipos el ON p.equipo_local_id = el.id
            INNER JOIN equipos ev ON p.equipo_visitante_id = ev.id
            ORDER BY p.fecha ASC
            """;
        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {

                Integer puntosLocal = resultado.getObject("goles_local") == null
                    ? null : resultado.getInt("goles_local");

                Integer puntosVisitante = resultado.getObject("goles_visitante") == null
                    ? null : resultado.getInt("goles_visitante");

                Partido partido = new Partido(
                    resultado.getInt("id"),
                    resultado.getInt("equipo_local_id"),
                    resultado.getInt("equipo_visitante_id"),
                    resultado.getString("equipo_local"),
                    resultado.getString("equipo_visitante"),
                    Date.valueOf(resultado.getString("fecha")).toLocalDate(),
                    puntosLocal,
                    puntosVisitante,
                    resultado.getString("estado")
                );

                partidos.add(partido);
            }

        } catch (SQLException e) {
            System.out.println("Error al consultar partidos: " + e.getMessage());
        }

        return partidos;
    }

    // Actualizar resultado solamente si el partido esta programado
    public boolean actualizarResultado(int id, int puntosLocal,
                                       int puntosVisitante) {

        String sql = """
            UPDATE partidos
            SET goles_local = ?,
                goles_visitante = ?,
                estado = 'Finalizado'
            WHERE id = ?
            AND estado = 'Programado'
            """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, puntosLocal);
            sentencia.setInt(2, puntosVisitante);
            sentencia.setInt(3, id);

            return sentencia.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar resultado: " + e.getMessage());
            return false;
        }
    }

    // Eliminar un partido
    public boolean eliminar(int id) {

        String sql = "DELETE FROM partidos WHERE id = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, id);

            return sentencia.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al eliminar partido: " + e.getMessage());
            return false;
        }
    }

    // Verificar si los dos equipos ya se enfrentaron en esa fecha
    public boolean existeEnfrentamiento(int equipoLocalId,
                                        int equipoVisitanteId,
                                        String fecha) {

        String sql = """
            SELECT COUNT(*)
            FROM partidos
            WHERE fecha = ?
            AND (
                (equipo_local_id = ? AND equipo_visitante_id = ?)
                OR
                (equipo_local_id = ? AND equipo_visitante_id = ?)
            )
            """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, fecha);
            sentencia.setInt(2, equipoLocalId);
            sentencia.setInt(3, equipoVisitanteId);
            sentencia.setInt(4, equipoVisitanteId);
            sentencia.setInt(5, equipoLocalId);

            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() && resultado.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error al verificar enfrentamiento: " + e.getMessage());
            return true;
        }
    }

    // Verificar si un equipo ya tiene un partido en una fecha determinada
    public boolean equipoTienePartidoEnFecha(int equipoId, String fecha) {

        String sql = """
            SELECT COUNT(*)
            FROM partidos
            WHERE fecha = ?
            AND (
                equipo_local_id = ?
                OR equipo_visitante_id = ?
            )
            """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, fecha);
            sentencia.setInt(2, equipoId);
            sentencia.setInt(3, equipoId);

            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() && resultado.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error al verificar disponibilidad del equipo: "
                    + e.getMessage());
            return true;
        }
    }
}
