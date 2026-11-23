package ies.puesto.peliculas.controller.mapper;

import ies.puesto.peliculas.controller.api.PeliculaEdicionRequest;
import ies.puesto.peliculas.controller.api.PeliculaRequest;
import ies.puesto.peliculas.controller.api.PeliculaResponse;
import ies.puesto.peliculas.model.Pelicula;
import ies.puesto.peliculas.service.modelo.DatosCreacionPelicula;
import ies.puesto.peliculas.service.modelo.DatosEdicionPelicula;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PeliculaApiMapperTest {

    private PeliculaApiMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new PeliculaApiMapper();
    }

    @Test
    void testADatosCreacion() {
        PeliculaRequest request = new PeliculaRequest("PEL001", "Origen", 2010, 148);
        DatosCreacionPelicula datos = mapper.aDatosCreacion(request);

        assertEquals("PEL001", datos.referenciaSolicitada());
        assertEquals("Origen", datos.nombreSolicitado());
        assertEquals(2010, datos.anioSolicitado());
        assertEquals(148, datos.minutosSolicitados());
    }

    @Test
    void testADatosEdicion() {
        PeliculaEdicionRequest request = new PeliculaEdicionRequest("Origen Editado", 2011, 150);
        DatosEdicionPelicula datos = mapper.aDatosEdicion(request);

        assertEquals("Origen Editado", datos.nombreSolicitado());
        assertEquals(2011, datos.anioSolicitado());
        assertEquals(150, datos.minutosSolicitados());
    }

    @Test
    void testARespuesta() {
        Pelicula pelicula = new Pelicula("PEL001", "Origen", 2010, 148);
        PeliculaResponse response = mapper.aRespuesta(pelicula);

        assertEquals("PEL001", response.codigo());
        assertEquals("Origen", response.titulo());
        assertEquals(2010, response.anioEstreno());
        assertEquals(148, response.duracionMinutos());
    }

    @Test
    void testARespuestas() {
        List<Pelicula> peliculas = List.of(
            new Pelicula("PEL001", "Origen", 2010, 148),
            new Pelicula("PEL002", "Matrix", 1999, 136)
        );
        List<PeliculaResponse> respuestas = mapper.aRespuestas(peliculas);

        assertEquals(2, respuestas.size());
        assertEquals("PEL001", respuestas.get(0).codigo());
        assertEquals("PEL002", respuestas.get(1).codigo());
    }
}
