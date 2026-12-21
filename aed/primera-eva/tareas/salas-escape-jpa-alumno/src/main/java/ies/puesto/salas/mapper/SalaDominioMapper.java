package ies.puesto.salas.mapper;

import ies.puesto.salas.model.DatosSala;
import ies.puesto.salas.model.Sala;

public final class SalaDominioMapper {
    private SalaDominioMapper() {
    }

    public static Sala aSala(long id, DatosSala datos) {
        return new Sala(
                id,
                datos.nombreSolicitado(),
                datos.tematicaSolicitada(),
                datos.precioSolicitado(),
                datos.minJugadoresSolicitado(),
                datos.maxJugadoresSolicitado(),
                datos.duracionSolicitada());
    }
}
