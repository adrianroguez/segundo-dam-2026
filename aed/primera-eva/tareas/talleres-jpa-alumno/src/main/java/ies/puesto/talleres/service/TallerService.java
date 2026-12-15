package ies.puesto.talleres.service;

import ies.puesto.talleres.mapper.TallerDominioMapper;
import ies.puesto.talleres.model.DatosTaller;
import ies.puesto.talleres.model.Taller;
import ies.puesto.talleres.repository.ITallerRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service("tallerService")
public class TallerService implements ITallerService {

    private final ITallerRepository repository;

    public TallerService(@Qualifier("tallerJpaRepository") ITallerRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Taller> listar() {
        return repository.listar();
    }

    @Override
    public Optional<Taller> buscarPorId(long id) {
        return repository.buscarPorId(id);
    }

    @Override
    public Taller crear(DatosTaller datos) {
        long id = repository.crear(datos);
        return TallerDominioMapper.aTaller(id, datos);
    }

    @Override
    public Optional<Taller> actualizar(long id, DatosTaller datos) {
        return repository.actualizar(id, datos);
    }

    @Override
    public boolean eliminar(long id) {
        return repository.eliminar(id);
    }

    @Override
    public List<Taller> buscarPorNombre(String texto) {
        return repository.buscarPorNombre(texto);
    }

    @Override
    public List<Taller> buscarPorCategoriaYDuracion(String categoria, int maxMinutos) {
        return repository.buscarPorCategoriaYDuracion(categoria, maxMinutos);
    }

    @Override
    public Optional<Taller> buscarMasBaratoParaGrupo(int participantes, int maxMinutos) {
        return repository.buscarMasBaratoParaGrupo(participantes, maxMinutos);
    }
}
