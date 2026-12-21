package ies.puesto.salas.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import ies.puesto.salas.service.ISalaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;
import java.util.Optional;

import static ies.puesto.salas.soporte.SalasPrueba.datosValidos;
import static ies.puesto.salas.soporte.SalasPrueba.salaValido;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SalaJpaController.class)
class SalaJpaControllerTest {

    private static final String API = "/api/v1/salas";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    @MockitoBean
    private ISalaService service;

    @Test
    void debeDevolver200ConListaVacia() throws Exception {
        when(service.listar()).thenReturn(List.of());

        mvc.perform(get(API)).andExpect(status().isOk()).andExpect(content().json("[]"));
    }

    @Test
    void debeDevolverElSalaConsultado() throws Exception {
        when(service.buscarPorId(42L)).thenReturn(Optional.of(salaValido(42L)));

        comprobarSala(mvc.perform(get(API + "/42")).andExpect(status().isOk()), 42L);
    }

    @Test
    void debeDevolver404CuandoNoExistaElSala() throws Exception {
        when(service.buscarPorId(9999L)).thenReturn(Optional.empty());

        mvc.perform(get(API + "/9999")).andExpect(status().isNotFound());
    }

    @Test
    void debeDevolver201ConElSalaCreado() throws Exception {
        when(service.crear(datosValidos())).thenReturn(salaValido(84L));

        comprobarSala(mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON)
                .content(cuerpoValido().toString())).andExpect(status().isCreated()), 84L);
        verify(service).crear(datosValidos());
    }

    @Test
    void debeDevolver200ConLosDatosActualizadosYElMismoId() throws Exception {
        when(service.actualizar(42L, datosValidos())).thenReturn(Optional.of(salaValido(42L)));

        comprobarSala(mvc.perform(put(API + "/42").contentType(MediaType.APPLICATION_JSON)
                .content(cuerpoValido().toString())).andExpect(status().isOk()), 42L);
        verify(service).actualizar(42L, datosValidos());
    }

    @Test
    void debeDevolver404SiElIdDeLaActualizacionNoExiste() throws Exception {
        when(service.actualizar(9999L, datosValidos())).thenReturn(Optional.empty());

        mvc.perform(put(API + "/9999").contentType(MediaType.APPLICATION_JSON)
                .content(cuerpoValido().toString())).andExpect(status().isNotFound());
    }

    @Test
    void debeDevolver204SinCuerpoY404AlRepetirElBorrado() throws Exception {
        when(service.eliminar(42L)).thenReturn(true, false);

        mvc.perform(delete(API + "/42")).andExpect(status().isNoContent())
                .andExpect(content().string(""));
        mvc.perform(delete(API + "/42")).andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "texto"})
    void debeDevolver400ConIdInvalido(String id) throws Exception {
        mvc.perform(get(API + "/" + id)).andExpect(status().isBadRequest());
        mvc.perform(put(API + "/" + id).contentType(MediaType.APPLICATION_JSON)
                .content(cuerpoValido().toString())).andExpect(status().isBadRequest());
        mvc.perform(delete(API + "/" + id)).andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @ParameterizedTest
    @ValueSource(strings = {"nombreAusente", "tematicaEnBlanco", "precioNulo",
            "precioDecimal", "duracionFueraDeRango", "intervaloInvertido"})
    void debeRechazarCuerposInvalidosEnAltaYActualizacion(String caso) throws Exception {
        ObjectNode cuerpo = cuerpoValido();
        switch (caso) {
            case "nombreAusente" -> cuerpo.remove("nombre");
            case "tematicaEnBlanco" -> cuerpo.put("tematica", " ");
            case "precioNulo" -> cuerpo.putNull("precioCentimos");
            case "precioDecimal" -> cuerpo.put("precioCentimos", 23.75);
            case "duracionFueraDeRango" -> cuerpo.put("duracionMinutos", 601);
            case "intervaloInvertido" -> cuerpo.put("minJugadores", 8);
            default -> throw new IllegalArgumentException(caso);
        }

        mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON)
                .content(cuerpo.toString())).andExpect(status().isBadRequest());
        mvc.perform(put(API + "/42").contentType(MediaType.APPLICATION_JSON)
                .content(cuerpo.toString())).andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void debeBuscarPorNombreConElTextoLiteralRecibido() throws Exception {
        when(service.buscarPorNombre("%_")).thenReturn(List.of(salaValido(42L)));
        when(service.buscarPorNombre("Sin registros")).thenReturn(List.of());

        mvc.perform(get(API + "/busquedas/nombre").param("texto", "%_"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(42));
        mvc.perform(get(API + "/busquedas/nombre").param("texto", "Sin registros"))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
        verify(service).buscarPorNombre("%_");
    }

    @Test
    void debeDevolverUnaListaParaTematicaYDuracion() throws Exception {
        when(service.buscarPorTematicaYDuracion("Ciencia ficción", 43)).thenReturn(List.of(salaValido(42L)));
        when(service.buscarPorTematicaYDuracion("Fantasía", 43)).thenReturn(List.of());

        mvc.perform(get(API + "/busquedas/tematica-y-duracion")
                .param("tematica", "Ciencia ficción").param("maxMinutos", "43"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(42));
        mvc.perform(get(API + "/busquedas/tematica-y-duracion")
                .param("tematica", "Fantasía").param("maxMinutos", "43"))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
    }

    @Test
    void debeDevolverElSalaMasBarataO404SinCandidatos() throws Exception {
        when(service.buscarMasBarataParaGrupo(7, 43)).thenReturn(Optional.of(salaValido(42L)));
        when(service.buscarMasBarataParaGrupo(7, 1)).thenReturn(Optional.empty());

        comprobarSala(mvc.perform(get(API + "/busquedas/mas-barata-para-grupo")
                .param("jugadores", "7").param("maxMinutos", "43")).andExpect(status().isOk()), 42L);
        mvc.perform(get(API + "/busquedas/mas-barata-para-grupo")
                .param("jugadores", "7").param("maxMinutos", "1")).andExpect(status().isNotFound());
    }

    @Test
    void debeDevolver400ConFiltrosAusentesOInvalidos() throws Exception {
        mvc.perform(get(API + "/busquedas/nombre")).andExpect(status().isBadRequest());
        mvc.perform(get(API + "/busquedas/nombre").param("texto", " "))
                .andExpect(status().isBadRequest());
        mvc.perform(get(API + "/busquedas/nombre").param("texto", "x".repeat(121)))
                .andExpect(status().isBadRequest());
        mvc.perform(get(API + "/busquedas/tematica-y-duracion").param("maxMinutos", "43"))
                .andExpect(status().isBadRequest());
        mvc.perform(get(API + "/busquedas/tematica-y-duracion")
                .param("tematica", "Ciencia ficción").param("maxMinutos", "0"))
                .andExpect(status().isBadRequest());
        mvc.perform(get(API + "/busquedas/mas-barata-para-grupo").param("jugadores", "5"))
                .andExpect(status().isBadRequest());
        mvc.perform(get(API + "/busquedas/mas-barata-para-grupo")
                .param("jugadores", "21").param("maxMinutos", "43"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    private ObjectNode cuerpoValido() {
        return json.createObjectNode().put("nombre", "El laboratorio secreto").put("tematica", "Ciencia ficción")
                .put("precioCentimos", 2375).put("minJugadores", 2)
                .put("maxJugadores", 7).put("duracionMinutos", 43);
    }

    private void comprobarSala(ResultActions respuesta, long id) throws Exception {
        respuesta.andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.nombre").value("El laboratorio secreto"))
                .andExpect(jsonPath("$.tematica").value("Ciencia ficción"))
                .andExpect(jsonPath("$.precioCentimos").value(2375))
                .andExpect(jsonPath("$.minJugadores").value(2))
                .andExpect(jsonPath("$.maxJugadores").value(7))
                .andExpect(jsonPath("$.duracionMinutos").value(43));
    }
}
