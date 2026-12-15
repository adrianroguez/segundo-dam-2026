package ies.puesto.talleres.mapper;

import ies.puesto.talleres.entity.TallerEntity;
import ies.puesto.talleres.model.DatosTaller;
import ies.puesto.talleres.model.Taller;

public final class TallerEntityMapper {

    private TallerEntityMapper() {
    }

    public static TallerEntity toEntity(DatosTaller datos) {
        return new TallerEntity(datos.nombreSolicitado(), datos.categoriaSolicitada(), datos.precioSolicitado(), datos.minParticipantesSolicitado(), datos.maxParticipantesSolicitado(), datos.duracionSolicitada());
    }

    public static Taller toDomain(TallerEntity entity) {
        return new Taller(entity.getId(), entity.getNombre(), entity.getCategoria(), entity.getPrecioCentimos(), entity.getMinParticipantes(), entity.getMaxParticipantes(), entity.getDuracionMinutos());
    }

    public static void actualizarEntidad(TallerEntity entidad, DatosTaller datos) {
        entidad.actualizarDatos(datos.nombreSolicitado(), datos.categoriaSolicitada(), datos.precioSolicitado(), datos.minParticipantesSolicitado(), datos.maxParticipantesSolicitado(), datos.duracionSolicitada());
    }
}
