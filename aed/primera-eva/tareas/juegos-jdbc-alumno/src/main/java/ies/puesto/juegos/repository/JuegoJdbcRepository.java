package ies.puesto.juegos.repository;

import ies.puesto.juegos.mapper.JuegoEntityMapper;
import ies.puesto.juegos.mapper.JuegoRowMapper;
import ies.puesto.juegos.mapper.ResumenCategoriaRowMapper;
import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.model.NuevoJuego;
import ies.puesto.juegos.model.ResumenCategoria;
import ies.puesto.juegos.repository.entity.JuegoEntity;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class JuegoJdbcRepository implements JuegoRepository {
    private static final String columnasJuego =
            "id, nombre, categoria, precio_centimos, min_jugadores, max_jugadores, duracion_minutos";

    private final JdbcTemplate jdbc;
    private final JuegoRowMapper juegoRowMapper = new JuegoRowMapper();
    private final ResumenCategoriaRowMapper resumenRowMapper = new ResumenCategoriaRowMapper();

    public JuegoJdbcRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Juego> listar() {
        String sql = "SELECT " + columnasJuego + " FROM juegos ORDER BY id ASC";
        return mapToDomain(jdbc.query(sql, juegoRowMapper));
    }

    @Override
    public Optional<Juego> buscarPorId(long id) {
        String sql = "SELECT " + columnasJuego + " FROM juegos WHERE id = ?";
        return jdbc.query(sql, juegoRowMapper, id).stream()
                .findFirst()
                .map(JuegoEntityMapper::toDomain);
    }

    @Override
    public Juego crear(NuevoJuego juego) {
        String sql = """
                INSERT INTO juegos (
                    nombre, categoria, precio_centimos, min_jugadores, max_jugadores, duracion_minutos
                ) VALUES (?, ?, ?, ?, ?, ?)
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, juego.titulo());
            ps.setString(2, juego.genero());
            ps.setInt(3, juego.costeEnCentimos());
            ps.setInt(4, juego.jugadoresMinimos());
            ps.setInt(5, juego.jugadoresMaximos());
            ps.setInt(6, juego.minutosDePartida());
            return ps;
        }, keyHolder);
        long idGenerado = Objects.requireNonNull(keyHolder.getKey()).longValue();
        return new Juego(
                idGenerado,
                juego.titulo(),
                juego.genero(),
                juego.costeEnCentimos(),
                juego.jugadoresMinimos(),
                juego.jugadoresMaximos(),
                juego.minutosDePartida()
        );
    }

    @Override
    public boolean actualizar(Juego juego) {
        String sql = """
                UPDATE juegos
                SET nombre = ?,
                    categoria = ?,
                    precio_centimos = ?,
                    min_jugadores = ?,
                    max_jugadores = ?,
                    duracion_minutos = ?
                WHERE id = ?
                """;
        int filas = jdbc.update(
                sql,
                juego.getTitulo(),
                juego.getGenero(),
                juego.getCosteEnCentimos(),
                juego.getJugadoresMinimos(),
                juego.getJugadoresMaximos(),
                juego.getMinutosDePartida(),
                juego.getIdentificador()
        );
        return filas > 0;
    }

    @Override
    public boolean eliminar(long id) {
        String sql = "DELETE FROM juegos WHERE id = ?";
        return jdbc.update(sql, id) > 0;
    }

    @Override
    public List<Juego> buscarPorNombre(String texto) {
        String sql = "SELECT " + columnasJuego + " FROM juegos WHERE nombre LIKE ? ORDER BY nombre ASC, id ASC";
        return mapToDomain(jdbc.query(sql, juegoRowMapper, "%" + texto + "%"));
    }

    @Override
    public List<Juego> buscarPorPrecioYDuracion(int desde, int hasta, int maxMinutos) {
        String sql = "SELECT " + columnasJuego
                + " FROM juegos WHERE precio_centimos BETWEEN ? AND ? AND duracion_minutos <= ?"
                + " ORDER BY precio_centimos ASC, id ASC";
        return mapToDomain(jdbc.query(sql, juegoRowMapper, desde, hasta, maxMinutos));
    }

    @Override
    public List<Juego> buscarParaGrupo(int jugadores) {
        String sql = "SELECT " + columnasJuego
                + " FROM juegos WHERE ? BETWEEN min_jugadores AND max_jugadores"
                + " ORDER BY duracion_minutos ASC, id ASC";
        return mapToDomain(jdbc.query(sql, juegoRowMapper, jugadores));
    }

    @Override
    public Optional<Juego> buscarMasCortoDeCategoria(String categoria) {
        String sql = "SELECT " + columnasJuego
                + " FROM juegos WHERE categoria = ? ORDER BY duracion_minutos ASC, id ASC LIMIT 1";
        return jdbc.query(sql, juegoRowMapper, categoria).stream()
                .findFirst()
                .map(JuegoEntityMapper::toDomain);
    }

    @Override
    public List<ResumenCategoria> buscarCategoriasConMinimoDeJuegos(int minimo) {
        String sql = """
                SELECT categoria AS categoria, COUNT(*) AS total_juegos
                FROM juegos
                GROUP BY categoria
                HAVING COUNT(*) >= ?
                ORDER BY total_juegos DESC, categoria ASC
                """;
        return jdbc.query(sql, resumenRowMapper, minimo);
    }

    private List<Juego> mapToDomain(List<JuegoEntity> entities) {
        return entities.stream().map(JuegoEntityMapper::toDomain).toList();
    }
}
