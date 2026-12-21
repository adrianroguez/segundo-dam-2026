package ies.puesto.salas.repository;

import ies.puesto.salas.entity.SalaEntity;
import ies.puesto.salas.mapper.SalaEntityMapper;
import ies.puesto.salas.model.DatosSala;
import ies.puesto.salas.model.Sala;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public class SalaJpaRepository implements ISalaRepository {

    private final SalaSpringDataRepository jpaRepository;

    public SalaJpaRepository(SalaSpringDataRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<Sala> listar() {
        return jpaRepository.findAll(Sort.by(Sort.Direction.ASC, "id")).stream()
                .map(SalaEntityMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Sala> buscarPorId(long id) {
        return jpaRepository.findById(id).map(SalaEntityMapper::toDomain);
    }

    @Override
    @Transactional
    public long crear(DatosSala datos) {
        SalaEntity guardada = jpaRepository.save(SalaEntityMapper.toEntity(datos));
        return guardada.getId();
    }

    @Override
    @Transactional
    public Optional<Sala> actualizar(long id, DatosSala datos) {
        return jpaRepository.findById(id).map(entidad -> {
            SalaEntityMapper.actualizarEntidad(entidad, datos);
            return SalaEntityMapper.toDomain(entidad);
        });
    }

    @Override
    @Transactional
    public boolean eliminar(long id) {
        return jpaRepository.eliminarPorId(id) > 0;
    }

    @Override
    public List<Sala> buscarPorNombre(String texto) {
        return jpaRepository.buscarPorNombreLiteral(texto).stream()
                .map(SalaEntityMapper::toDomain)
                .toList();
    }

    @Override
    public List<Sala> buscarPorTematicaYDuracion(String tematica, int maxMinutos) {
        return jpaRepository.buscarPorTematicaYDuracion(tematica, maxMinutos).stream()
                .map(SalaEntityMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Sala> buscarMasBarataParaGrupo(int jugadores, int maxMinutos) {
        return jpaRepository.buscarCandidatosParaGrupo(jugadores, maxMinutos, PageRequest.of(0, 1)).stream()
                .findFirst()
                .map(SalaEntityMapper::toDomain);
    }
}
