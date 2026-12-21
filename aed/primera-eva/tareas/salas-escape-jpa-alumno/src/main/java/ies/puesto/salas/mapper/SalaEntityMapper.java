package ies.puesto.salas.mapper;

import ies.puesto.salas.entity.SalaEntity;
import ies.puesto.salas.model.DatosSala;
import ies.puesto.salas.model.Sala;

public final class SalaEntityMapper {

    private SalaEntityMapper() {
    }

    public static SalaEntity toEntity(DatosSala datos) {
        return new SalaEntity(
                datos.nombreSolicitado(),
                datos.tematicaSolicitada(),
                datos.precioSolicitado(),
                datos.minJugadoresSolicitado(),
                datos.maxJugadoresSolicitado(),
                datos.duracionSolicitada());
    }

    public static Sala toDomain(SalaEntity entity) {
        return new Sala(
                entity.getId(),
                entity.getNombre(),
                entity.getTematica(),
                entity.getPrecioCentimos(),
                entity.getMinJugadores(),
                entity.getMaxJugadores(),
                entity.getDuracionMinutos());
    }

    public static void actualizarEntidad(SalaEntity entidad, DatosSala datos) {
        entidad.actualizarDatos(
                datos.nombreSolicitado(),
                datos.tematicaSolicitada(),
                datos.precioSolicitado(),
                datos.minJugadoresSolicitado(),
                datos.maxJugadoresSolicitado(),
                datos.duracionSolicitada());
    }
}
