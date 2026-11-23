package ies.puesto.peliculas.repository.jdbc;

import ies.puesto.peliculas.model.Pelicula;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.ResultSet;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PeliculaJdbcMappersTest {

    private PeliculaEntityMapper entityMapper;
    private PeliculaRowMapper rowMapper;

    @BeforeEach
    void setUp() {
        entityMapper = new PeliculaEntityMapper();
        rowMapper = new PeliculaRowMapper();
    }

    @Test
    void testEntityMapperConversion() {
        Pelicula pelicula = new Pelicula("PEL001", "Alien", 1979, 117);
        PeliculaEntity entity = entityMapper.aEntity(pelicula);

        assertEquals("PEL001", entity.getCodigoFila());
        assertEquals("Alien", entity.getTituloFila());
        assertEquals(1979, entity.getAnioFila());
        assertEquals(117, entity.getMinutosFila());

        Pelicula reversa = entityMapper.aPelicula(entity);
        assertEquals("PEL001", reversa.getIdentificador());
        assertEquals("Alien", reversa.getNombre());
        assertEquals(1979, reversa.getAnioLanzamiento());
        assertEquals(117, reversa.getMinutosProyeccion());
    }

    @Test
    void testRowMapper() throws SQLException {
        ResultSet rs = mock(ResultSet.class);
        when(rs.getString("pelicula_codigo")).thenReturn("PEL002");
        when(rs.getString("titulo_texto")).thenReturn("Blade Runner");
        when(rs.getInt("estreno_anio")).thenReturn(1982);
        when(rs.getInt("duracion_minutos")).thenReturn(117);

        PeliculaEntity entity = rowMapper.mapRow(rs, 1);

        assertNotNull(entity);
        assertEquals("PEL002", entity.getCodigoFila());
        assertEquals("Blade Runner", entity.getTituloFila());
        assertEquals(1982, entity.getAnioFila());
        assertEquals(117, entity.getMinutosFila());
    }
}
