package ies.puesto.juegos.mapper;

import ies.puesto.juegos.model.ResumenCategoria;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.jdbc.core.RowMapper;

public final class ResumenCategoriaRowMapper implements RowMapper<ResumenCategoria> {

    @Override
    public ResumenCategoria mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new ResumenCategoria(
                rs.getString("categoria"),
                rs.getLong("total_juegos")
        );
    }
}
