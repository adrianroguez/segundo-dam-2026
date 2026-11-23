package ies.puesto.peliculas.repository.jdbc;

import ies.puesto.peliculas.model.Pelicula;
import ies.puesto.peliculas.repository.PeliculaRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Profile("jdbc")
public class PeliculaJdbcRepository implements PeliculaRepository {

    private final JdbcTemplate jdbcTemplate;
    private final PeliculaRowMapper rowMapper;
    private final PeliculaEntityMapper entityMapper;

    public PeliculaJdbcRepository(JdbcTemplate jdbcTemplate,
                                  PeliculaRowMapper rowMapper,
                                  PeliculaEntityMapper entityMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.rowMapper = rowMapper;
        this.entityMapper = entityMapper;
    }

    @Override
    public List<Pelicula> buscarTodas() {
        String sql = "SELECT pelicula_codigo, titulo_texto, estreno_anio, duracion_minutos FROM peliculas ORDER BY pelicula_codigo";
        return jdbcTemplate.query(sql, rowMapper).stream()
                .map(entityMapper::aPelicula)
                .toList();
    }

    @Override
    public Optional<Pelicula> buscarPorCodigo(String identificador) {
        String sql = "SELECT pelicula_codigo, titulo_texto, estreno_anio, duracion_minutos FROM peliculas WHERE pelicula_codigo = ?";
        return jdbcTemplate.query(sql, rowMapper, identificador).stream()
                .findFirst()
                .map(entityMapper::aPelicula);
    }

    @Override
    public boolean insertarSiAusente(Pelicula pelicula) {
        String sql = "INSERT INTO peliculas (pelicula_codigo, titulo_texto, estreno_anio, duracion_minutos) VALUES (?, ?, ?, ?) ON CONFLICT(pelicula_codigo) DO NOTHING";
        PeliculaEntity entity = entityMapper.aEntity(pelicula);
        int rows = jdbcTemplate.update(sql,
                entity.getCodigoFila(),
                entity.getTituloFila(),
                entity.getAnioFila(),
                entity.getMinutosFila()
        );
        return rows == 1;
    }

    @Override
    public boolean actualizarSiExiste(Pelicula pelicula) {
        String sql = "UPDATE peliculas SET titulo_texto = ?, estreno_anio = ?, duracion_minutos = ? WHERE pelicula_codigo = ?";
        PeliculaEntity entity = entityMapper.aEntity(pelicula);
        int rows = jdbcTemplate.update(sql,
                entity.getTituloFila(),
                entity.getAnioFila(),
                entity.getMinutosFila(),
                entity.getCodigoFila()
        );
        return rows == 1;
    }

    @Override
    public boolean eliminar(String identificador) {
        String sql = "DELETE FROM peliculas WHERE pelicula_codigo = ?";
        int rows = jdbcTemplate.update(sql, identificador);
        return rows == 1;
    }
}
