package ies.puesto.salas.service;

import ies.puesto.salas.mapper.SalaDominioMapper;
import ies.puesto.salas.model.DatosSala;
import ies.puesto.salas.model.Sala;
import ies.puesto.salas.repository.ISalaRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SalaService implements ISalaService {

    private final ISalaRepository repository;

    public SalaService(ISalaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Sala> listar() {
        return repository.listar();
    }

    @Override
    public Optional<Sala> buscarPorId(long id) {
        return repository.buscarPorId(id);
    }

    @Override
    public Sala crear(DatosSala datos) {
        long id = repository.crear(datos);
        return SalaDominioMapper.aSala(id, datos);
    }

    @Override
    public Optional<Sala> actualizar(long id, DatosSala datos) {
        return repository.actualizar(id, datos);
    }

    @Override
    public boolean eliminar(long id) {
        return repository.eliminar(id);
    }

    @Override
    public List<Sala> buscarPorNombre(String texto) {
        return repository.buscarPorNombre(texto);
    }

    @Override
    public List<Sala> buscarPorTematicaYDuracion(String tematica, int maxMinutos) {
        return repository.buscarPorTematicaYDuracion(tematica, maxMinutos);
    }

    @Override
    public Optional<Sala> buscarMasBarataParaGrupo(int jugadores, int maxMinutos) {
        return repository.buscarMasBarataParaGrupo(jugadores, maxMinutos);
    }
}
