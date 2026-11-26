
package co.edu.upn.arena.modelo.dao;

import co.edu.upn.arena.modelo.Equipo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

public class EquipoDAO {

    // Registrar un equipo
    public boolean registrar(Equipo equipo) {

        String sql = """
            INSERT INTO equipos (nombre, juego)
            VALUES (?, ?)
            """;

        try (Connection conn = ConexionBD.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, equipo.getNombre());
            stmt.setString(2, equipo.getJuego());

            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Listar todos los equipos
    public List<Equipo> listar() {

        List<Equipo> equipos = new ArrayList<>();

        String sql = """
            SELECT id, nombre, juego
            FROM equipos
            ORDER BY nombre
            """;

        try (Connection conn = ConexionBD.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                Equipo equipo = new Equipo(
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getString("juego")
                );

                equipos.add(equipo);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return equipos;
    }

    // Actualizar un equipo
    public boolean actualizar(Equipo equipo) {

        String sql = """
            UPDATE equipos
            SET nombre = ?, juego = ?
            WHERE id = ?
            """;

        try (Connection conn = ConexionBD.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, equipo.getNombre());
            stmt.setString(2, equipo.getJuego());
            stmt.setInt(3, equipo.getId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Verificar si un equipo tiene partidos registrados
    public boolean tienePartidos(int id) {

        String sql = """
            SELECT COUNT(*)
            FROM partidos
            WHERE equipo_local_id = ?
               OR equipo_visitante_id = ?
            """;

        try (Connection conn = ConexionBD.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.setInt(2, id);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Eliminar un equipo y liberar sus jugadores
    public boolean eliminar(int id) {

        String sqlVerificarPartidos = """
            SELECT COUNT(*)
            FROM partidos
            WHERE equipo_local_id = ?
               OR equipo_visitante_id = ?
            """;

        String sqlLiberarJugadores = """
            UPDATE jugadores
            SET equipo_id = 0
            WHERE equipo_id = ?
            """;

        String sqlEliminarEquipo = """
            DELETE FROM equipos
            WHERE id = ?
            """;

        try (Connection conn = ConexionBD.conectar()) {

            conn.setAutoCommit(false);

            try {

                // Verificar que el equipo no tenga partidos
                try (PreparedStatement stmt =
                        conn.prepareStatement(sqlVerificarPartidos)) {

                    stmt.setInt(1, id);
                    stmt.setInt(2, id);

                    try (ResultSet rs = stmt.executeQuery()) {

                        if (rs.next() && rs.getInt(1) > 0) {
                            conn.rollback();
                            return false;
                        }
                    }
                }

                // Liberar los jugadores del equipo
                try (PreparedStatement stmt =
                        conn.prepareStatement(sqlLiberarJugadores)) {

                    stmt.setInt(1, id);
                    stmt.executeUpdate();
                }

                // Eliminar el equipo
                try (PreparedStatement stmt =
                        conn.prepareStatement(sqlEliminarEquipo)) {

                    stmt.setInt(1, id);

                    int filasAfectadas = stmt.executeUpdate();

                    if (filasAfectadas == 0) {
                        conn.rollback();
                        return false;
                    }
                }

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
