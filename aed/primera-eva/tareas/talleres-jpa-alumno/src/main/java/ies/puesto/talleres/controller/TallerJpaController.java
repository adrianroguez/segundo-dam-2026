package ies.puesto.talleres.controller;

import ies.puesto.talleres.api.TallerRequest;
import ies.puesto.talleres.api.TallerResponse;
import ies.puesto.talleres.mapper.TallerApiMapper;
import ies.puesto.talleres.model.DatosTaller;
import ies.puesto.talleres.model.Taller;
import ies.puesto.talleres.service.ITallerService;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Qualifier;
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

    public TallerJpaController(@Qualifier("tallerService") ITallerService service) {
        this.service = service;
    }

    @GetMapping
    @ApiResponses(

    )
    public List<TallerResponse> listar() {
        List<Taller> list = service.listar();
        List<TallerResponse> responseList = new ArrayList<>();
        for (Taller taller : list) {
            responseList.add(TallerApiMapper.toApi(taller));
        }
        return responseList;
    }

    @GetMapping("/{id}")
    @ApiResponses(

    )
    public ResponseEntity<TallerResponse> buscarPorId(@PathVariable("id") long id) {
        Optional<Taller> exists = service.buscarPorId(id);
        if (exists.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        TallerResponse response = TallerApiMapper.toApi(exists.get());
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @ApiResponses(

    )
    public ResponseEntity<TallerResponse> crear(@RequestBody TallerRequest request) {
        if (request.minParticipantes() > request.maxParticipantes()) {
            return ResponseEntity.badRequest().build();
        }
        DatosTaller datosTaller = TallerApiMapper.toDomain(request);
        Taller created = service.crear(datosTaller);
        TallerResponse response = TallerApiMapper.toApi(created);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @ApiResponses(

    )
    public ResponseEntity<TallerResponse> actualizar(
            @PathVariable("id") long id,
            @RequestBody TallerRequest request) {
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
    @ApiResponses(

    )
    public ResponseEntity<TallerResponse> eliminar(@PathVariable("id") long id) {
        boolean deleted = service.eliminar(id);
        if (!deleted) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/busquedas/nombre")
    @ApiResponses(

    )
    public List<TallerResponse> buscarPorNombre(@RequestParam("texto") String texto) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @GetMapping("/busquedas/categoria-y-duracion")
    @ApiResponses(

    )
    public List<TallerResponse> buscarPorCategoriaYDuracion(
            @RequestParam("categoria") String categoria,
            @RequestParam("maxMinutos") int maxMinutos) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @GetMapping("/busquedas/mas-barato-para-grupo")
    @ApiResponses(

    )
    public ResponseEntity<TallerResponse> buscarMasBaratoParaGrupo(
            @RequestParam("participantes") int participantes,
            @RequestParam("maxMinutos") int maxMinutos) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }
}
