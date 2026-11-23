package ies.puesto.peliculas.service.mapper;

import ies.puesto.peliculas.model.Pelicula;
import ies.puesto.peliculas.service.modelo.DatosCreacionPelicula;
import ies.puesto.peliculas.service.modelo.DatosEdicionPelicula;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PeliculaDominioMapperTest {

    private PeliculaDominioMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new PeliculaDominioMapper();
    }

    @Test
    void testAPeliculaDesdeCreacion() {
        DatosCreacionPelicula datos = new DatosCreacionPelicula("PEL001", "Interstellar", 2014, 169);
        Pelicula pelicula = mapper.aPelicula(datos);

        assertEquals("PEL001", pelicula.getIdentificador());
        assertEquals("Interstellar", pelicula.getNombre());
        assertEquals(2014, pelicula.getAnioLanzamiento());
        assertEquals(169, pelicula.getMinutosProyeccion());
    }

    @Test
    void testAPeliculaDesdeEdicion() {
        DatosEdicionPelicula datos = new DatosEdicionPelicula("Interstellar IMAX", 2015, 175);
        Pelicula pelicula = mapper.aPelicula("PEL001", datos);

        assertEquals("PEL001", pelicula.getIdentificador());
        assertEquals("Interstellar IMAX", pelicula.getNombre());
        assertEquals(2015, pelicula.getAnioLanzamiento());
        assertEquals(175, pelicula.getMinutosProyeccion());
    }
}
