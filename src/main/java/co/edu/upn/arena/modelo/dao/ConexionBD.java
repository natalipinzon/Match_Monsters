package co.edu.upn.arena.modelo.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;

public class ConexionBD {

    private static final String URL = "jdbc:sqlite:match_monsters.db";

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void inicializarBD() {

        String sqlJugadores = """
            CREATE TABLE IF NOT EXISTS jugadores (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre TEXT NOT NULL,
                correo TEXT NOT NULL UNIQUE,
                nickname TEXT NOT NULL UNIQUE
            );
            """;

        String sqlEquipos = """
            CREATE TABLE IF NOT EXISTS equipos (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre TEXT NOT NULL UNIQUE,
                juego TEXT NOT NULL
            );
            """;


        String sqlPartidos = """
            CREATE TABLE IF NOT EXISTS partidos (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                equipo_local_id INTEGER NOT NULL,
                equipo_visitante_id INTEGER NOT NULL,
                fecha TEXT NOT NULL,
                puntos_local INTEGER,
                puntos_visitante INTEGER,
                estado TEXT NOT NULL DEFAULT 'Programado',
                FOREIGN KEY (equipo_local_id) REFERENCES equipos(id),
                FOREIGN KEY (equipo_visitante_id) REFERENCES equipos(id)
    );
    """;


        try (Connection conexion = conectar();
             Statement sentencia = conexion.createStatement()) {

            // Crear las tablas
            sentencia.execute(sqlJugadores);
            sentencia.execute(sqlEquipos);
            sentencia.execute(sqlPartidos);

            // Comprobar si jugadores ya tiene la columna equipo_id
            boolean existeColumna = false;

            try (ResultSet columnas =
                    sentencia.executeQuery("PRAGMA table_info(jugadores)")) {

                while (columnas.next()) {

                    if ("equipo_id".equals(columnas.getString("name"))) {
                        existeColumna = true;
                        break;
                    }
                }
            }

            // Agregar la columna solamente si todavía no existe
            if (!existeColumna) {

                sentencia.executeUpdate("""
                    ALTER TABLE jugadores
                    ADD COLUMN equipo_id INTEGER NOT NULL DEFAULT 0
                    """);
            }

            System.out.println("Base de datos inicializada correctamente.");

        } catch (SQLException e) {

            System.out.println(
                "Error al inicializar la base de datos: " + e.getMessage()
            );
        }
    }
}
