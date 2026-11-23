package ies.puesto.peliculas.repository.jdbc;

import ies.puesto.peliculas.model.Pelicula;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("jdbc")
class PeliculaJdbcRepositoryTest {

    @Autowired
    private PeliculaJdbcRepository repository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void initDatabase() {
        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS peliculas (
                pelicula_codigo TEXT NOT NULL PRIMARY KEY
                    CHECK (pelicula_codigo GLOB 'PEL[0-9][0-9][0-9]'),
                titulo_texto TEXT NOT NULL
                    CHECK (length(trim(titulo_texto)) BETWEEN 1 AND 120),
                estreno_anio INTEGER NOT NULL
                    CHECK (typeof(estreno_anio) = 'integer' AND estreno_anio BETWEEN 1888 AND 2100),
                duracion_minutos INTEGER NOT NULL
                    CHECK (typeof(duracion_minutos) = 'integer' AND duracion_minutos BETWEEN 1 AND 1000)
            );
        """);
        jdbcTemplate.execute("DELETE FROM peliculas;");
        jdbcTemplate.execute("INSERT INTO peliculas VALUES ('PEL001', 'El Padrino', 1972, 175);");
        jdbcTemplate.execute("INSERT INTO peliculas VALUES ('PEL002', 'Pulp Fiction', 1994, 154);");
    }

    @Test
    void testBuscarTodas() {
        List<Pelicula> peliculas = repository.buscarTodas();
        assertEquals(2, peliculas.size());
        assertEquals("PEL001", peliculas.get(0).getIdentificador());
        assertEquals("PEL002", peliculas.get(1).getIdentificador());
    }

    @Test
    void testBuscarPorCodigo_Existente() {
        Optional<Pelicula> pelicula = repository.buscarPorCodigo("PEL001");
        assertTrue(pelicula.isPresent());
        assertEquals("El Padrino", pelicula.get().getNombre());
    }

    @Test
    void testBuscarPorCodigo_NoExistente() {
        Optional<Pelicula> pelicula = repository.buscarPorCodigo("PEL999");
        assertTrue(pelicula.isEmpty());
    }

    @Test
    void testInsertarSiAusente_Exitoso() {
        Pelicula nueva = new Pelicula("PEL003", "Cadena Perpetua", 1994, 142);
        boolean insertada = repository.insertarSiAusente(nueva);
        assertTrue(insertada);

        Optional<Pelicula> encontrada = repository.buscarPorCodigo("PEL003");
        assertTrue(encontrada.isPresent());
        assertEquals("Cadena Perpetua", encontrada.get().getNombre());
    }

    @Test
    void testInsertarSiAusente_ConflictoDuplicado() {
        Pelicula duplicada = new Pelicula("PEL001", "Duplicada", 2000, 100);
        boolean insertada = repository.insertarSiAusente(duplicada);
        assertFalse(insertada);
    }

    @Test
    void testActualizarSiExiste_Exitoso() {
        Pelicula mod = new Pelicula("PEL001", "El Padrino Edicion Especial", 1972, 177);
        boolean actualizada = repository.actualizarSiExiste(mod);
        assertTrue(actualizada);

        Optional<Pelicula> encontrada = repository.buscarPorCodigo("PEL001");
        assertTrue(encontrada.isPresent());
        assertEquals("El Padrino Edicion Especial", encontrada.get().getNombre());
        assertEquals(177, encontrada.get().getMinutosProyeccion());
    }

    @Test
    void testActualizarSiExiste_NoExiste() {
        Pelicula mod = new Pelicula("PEL999", "No Existe", 2020, 100);
        boolean actualizada = repository.actualizarSiExiste(mod);
        assertFalse(actualizada);
    }

    @Test
    void testEliminar_Exitoso() {
        boolean eliminada = repository.eliminar("PEL002");
        assertTrue(eliminada);
        assertTrue(repository.buscarPorCodigo("PEL002").isEmpty());
    }

    @Test
    void testEliminar_NoExiste() {
        boolean eliminada = repository.eliminar("PEL999");
        assertFalse(eliminada);
    }

    @Test
    void testPersistencia() {
        Pelicula pelicula = new Pelicula("PEL005", "Prueba Persistencia", 2023, 90);
        assertTrue(repository.insertarSiAusente(pelicula));

        // Re-verificar consulta directa
        Optional<Pelicula> recuperada = repository.buscarPorCodigo("PEL005");
        assertTrue(recuperada.isPresent());
        assertEquals("Prueba Persistencia", recuperada.get().getNombre());
    }
}
