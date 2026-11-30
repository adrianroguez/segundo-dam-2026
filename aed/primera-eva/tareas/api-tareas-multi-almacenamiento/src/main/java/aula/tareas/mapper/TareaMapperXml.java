package aula.tareas.mapper;

import aula.tareas.entity.TareaEntityXml;
import aula.tareas.modelo.Tarea;

public final class TareaMapperXml {
    private TareaMapperXml() {}

    public static TareaEntityXml toEntity(Tarea tarea) {
        if (tarea == null) {
            return null;
        }
        return new TareaEntityXml(tarea.identificador(), tarea.nombre());
    }

    public static Tarea toDomain(TareaEntityXml entity) {
        if (entity == null) {
            return null;
        }
        return new Tarea(entity.getIdTarea(), entity.getNombreTarea());
    }
}
