package ies.puesto.juegos.controller;

import ies.puesto.juegos.controller.api.JuegoRequest;
import ies.puesto.juegos.controller.api.JuegoResponse;
import ies.puesto.juegos.controller.api.ResumenCategoriaResponse;
import ies.puesto.juegos.mapper.JuegoApiMapper;
import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.service.IJuegoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/juegos")
@Tag(name = "Juegos", description = "Operaciones CRUD y busquedas del catalogo de juegos de mesa")
public class JuegoJdbcController {
    private final IJuegoService servicio;

    public JuegoJdbcController(IJuegoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Listar juegos", description = "Devuelve todos los juegos ordenados por identificador ascendente")
    @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    public List<JuegoResponse> listar() {
        return mapLista(servicio.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar juego por ID", description = "Devuelve un juego concreto por su identificador")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Juego encontrado",
                    content = @Content(schema = @Schema(implementation = JuegoResponse.class))),
            @ApiResponse(responseCode = "400", description = "Identificador invalido",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Juego no encontrado",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<?> buscarPorId(
            @Parameter(description = "Identificador positivo del juego", example = "1")
            @PathVariable long id) {
        validarId(id);
        return servicio.buscarPorId(id)
                .<ResponseEntity<?>>map(juego -> ResponseEntity.ok(JuegoApiMapper.toApi(juego)))
                .orElseGet(() -> notFound("No existe un juego con id " + id));
    }

    @PostMapping
    @Operation(summary = "Crear juego", description = "Registra un nuevo juego y devuelve su URL en Location")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Juego creado",
                    content = @Content(schema = @Schema(implementation = JuegoResponse.class))),
            @ApiResponse(responseCode = "400", description = "Cuerpo de peticion invalido",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<JuegoResponse> crear(@Valid @RequestBody JuegoRequest request) {
        Juego creado = servicio.crear(JuegoApiMapper.toDomain(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creado.getIdentificador())
                .toUri();
        return ResponseEntity.created(location).body(JuegoApiMapper.toApi(creado));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar juego", description = "Actualiza un juego existente tomando el identificador de la ruta")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Juego actualizado",
                    content = @Content(schema = @Schema(implementation = JuegoResponse.class))),
            @ApiResponse(responseCode = "400", description = "Identificador o cuerpo invalido",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Juego no encontrado",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<?> actualizar(
            @Parameter(description = "Identificador positivo del juego", example = "1")
            @PathVariable long id,
            @Valid @RequestBody JuegoRequest request) {
        validarId(id);
        return servicio.actualizar(id, JuegoApiMapper.toDomain(request))
                .<ResponseEntity<?>>map(juego -> ResponseEntity.ok(JuegoApiMapper.toApi(juego)))
                .orElseGet(() -> notFound("No existe un juego con id " + id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar juego", description = "Elimina un juego existente por su identificador")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Juego eliminado"),
            @ApiResponse(responseCode = "400", description = "Identificador invalido",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Juego no encontrado",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<?> eliminar(
            @Parameter(description = "Identificador positivo del juego", example = "1")
            @PathVariable long id) {
        validarId(id);
        return servicio.eliminar(id)
                ? ResponseEntity.noContent().build()
                : notFound("No existe un juego con id " + id);
    }

    @GetMapping("/busquedas/por-nombre")
    @Operation(summary = "Buscar por nombre", description = "Busca juegos que contengan el texto en el nombre")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Resultados obtenidos"),
            @ApiResponse(responseCode = "400", description = "Parametro de busqueda invalido",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public List<JuegoResponse> buscarPorNombre(
            @Parameter(description = "Texto a buscar (1-120 caracteres, sin % ni _)", example = "Bruma")
            @RequestParam String texto) {
        validarTexto(texto, 120, "texto");
        if (texto.contains("%") || texto.contains("_")) {
            throw new IllegalArgumentException("El texto de busqueda no puede contener % ni _");
        }
        return mapLista(servicio.buscarPorNombre(texto));
    }

    @GetMapping("/busquedas/por-precio-y-duracion")
    @Operation(summary = "Buscar por precio y duracion", description = "Filtra juegos por rango de precio inclusivo y duracion maxima")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Resultados obtenidos"),
            @ApiResponse(responseCode = "400", description = "Parametros fuera de rango o intervalo invertido",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public List<JuegoResponse> buscarPorPrecioYDuracion(
            @Parameter(description = "Precio minimo en centimos (0-1000000)", example = "1500")
            @RequestParam int desde,
            @Parameter(description = "Precio maximo en centimos (0-1000000)", example = "2900")
            @RequestParam int hasta,
            @Parameter(description = "Duracion maxima en minutos (1-600)", example = "45")
            @RequestParam int maxMinutos) {
        validarRango(desde, 0, 1_000_000, "desde");
        validarRango(hasta, 0, 1_000_000, "hasta");
        if (desde > hasta) {
            throw new IllegalArgumentException("El precio 'desde' debe ser menor o igual que 'hasta'");
        }
        validarRango(maxMinutos, 1, 600, "maxMinutos");
        return mapLista(servicio.buscarPorPrecioYDuracion(desde, hasta, maxMinutos));
    }

    @GetMapping("/busquedas/para-grupo")
    @Operation(summary = "Buscar juegos para grupo", description = "Filtra juegos compatibles con la cantidad de jugadores")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Resultados obtenidos"),
            @ApiResponse(responseCode = "400", description = "Numero de jugadores fuera de rango",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public List<JuegoResponse> buscarParaGrupo(
            @Parameter(description = "Numero de jugadores (1-20)", example = "5")
            @RequestParam int jugadores) {
        validarRango(jugadores, 1, 20, "jugadores");
        return mapLista(servicio.buscarParaGrupo(jugadores));
    }

    @GetMapping("/busquedas/mas-corto")
    @Operation(summary = "Buscar juego mas corto de categoria", description = "Devuelve el juego de menor duracion de una categoria exacta")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Juego encontrado",
                    content = @Content(schema = @Schema(implementation = JuegoResponse.class))),
            @ApiResponse(responseCode = "400", description = "Categoria invalida",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "No hay juegos en esa categoria",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<?> buscarMasCortoDeCategoria(
            @Parameter(description = "Nombre exacto de la categoria (1-60 caracteres)", example = "Estrategia")
            @RequestParam String categoria) {
        validarTexto(categoria, 60, "categoria");
        return servicio.buscarMasCortoDeCategoria(categoria)
                .<ResponseEntity<?>>map(juego -> ResponseEntity.ok(JuegoApiMapper.toApi(juego)))
                .orElseGet(() -> notFound("No hay juegos en la categoria " + categoria));
    }

    @GetMapping("/busquedas/resumen-categorias")
    @Operation(summary = "Resumen por categorias", description = "Agrupa juegos por categoria filtrando por minimo de juegos")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Resumen obtenido"),
            @ApiResponse(responseCode = "400", description = "Minimo invalido",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public List<ResumenCategoriaResponse> buscarCategoriasConMinimoDeJuegos(
            @Parameter(description = "Cantidad minima de juegos por categoria (>= 1)", example = "2")
            @RequestParam int minimo) {
        if (minimo < 1) {
            throw new IllegalArgumentException("El parametro 'minimo' debe ser mayor o igual que 1");
        }
        return servicio.buscarCategoriasConMinimoDeJuegos(minimo).stream()
                .map(JuegoApiMapper::toApi)
                .toList();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArgument(IllegalArgumentException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        String detalle = ex.getBindingResult().getAllErrors().stream()
                .map(err -> err.getDefaultMessage())
                .findFirst()
                .orElse("Peticion invalida");
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detalle);
    }

    private static List<JuegoResponse> mapLista(List<Juego> juegos) {
        return juegos.stream().map(JuegoApiMapper::toApi).toList();
    }

    private static ResponseEntity<ProblemDetail> notFound(String detalle) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, detalle));
    }

    private static void validarId(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El identificador debe ser positivo");
        }
    }

    private static void validarTexto(String valor, int max, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El parametro '" + campo + "' es obligatorio");
        }
        if (valor.length() > max) {
            throw new IllegalArgumentException("El parametro '" + campo + "' supera los " + max + " caracteres");
        }
    }

    private static void validarRango(int valor, int min, int max, String campo) {
        if (valor < min || valor > max) {
            throw new IllegalArgumentException(
                    "El parametro '" + campo + "' debe estar entre " + min + " y " + max);
        }
    }
}
