package ies.puesto.salas.mapper;

import ies.puesto.salas.api.SalaRequest;
import ies.puesto.salas.api.SalaResponse;
import ies.puesto.salas.model.DatosSala;
import ies.puesto.salas.model.Sala;

public final class SalaApiMapper {
    private SalaApiMapper() {
    }

    public static DatosSala toDomain(SalaRequest request) {
        return new DatosSala(
                request.nombre(),
                request.tematica(),
                request.precioCentimos(),
                request.minJugadores(),
                request.maxJugadores(),
                request.duracionMinutos());
    }

    public static SalaResponse toApi(Sala sala) {
        return new SalaResponse(
                sala.getIdentificador(),
                sala.getTitulo(),
                sala.getTematicaDeEscape(),
                sala.getCosteEnCentimos(),
                sala.getJugadoresMinimos(),
                sala.getJugadoresMaximos(),
                sala.getMinutosDeJuego());
    }
}
