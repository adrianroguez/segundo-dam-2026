package ies.puesto.juegos.service;

import ies.puesto.juegos.mapper.JuegoDominioMapper;
import ies.puesto.juegos.model.DatosJuego;
import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.model.ResumenCategoria;
import ies.puesto.juegos.repository.JuegoRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class JuegoService implements IJuegoService {
    private final JuegoRepository repository;

    public JuegoService(JuegoRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Juego> listar() {
        return repository.listar();
    }

    @Override
    public Optional<Juego> buscarPorId(long id) {
        return repository.buscarPorId(id);
    }

    @Override
    public Juego crear(DatosJuego datos) {
        return repository.crear(JuegoDominioMapper.aNuevoJuego(datos));
    }

    @Override
    public Optional<Juego> actualizar(long id, DatosJuego datos) {
        Juego juego = JuegoDominioMapper.aJuego(id, datos);
        return repository.actualizar(juego) ? Optional.of(juego) : Optional.empty();
    }

    @Override
    public boolean eliminar(long id) {
        return repository.eliminar(id);
    }

    @Override
    public List<Juego> buscarPorNombre(String texto) {
        return repository.buscarPorNombre(texto);
    }

    @Override
    public List<Juego> buscarPorPrecioYDuracion(int desde, int hasta, int maxMinutos) {
        return repository.buscarPorPrecioYDuracion(desde, hasta, maxMinutos);
    }

    @Override
    public List<Juego> buscarParaGrupo(int jugadores) {
        return repository.buscarParaGrupo(jugadores);
    }

    @Override
    public Optional<Juego> buscarMasCortoDeCategoria(String categoria) {
        return repository.buscarMasCortoDeCategoria(categoria);
    }

    @Override
    public List<ResumenCategoria> buscarCategoriasConMinimoDeJuegos(int minimo) {
        return repository.buscarCategoriasConMinimoDeJuegos(minimo);
    }
}
