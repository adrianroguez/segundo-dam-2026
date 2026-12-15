package ies.puesto.talleres.mapper;

import ies.puesto.talleres.model.DatosTaller;
import ies.puesto.talleres.model.Taller;

public final class TallerDominioMapper {
    private TallerDominioMapper() {
    }

    public static Taller aTaller(long id, DatosTaller datos) {
        return new Taller(id, datos.nombreSolicitado(), datos.categoriaSolicitada(), datos.precioSolicitado(), datos.minParticipantesSolicitado(), datos.maxParticipantesSolicitado(), datos.duracionSolicitada());
    }
}
