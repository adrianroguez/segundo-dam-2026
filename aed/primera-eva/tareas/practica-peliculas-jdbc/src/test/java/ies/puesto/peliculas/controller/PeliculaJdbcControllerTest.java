package ies.puesto.peliculas.controller;

import ies.puesto.peliculas.controller.mapper.PeliculaApiMapper;
import ies.puesto.peliculas.model.Pelicula;
import ies.puesto.peliculas.service.PeliculaService;
import ies.puesto.peliculas.service.modelo.DatosCreacionPelicula;
import ies.puesto.peliculas.service.modelo.DatosEdicionPelicula;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PeliculaJdbcController.class)
@Import(PeliculaApiMapper.class)
@ActiveProfiles("jdbc")
class PeliculaJdbcControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PeliculaService service;

    @Test
    void testListar_200() throws Exception {
        when(service.listar()).thenReturn(List.of(
            new Pelicula("PEL001", "Pelicula 1", 2000, 100)
        ));

        mockMvc.perform(get("/api/v1/jdbc/peliculas"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].codigo").value("PEL001"))
            .andExpect(jsonPath("$[0].titulo").value("Pelicula 1"));
    }

    @Test
    void testObtener_200() throws Exception {
        when(service.obtener("PEL001")).thenReturn(Optional.of(
            new Pelicula("PEL001", "Pelicula 1", 2000, 100)
        ));

        mockMvc.perform(get("/api/v1/jdbc/peliculas/PEL001"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.codigo").value("PEL001"))
            .andExpect(jsonPath("$.titulo").value("Pelicula 1"));
    }

    @Test
    void testObtener_404() throws Exception {
        when(service.obtener("PEL999")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/jdbc/peliculas/PEL999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.detail").value("No existe ninguna película con el código: PEL999"));
    }

    @Test
    void testObtener_400_CodigoInvalido() throws Exception {
        mockMvc.perform(get("/api/v1/jdbc/peliculas/INVALID"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void testCrear_201() throws Exception {
        when(service.crear(any(DatosCreacionPelicula.class))).thenReturn(Optional.of(
            new Pelicula("PEL003", "Pelicula 3", 2022, 120)
        ));

        String body = """
            {
                "codigo": "PEL003",
                "titulo": "Pelicula 3",
                "anioEstreno": 2022,
                "duracionMinutos": 120
            }
            """;

        mockMvc.perform(post("/api/v1/jdbc/peliculas")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.codigo").value("PEL003"))
            .andExpect(jsonPath("$.titulo").value("Pelicula 3"));
    }

    @Test
    void testCrear_400_CuerpoInvalido() throws Exception {
        String body = """
            {
                "codigo": "INVALIDO",
                "titulo": "",
                "anioEstreno": 1800,
                "duracionMinutos": 0
            }
            """;

        mockMvc.perform(post("/api/v1/jdbc/peliculas")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isBadRequest());
    }

    @Test
    void testCrear_409_Duplicado() throws Exception {
        when(service.crear(any(DatosCreacionPelicula.class))).thenReturn(Optional.empty());

        String body = """
            {
                "codigo": "PEL001",
                "titulo": "Pelicula Duplicada",
                "anioEstreno": 2020,
                "duracionMinutos": 100
            }
            """;

        mockMvc.perform(post("/api/v1/jdbc/peliculas")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.detail").value("Ya existe una película con el código: PEL001"));
    }

    @Test
    void testActualizar_200() throws Exception {
        when(service.actualizar(eq("PEL001"), any(DatosEdicionPelicula.class))).thenReturn(Optional.of(
            new Pelicula("PEL001", "Pelicula Actualizada", 2021, 110)
        ));

        String body = """
            {
                "titulo": "Pelicula Actualizada",
                "anioEstreno": 2021,
                "duracionMinutos": 110
            }
            """;

        mockMvc.perform(put("/api/v1/jdbc/peliculas/PEL001")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.codigo").value("PEL001"))
            .andExpect(jsonPath("$.titulo").value("Pelicula Actualizada"));
    }

    @Test
    void testActualizar_400_CodigoInvalido() throws Exception {
        String body = """
            {
                "titulo": "Pelicula Actualizada",
                "anioEstreno": 2021,
                "duracionMinutos": 110
            }
            """;

        mockMvc.perform(put("/api/v1/jdbc/peliculas/BADCODE")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isBadRequest());
    }

    @Test
    void testActualizar_404_NoExiste() throws Exception {
        when(service.actualizar(eq("PEL999"), any(DatosEdicionPelicula.class))).thenReturn(Optional.empty());

        String body = """
            {
                "titulo": "Pelicula No Existe",
                "anioEstreno": 2021,
                "duracionMinutos": 110
            }
            """;

        mockMvc.perform(put("/api/v1/jdbc/peliculas/PEL999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.detail").value("No existe ninguna película con el código: PEL999"));
    }

    @Test
    void testEliminar_204() throws Exception {
        when(service.eliminar("PEL001")).thenReturn(true);

        mockMvc.perform(delete("/api/v1/jdbc/peliculas/PEL001"))
            .andExpect(status().isNoContent());
    }

    @Test
    void testEliminar_400_CodigoInvalido() throws Exception {
        mockMvc.perform(delete("/api/v1/jdbc/peliculas/INVALIDO"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void testEliminar_404_NoExiste() throws Exception {
        when(service.eliminar("PEL999")).thenReturn(false);

        mockMvc.perform(delete("/api/v1/jdbc/peliculas/PEL999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.detail").value("No existe ninguna película con el código: PEL999"));
    }
}
