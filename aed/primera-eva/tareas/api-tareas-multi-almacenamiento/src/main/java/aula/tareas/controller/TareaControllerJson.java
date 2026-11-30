package aula.tareas.controller;

import aula.tareas.api.TareaRequest;
import aula.tareas.api.TareaResponse;
import aula.tareas.mapper.TareaMapperApi;
import aula.tareas.modelo.Tarea;
import aula.tareas.service.ITareaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/json/tareas")
@Tag(name = "JSON", description = "Operaciones sobre tareas almacenadas en JSON")
public class TareaControllerJson {
    private final ITareaService servicio;

    public TareaControllerJson(@Qualifier("tareaServiceJson") ITareaService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Listar tareas", description = "Recupera todas las tareas del almacén JSON")
    @ApiResponse(responseCode = "200", description = "Listado de tareas obtenido correctamente")
    public List<TareaResponse> listar() {
        return servicio.listar().stream()
                .map(TareaMapperApi::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar tarea por ID", description = "Recupera una tarea por su identificador")
    @ApiResponse(responseCode = "200", description = "Tarea encontrada")
    @ApiResponse(responseCode = "404", description = "Tarea no encontrada")
    public ResponseEntity<TareaResponse> buscar(@PathVariable long id) {
        return servicio.buscar(id)
                .map(t -> ResponseEntity.ok(TareaMapperApi.toResponse(t)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear tarea", description = "Registra una nueva tarea en el almacén JSON")
    @ApiResponse(responseCode = "201", description = "Tarea creada satisfactoriamente")
    @ApiResponse(responseCode = "400", description = "Título inválido o en blanco")
    public ResponseEntity<TareaResponse> crear(@Valid @RequestBody TareaRequest request, UriComponentsBuilder ucb) {
        Tarea creada = servicio.crear(request);
        URI uri = ucb.path("/api/json/tareas/{id}").buildAndExpand(creada.identificador()).toUri();
        return ResponseEntity.created(uri).body(TareaMapperApi.toResponse(creada));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar tarea", description = "Actualiza los datos de una tarea existente")
    @ApiResponse(responseCode = "200", description = "Tarea actualizada correctamente")
    @ApiResponse(responseCode = "400", description = "Título inválido o en blanco")
    @ApiResponse(responseCode = "404", description = "Tarea no encontrada")
    public ResponseEntity<TareaResponse> actualizar(@PathVariable long id, @Valid @RequestBody TareaRequest request) {
        return servicio.actualizar(id, request)
                .map(t -> ResponseEntity.ok(TareaMapperApi.toResponse(t)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar tarea", description = "Elimina una tarea por su identificador")
    @ApiResponse(responseCode = "204", description = "Tarea eliminada satisfactoriamente")
    @ApiResponse(responseCode = "404", description = "Tarea no encontrada")
    public ResponseEntity<Void> eliminar(@PathVariable long id) {
        boolean eliminada = servicio.eliminar(id);
        if (eliminada) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
