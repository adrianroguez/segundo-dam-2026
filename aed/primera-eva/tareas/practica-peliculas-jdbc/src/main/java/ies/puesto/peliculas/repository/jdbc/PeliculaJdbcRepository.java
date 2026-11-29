package ies.puesto.peliculas.repository.jdbc;

import ies.puesto.peliculas.model.Pelicula;
import ies.puesto.peliculas.repository.PeliculaRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Implementacion JDBC del repositorio de peliculas usando JdbcTemplate.
 */
@Repository
@Profile("jdbc")
public class PeliculaJdbcRepository implements PeliculaRepository {

    private final JdbcTemplate jdbcTemplate;
    private final PeliculaRowMapper rowMapper;
    private final PeliculaEntityMapper entityMapper;

    /**
     * Constructor con inyeccion de dependencias para el repositorio JDBC.
     *
     * @param jdbcTemplate plantilla de Spring JDBC
     * @param rowMapper mapeador de registros a entidades
     * @param entityMapper mapeador entre entidades y modelo de dominio
     */
    public PeliculaJdbcRepository(JdbcTemplate jdbcTemplate,
                                  PeliculaRowMapper rowMapper,
                                  PeliculaEntityMapper entityMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.rowMapper = rowMapper;
        this.entityMapper = entityMapper;
    }

    /**
     * Consulta y obtiene todas las peliculas ordenadas por su codigo.
     *
     * @return lista de peliculas
     */
    @Override
    public List<Pelicula> buscarTodas() {
        String sql = "SELECT pelicula_codigo, titulo_texto, estreno_anio, duracion_minutos FROM peliculas ORDER BY pelicula_codigo";
        return jdbcTemplate.query(sql, rowMapper).stream()
                .map(entityMapper::aPelicula)
                .toList();
    }

    /**
     * Busca una pelicula a partir de su codigo identificador.
     *
     * @param identificador codigo de la pelicula
     * @return Optional con la pelicula encontrada o vacio si no existe
     */
    @Override
    public Optional<Pelicula> buscarPorCodigo(String identificador) {
        String sql = "SELECT pelicula_codigo, titulo_texto, estreno_anio, duracion_minutos FROM peliculas WHERE pelicula_codigo = ?";
        return jdbcTemplate.query(sql, rowMapper, identificador).stream()
                .findFirst()
                .map(entityMapper::aPelicula);
    }

    /**
     * Inserta una nueva pelicula si no existe previamente en la base de datos.
     *
     * @param pelicula entidad de dominio a insertar
     * @return true si la pelicula fue insertada, false si ya existia
     */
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

    /**
     * Actualiza los datos de una pelicula existente en la base de datos.
     *
     * @param pelicula entidad de dominio con datos actualizados
     * @return true si se actualizo el registro, false si no existia
     */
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

    /**
     * Elimina una pelicula de la base de datos a partir de su codigo.
     *
     * @param identificador codigo de la pelicula a eliminar
     * @return true si el registro fue eliminado, false en caso contrario
     */
    @Override
    public boolean eliminar(String identificador) {
        String sql = "DELETE FROM peliculas WHERE pelicula_codigo = ?";
        int rows = jdbcTemplate.update(sql, identificador);
        return rows == 1;
    }
}
