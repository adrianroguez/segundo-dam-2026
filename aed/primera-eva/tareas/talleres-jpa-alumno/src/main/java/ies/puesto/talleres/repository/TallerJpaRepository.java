package ies.puesto.talleres.repository;

import ies.puesto.talleres.entity.TallerEntity;
import ies.puesto.talleres.mapper.TallerEntityMapper;
import ies.puesto.talleres.model.DatosTaller;
import ies.puesto.talleres.model.Taller;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository("tallerJpaRepository")
@Transactional(readOnly = true)
public class TallerJpaRepository implements ITallerRepository {

    private final TallerSpringDataRepository entidades;

    public TallerJpaRepository(TallerSpringDataRepository entidades) {
        this.entidades = entidades;
    }

    @Override
    public List<Taller> listar() {
        List<TallerEntity> list = entidades.findAll();
        return list.stream().map(TallerEntityMapper::toDomain).toList();
    }

    @Override
    public Optional<Taller> buscarPorId(long id) {
        return entidades.findById(id).map(TallerEntityMapper::toDomain);
    }

    @Override
    @Transactional
    public long crear(DatosTaller datos) {
        TallerEntity entity = entidades.save(TallerEntityMapper.toEntity(datos));
        return entity.getId();
    }

    @Override
    @Transactional
    public Optional<Taller> actualizar(long id, DatosTaller datos) {
        if (entidades.existsById(id)) {
            TallerEntity entity = entidades.findById(id).get();
            TallerEntityMapper.actualizarEntidad(entity, datos);
            TallerEntity updated = entidades.save(entity);
            return Optional.of(TallerEntityMapper.toDomain(updated));
        }
        return Optional.empty();
    }

    @Override
    @Transactional
    public boolean eliminar(long id) {
        return entidades.eliminarPorId(id) > 0;
    }

    @Override
    public List<Taller> buscarPorNombre(String texto) {
        return entidades.buscarPorNombreLiteral(texto).stream()
                .map(TallerEntityMapper::toDomain)
                .toList();
    }

    @Override
    public List<Taller> buscarPorCategoriaYDuracion(String categoria, int maxMinutos) {
        return entidades.buscarPorCategoriaYDuracion(categoria, maxMinutos).stream()
                .map(TallerEntityMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Taller> buscarMasBaratoParaGrupo(int participantes, int maxMinutos) {
        return entidades.buscarCandidatosParaGrupo(participantes, maxMinutos, PageRequest.of(0, 1))
                .stream()
                .findFirst()
                .map(TallerEntityMapper::toDomain);
    }
}
