package ies.puesto.salas.controller;

import ies.puesto.salas.api.SalaRequest;
import ies.puesto.salas.api.SalaResponse;
import ies.puesto.salas.mapper.SalaApiMapper;
import ies.puesto.salas.service.ISalaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/salas")
@Tag(name = "Salas de escape", description = "Operaciones CRUD y busquedas del catalogo de salas de escape")
public class SalaJpaController {

    private final ISalaService service;

    public SalaJpaController(ISalaService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar salas", description = "Devuelve todas las salas ordenadas por id ascendente")
    @ApiResponse(responseCode = "200", description = "Lista de salas o lista vacia")
    public List<SalaResponse> listar() {
        return service.listar().stream().map(SalaApiMapper::toApi).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar sala por id", description = "Devuelve la sala con el identificador indicado")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Sala encontrada"),
            @ApiResponse(responseCode = "400", description = "Identificador invalido"),
            @ApiResponse(responseCode = "404", description = "Sala no encontrada")
    })
    public ResponseEntity<SalaResponse> buscarPorId(
            @Parameter(description = "Identificador positivo de la sala") @PathVariable("id") @Positive long id) {
        return service.buscarPorId(id)
                .map(SalaApiMapper::toApi)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear sala", description = "Crea una nueva sala y devuelve el recurso guardado con su id generado")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Sala creada"),
            @ApiResponse(responseCode = "400", description = "Cuerpo invalido")
    })
    public ResponseEntity<SalaResponse> crear(@Valid @RequestBody SalaRequest request) {
        if (request.minJugadores() > request.maxJugadores()) {
            return ResponseEntity.badRequest().build();
        }
        SalaResponse creada = SalaApiMapper.toApi(service.crear(SalaApiMapper.toDomain(request)));
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar sala", description = "Actualiza los datos completos de una sala conservando su id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Sala actualizada"),
            @ApiResponse(responseCode = "400", description = "Identificador o cuerpo invalido"),
            @ApiResponse(responseCode = "404", description = "Sala no encontrada")
    })
    public ResponseEntity<SalaResponse> actualizar(
            @Parameter(description = "Identificador positivo de la sala") @PathVariable("id") @Positive long id,
            @Valid @RequestBody SalaRequest request) {
        if (request.minJugadores() > request.maxJugadores()) {
            return ResponseEntity.badRequest().build();
        }
        return service.actualizar(id, SalaApiMapper.toDomain(request))
                .map(SalaApiMapper::toApi)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar sala", description = "Elimina una sala existente por su identificador")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Sala eliminada sin cuerpo"),
            @ApiResponse(responseCode = "400", description = "Identificador invalido"),
            @ApiResponse(responseCode = "404", description = "Sala no encontrada")
    })
    public ResponseEntity<SalaResponse> eliminar(
            @Parameter(description = "Identificador positivo de la sala") @PathVariable("id") @Positive long id) {
        if (service.eliminar(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/busquedas/nombre")
    @Operation(summary = "Buscar salas por nombre literal", description = "Busca salas cuyo nombre contiene el texto exacto, ordenadas por id ascendente")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de salas coincidentes o lista vacia"),
            @ApiResponse(responseCode = "400", description = "Filtro ausente o invalido")
    })
    public List<SalaResponse> buscarPorNombre(
            @Parameter(description = "Fragmento literal de hasta 120 caracteres") @RequestParam("texto") @NotBlank @Size(max = 120) String texto) {
        return service.buscarPorNombre(texto).stream().map(SalaApiMapper::toApi).toList();
    }

    @GetMapping("/busquedas/tematica-y-duracion")
    @Operation(summary = "Buscar salas por tematica y duracion maxima", description = "Filtra por tematica exacta y duracion maxima inclusiva, ordenado por duracion e id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de salas coincidentes o lista vacia"),
            @ApiResponse(responseCode = "400", description = "Filtro ausente o invalido")
    })
    public List<SalaResponse> buscarPorTematicaYDuracion(
            @Parameter(description = "Tematica exacta de hasta 60 caracteres") @RequestParam("tematica") @NotBlank @Size(max = 60) String tematica,
            @Parameter(description = "Duracion maxima entre 1 y 600 minutos") @RequestParam("maxMinutos") @Min(1) @Max(600) int maxMinutos) {
        return service.buscarPorTematicaYDuracion(tematica, maxMinutos).stream().map(SalaApiMapper::toApi).toList();
    }

    @GetMapping("/busquedas/mas-barata-para-grupo")
    @Operation(summary = "Buscar sala mas barata para un grupo", description = "Devuelve la sala de menor precio valida para el grupo y tiempo, desempatando por id ascendente")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Sala elegida"),
            @ApiResponse(responseCode = "400", description = "Filtro ausente o invalido"),
            @ApiResponse(responseCode = "404", description = "Ninguna sala cumple los filtros")
    })
    public ResponseEntity<SalaResponse> buscarMasBarataParaGrupo(
            @Parameter(description = "Numero de jugadores entre 1 y 20") @RequestParam("jugadores") @Min(1) @Max(20) int jugadores,
            @Parameter(description = "Duracion maxima entre 1 y 600 minutos") @RequestParam("maxMinutos") @Min(1) @Max(600) int maxMinutos) {
        return service.buscarMasBarataParaGrupo(jugadores, maxMinutos)
                .map(SalaApiMapper::toApi)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
