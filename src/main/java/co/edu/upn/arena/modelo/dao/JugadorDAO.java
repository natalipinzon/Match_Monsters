
package co.edu.upn.arena.modelo.dao;

import co.edu.upn.arena.modelo.Jugador;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

public class JugadorDAO {

    // Registrar un jugador
    public boolean registrar(Jugador jugador) {

        String sql = """
            INSERT INTO jugadores (nombre, correo, nickname)
            VALUES (?, ?, ?)
            """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, jugador.getNombre());
            sentencia.setString(2, jugador.getCorreo());
            sentencia.setString(3, jugador.getNickname());

            sentencia.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.out.println("Error al registrar jugador: " + e.getMessage());
            return false;
        }
    }

    // Consultar todos los jugadores
    public List<Jugador> listar() {

        List<Jugador> jugadores = new ArrayList<>();

        String sql = """
            SELECT * FROM jugadores
            ORDER BY id DESC
            """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {

                Jugador jugador = new Jugador(
                    resultado.getInt("id"),
                    resultado.getString("nombre"),
                    resultado.getString("correo"),
                    resultado.getString("nickname")
                );

                jugadores.add(jugador);
            }

        } catch (SQLException e) {
            System.out.println("Error al consultar jugadores: " + e.getMessage());
        }

        return jugadores;
    }

    // Actualizar un jugador
    public boolean actualizar(Jugador jugador) {

        String sql = """
            UPDATE jugadores
            SET nombre = ?, correo = ?, nickname = ?
            WHERE id = ?
            """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, jugador.getNombre());
            sentencia.setString(2, jugador.getCorreo());
            sentencia.setString(3, jugador.getNickname());
            sentencia.setInt(4, jugador.getId());

            return sentencia.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar jugador: " + e.getMessage());
            return false;
        }
    }

    // Verificar si un jugador pertenece a un equipo
    public boolean perteneceAEquipo(int jugadorId) {

        String sql = """
            SELECT equipo_id
            FROM jugadores
            WHERE id = ?
            """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, jugadorId);

            try (ResultSet resultado = sentencia.executeQuery()) {

                return resultado.next() && resultado.getInt("equipo_id") != 0;
            }

        } catch (SQLException e) {
            System.out.println("Error al verificar equipo del jugador: " + e.getMessage());
            return false;
        }
    }

    // Eliminar un jugador únicamente si no pertenece a un equipo
    public boolean eliminar(int id) {

        String sql = """
            DELETE FROM jugadores
            WHERE id = ?
              AND equipo_id = 0
            """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, id);

            return sentencia.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al eliminar jugador: " + e.getMessage());
            return false;
        }
    }

    // Consultar jugadores que todavía no pertenecen a un equipo
    public List<Jugador> listarSinEquipo() {

        List<Jugador> jugadores = new ArrayList<>();

        String sql = """
            SELECT id, nombre, correo, nickname
            FROM jugadores
            WHERE equipo_id = 0
            ORDER BY nombre ASC
            """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {

                Jugador jugador = new Jugador(
                    resultado.getInt("id"),
                    resultado.getString("nombre"),
                    resultado.getString("correo"),
                    resultado.getString("nickname")
                );

                jugadores.add(jugador);
            }

        } catch (SQLException e) {
            System.out.println("Error al consultar jugadores sin equipo: " + e.getMessage());
        }

        return jugadores;
    }

    // Consultar jugadores pertenecientes a un equipo
    public List<Jugador> listarPorEquipo(int equipoId) {

        List<Jugador> jugadores = new ArrayList<>();

        String sql = """
            SELECT id, nombre, correo, nickname
            FROM jugadores
            WHERE equipo_id = ?
            ORDER BY nombre ASC
            """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, equipoId);

            try (ResultSet resultado = sentencia.executeQuery()) {

                while (resultado.next()) {

                    Jugador jugador = new Jugador(
                        resultado.getInt("id"),
                        resultado.getString("nombre"),
                        resultado.getString("correo"),
                        resultado.getString("nickname")
                    );

                    jugadores.add(jugador);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al consultar integrantes del equipo: " + e.getMessage());
        }

        return jugadores;
    }

    // Asignar o retirar un jugador de un equipo
    public boolean asignarEquipo(int jugadorId, int equipoId) {

        String sqlConsultarJugador = """
            SELECT equipo_id
            FROM jugadores
            WHERE id = ?
            """;

        String sqlConsultarEquipo = """
            SELECT COUNT(*)
            FROM equipos
            WHERE id = ?
            """;

        String sqlContarIntegrantes = """
            SELECT COUNT(*)
            FROM jugadores
            WHERE equipo_id = ?
            """;

        String sqlActualizar = """
            UPDATE jugadores
            SET equipo_id = ?
            WHERE id = ?
            """;

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {

                int equipoActual;

                // Verificar que el jugador exista
                try (PreparedStatement sentencia =
                        conexion.prepareStatement(sqlConsultarJugador)) {

                    sentencia.setInt(1, jugadorId);

                    try (ResultSet resultado = sentencia.executeQuery()) {

                        if (!resultado.next()) {
                            conexion.rollback();
                            return false;
                        }

                        equipoActual = resultado.getInt("equipo_id");
                    }
                }

                // Retirar al jugador de su equipo
                if (equipoId == 0) {

                    try (PreparedStatement sentencia =
                            conexion.prepareStatement(sqlActualizar)) {

                        sentencia.setInt(1, 0);
                        sentencia.setInt(2, jugadorId);

                        boolean actualizado = sentencia.executeUpdate() > 0;

                        if (actualizado) {
                            conexion.commit();
                            return true;
                        }

                        conexion.rollback();
                        return false;
                    }
                }

                // Evitar asignar el jugador a otro equipo
                if (equipoActual != 0 && equipoActual != equipoId) {
                    conexion.rollback();
                    return false;
                }

                // Evitar duplicar la asignación
                if (equipoActual == equipoId) {
                    conexion.commit();
                    return true;
                }

                // Verificar que el equipo exista
                try (PreparedStatement sentencia =
                        conexion.prepareStatement(sqlConsultarEquipo)) {

                    sentencia.setInt(1, equipoId);

                    try (ResultSet resultado = sentencia.executeQuery()) {

                        if (!resultado.next() || resultado.getInt(1) == 0) {
                            conexion.rollback();
                            return false;
                        }
                    }
                }

                // Verificar el límite de cinco integrantes
                try (PreparedStatement sentencia =
                        conexion.prepareStatement(sqlContarIntegrantes)) {

                    sentencia.setInt(1, equipoId);

                    try (ResultSet resultado = sentencia.executeQuery()) {

                        if (resultado.next() && resultado.getInt(1) >= 5) {
                            conexion.rollback();
                            return false;
                        }
                    }
                }

                // Asignar el jugador al equipo
                try (PreparedStatement sentencia =
                        conexion.prepareStatement(sqlActualizar)) {

                    sentencia.setInt(1, equipoId);
                    sentencia.setInt(2, jugadorId);

                    if (sentencia.executeUpdate() > 0) {
                        conexion.commit();
                        return true;
                    }
                }

                conexion.rollback();
                return false;

            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("Error al asignar jugador al equipo: " + e.getMessage());
            return false;
        }
    }
}
