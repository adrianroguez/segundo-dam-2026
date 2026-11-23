package ies.puesto.peliculas.controller;

import ies.puesto.peliculas.controller.api.PeliculaEdicionRequest;
import ies.puesto.peliculas.controller.api.PeliculaRequest;
import ies.puesto.peliculas.controller.api.PeliculaResponse;
import ies.puesto.peliculas.controller.mapper.PeliculaApiMapper;
import ies.puesto.peliculas.service.PeliculaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Profile("jdbc")
@RequestMapping("/api/v1/jdbc/peliculas")
@Tag(name = "Películas JDBC", description = "Operaciones CRUD sobre el catálogo de películas utilizando SQLite y JDBC")
public class PeliculaJdbcController {

    private final PeliculaService service;
    private final PeliculaApiMapper apiMapper;

    public PeliculaJdbcController(PeliculaService service, PeliculaApiMapper apiMapper) {
        this.service = service;
        this.apiMapper = apiMapper;
    }

    @GetMapping
    @Operation(summary = "Listar todas las películas", description = "Obtiene la lista completa de películas ordenadas por código.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista de películas obtenida con éxito",
            content = @Content(schema = @Schema(implementation = PeliculaResponse.class)))
    })
    public List<PeliculaResponse> listar() {
        return apiMapper.aRespuestas(service.listar());
    }

    @GetMapping("/{codigo}")
    @Operation(summary = "Obtener película por código", description = "Obtiene una película concreta a partir de su código identificador.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Película encontrada",
            content = @Content(schema = @Schema(implementation = PeliculaResponse.class))),
        @ApiResponse(responseCode = "400", description = "Código de película con formato inválido"),
        @ApiResponse(responseCode = "404", description = "No existe ninguna película con el código indicado",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<?> obtener(@PathVariable @Pattern(regexp = "^PEL[0-9]{3}$") String codigo) {
        if (!codigo.matches("^PEL[0-9]{3}$")) {
            return ResponseEntity.badRequest().build();
        }
        return service.obtener(codigo)
            .<ResponseEntity<?>>map(p -> ResponseEntity.ok(apiMapper.aRespuesta(p)))
            .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "No existe ninguna película con el código: " + codigo)));
    }

    @PostMapping
    @Operation(summary = "Crear nueva película", description = "Registra una nueva película en el catálogo.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Película creada con éxito",
            content = @Content(schema = @Schema(implementation = PeliculaResponse.class))),
        @ApiResponse(responseCode = "400", description = "Cuerpo de la petición inválido o campos faltantes"),
        @ApiResponse(responseCode = "409", description = "Ya existe una película con el código especificado",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<?> crear(@Valid @RequestBody PeliculaRequest peticion) {
        return service.crear(apiMapper.aDatosCreacion(peticion))
            .<ResponseEntity<?>>map(p -> ResponseEntity.status(HttpStatus.CREATED).body(apiMapper.aRespuesta(p)))
            .orElseGet(() -> ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Ya existe una película con el código: " + peticion.codigo())));
    }

    @PutMapping("/{codigo}")
    @Operation(summary = "Actualizar película existente", description = "Actualiza los datos de una película existente identificada por su código en la URL.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Película actualizada con éxito",
            content = @Content(schema = @Schema(implementation = PeliculaResponse.class))),
        @ApiResponse(responseCode = "400", description = "Código o cuerpo de la petición inválido"),
        @ApiResponse(responseCode = "404", description = "No existe ninguna película con el código indicado",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<?> actualizar(@PathVariable @Pattern(regexp = "^PEL[0-9]{3}$") String codigo,
                                        @Valid @RequestBody PeliculaEdicionRequest peticion) {
        if (!codigo.matches("^PEL[0-9]{3}$")) {
            return ResponseEntity.badRequest().build();
        }
        return service.actualizar(codigo, apiMapper.aDatosEdicion(peticion))
            .<ResponseEntity<?>>map(p -> ResponseEntity.ok(apiMapper.aRespuesta(p)))
            .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "No existe ninguna película con el código: " + codigo)));
    }

    @DeleteMapping("/{codigo}")
    @Operation(summary = "Eliminar película", description = "Elimina una película del catálogo por su código.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Película eliminada con éxito (sin contenido)"),
        @ApiResponse(responseCode = "400", description = "Código de película con formato inválido"),
        @ApiResponse(responseCode = "404", description = "No existe ninguna película con el código indicado",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<?> eliminar(@PathVariable @Pattern(regexp = "^PEL[0-9]{3}$") String codigo) {
        if (!codigo.matches("^PEL[0-9]{3}$")) {
            return ResponseEntity.badRequest().build();
        }
        if (service.eliminar(codigo)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "No existe ninguna película con el código: " + codigo));
    }
}
