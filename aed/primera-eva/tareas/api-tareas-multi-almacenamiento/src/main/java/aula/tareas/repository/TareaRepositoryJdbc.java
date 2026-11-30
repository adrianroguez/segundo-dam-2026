package aula.tareas.repository;

import aula.tareas.entity.TareaEntityJdbc;
import aula.tareas.mapper.TareaMapperJdbc;
import aula.tareas.modelo.Tarea;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
@Qualifier("tareaRepositoryJdbc")
public class TareaRepositoryJdbc implements ITareaRepository {
    private final JdbcTemplate jdbc;

    private static final RowMapper<TareaEntityJdbc> rowMapper = (rs, rowNum) ->
            new TareaEntityJdbc(rs.getLong("id"), rs.getString("titulo"));

    public TareaRepositoryJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Tarea> findAll() {
        String sql = "SELECT id, titulo FROM tareas_jdbc";
        return jdbc.query(sql, rowMapper).stream()
                .map(TareaMapperJdbc::toDomain)
                .toList();
    }

    @Override
    public Optional<Tarea> findById(long id) {
        String sql = "SELECT id, titulo FROM tareas_jdbc WHERE id = ?";
        List<TareaEntityJdbc> list = jdbc.query(sql, rowMapper, id);
        if (list.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(TareaMapperJdbc.toDomain(list.get(0)));
    }

    @Override
    public Tarea create(Tarea tarea) {
        String sql = "INSERT INTO tareas_jdbc (titulo) VALUES (?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, tarea.nombre());
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        Long id = key != null ? key.longValue() : null;
        return new Tarea(id, tarea.nombre());
    }

    @Override
    public Optional<Tarea> update(Tarea tarea) {
        String sql = "UPDATE tareas_jdbc SET titulo = ? WHERE id = ?";
        int updated = jdbc.update(sql, tarea.nombre(), tarea.identificador());
        if (updated > 0) {
            return Optional.of(tarea);
        }
        return Optional.empty();
    }

    @Override
    public boolean delete(long id) {
        String sql = "DELETE FROM tareas_jdbc WHERE id = ?";
        int deleted = jdbc.update(sql, id);
        return deleted > 0;
    }
}
