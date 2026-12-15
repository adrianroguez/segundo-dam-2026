package ies.puesto.talleres.mapper;

import ies.puesto.talleres.api.TallerRequest;
import ies.puesto.talleres.api.TallerResponse;
import ies.puesto.talleres.model.DatosTaller;
import ies.puesto.talleres.model.Taller;

public final class TallerApiMapper {
    private TallerApiMapper() {
    }

    public static DatosTaller toDomain(TallerRequest request) {
        return new DatosTaller(request.nombre(), request.categoria(), request.precioCentimos(), request.minParticipantes(), request.maxParticipantes(), request.duracionMinutos());
    }

    public static TallerResponse toApi(Taller taller) {
        return new TallerResponse(taller.getIdentificador(), taller.getTitulo(), taller.getCategoriaCultural(), taller.getCosteEnCentimos(), taller.getParticipantesMinimos(), taller.getParticipantesMaximos(), taller.getMinutosDeSesion());
    }
}
