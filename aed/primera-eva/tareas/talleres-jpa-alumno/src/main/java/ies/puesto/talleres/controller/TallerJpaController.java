package ies.puesto.talleres.controller;

import ies.puesto.talleres.api.TallerRequest;
import ies.puesto.talleres.api.TallerResponse;
import ies.puesto.talleres.mapper.TallerApiMapper;
import ies.puesto.talleres.model.DatosTaller;
import ies.puesto.talleres.model.Taller;
import ies.puesto.talleres.service.ITallerService;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/talleres")
public class TallerJpaController {
    private final ITallerService service;

    public TallerJpaController(ITallerService service) {
        this.service = service;
    }

    @GetMapping
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de talleres obtenida correctamente")
    })
    public List<TallerResponse> listar() {
        List<Taller> list = service.listar();
        List<TallerResponse> responseList = new ArrayList<>();
        for (Taller taller : list) {
            responseList.add(TallerApiMapper.toApi(taller));
        }
        return responseList;
    }

    @GetMapping("/{id}")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Taller encontrado"),
            @ApiResponse(responseCode = "400", description = "Identificador invalido"),
            @ApiResponse(responseCode = "404", description = "Taller no encontrado")
    })
    public ResponseEntity<TallerResponse> buscarPorId(@PathVariable("id") @Min(1) long id) {
        Optional<Taller> exists = service.buscarPorId(id);
        if (exists.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        TallerResponse response = TallerApiMapper.toApi(exists.get());
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Taller creado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos del taller invalidos")
    })
    public ResponseEntity<TallerResponse> crear(@Valid @RequestBody TallerRequest request) {
        if (request.minParticipantes() > request.maxParticipantes()) {
            return ResponseEntity.badRequest().build();
        }
        DatosTaller datosTaller = TallerApiMapper.toDomain(request);
        Taller created = service.crear(datosTaller);
        TallerResponse response = TallerApiMapper.toApi(created);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Taller actualizado correctamente"),
            @ApiResponse(responseCode = "400", description = "Identificador o datos invalidos"),
            @ApiResponse(responseCode = "404", description = "Taller no encontrado")
    })
    public ResponseEntity<TallerResponse> actualizar(
            @PathVariable("id") @Min(1) long id,
            @Valid @RequestBody TallerRequest request) {
        if (request.minParticipantes() > request.maxParticipantes()) {
            return ResponseEntity.badRequest().build();
        }
        DatosTaller datosTaller = TallerApiMapper.toDomain(request);
        Optional<Taller> updated = service.actualizar(id, datosTaller);
        if (updated.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        TallerResponse response = TallerApiMapper.toApi(updated.get());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Taller eliminado correctamente"),
            @ApiResponse(responseCode = "400", description = "Identificador invalido"),
            @ApiResponse(responseCode = "404", description = "Taller no encontrado")
    })
    public ResponseEntity<TallerResponse> eliminar(@PathVariable("id") @Min(1) long id) {
        boolean deleted = service.eliminar(id);
        if (!deleted) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/busquedas/nombre")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Busqueda por nombre completada"),
            @ApiResponse(responseCode = "400", description = "Parametro de busqueda invalido")
    })
    public List<TallerResponse> buscarPorNombre(@RequestParam("texto") @NotBlank @Size(max = 120) String texto) {
        return service.buscarPorNombre(texto).stream()
                .map(TallerApiMapper::toApi)
                .toList();
    }

    @GetMapping("/busquedas/categoria-y-duracion")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Busqueda por categoria y duracion completada"),
            @ApiResponse(responseCode = "400", description = "Filtros de busqueda invalidos")
    })
    public List<TallerResponse> buscarPorCategoriaYDuracion(
            @RequestParam("categoria") @NotBlank @Size(max = 60) String categoria,
            @RequestParam("maxMinutos") @Min(1) @Max(600) int maxMinutos) {
        return service.buscarPorCategoriaYDuracion(categoria, maxMinutos).stream()
                .map(TallerApiMapper::toApi)
                .toList();
    }

    @GetMapping("/busquedas/mas-barato-para-grupo")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Taller compatible encontrado"),
            @ApiResponse(responseCode = "400", description = "Filtros de busqueda invalidos"),
            @ApiResponse(responseCode = "404", description = "No existen talleres compatibles")
    })
    public ResponseEntity<TallerResponse> buscarMasBaratoParaGrupo(
            @RequestParam("participantes") @Min(1) @Max(20) int participantes,
            @RequestParam("maxMinutos") @Min(1) @Max(600) int maxMinutos) {
        return service.buscarMasBaratoParaGrupo(participantes, maxMinutos)
                .map(TallerApiMapper::toApi)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
