package aula.tareas.service;

import aula.tareas.api.TareaRequest;
import aula.tareas.modelo.Tarea;
import java.util.List;
import java.util.Optional;

public interface ITareaService {

    /**
     * Recupera todas las tareas registradas en el almacenamiento correspondiente.
     *
     * @return lista de tareas, que puede estar vacia si no hay ninguna registrada.
     */
    List<Tarea> listar();

    /**
     * Busca una tarea a partir de su identificador unico.
     *
     * @param id identificador de la tarea a buscar.
     * @return un Optional con la tarea encontrada, o vacio si el ID no existe.
     */
    Optional<Tarea> buscar(long id);

    /**
     * Registra una nueva tarea en el sistema a partir de la peticion recibida.
     *
     * @param request datos de la tarea a crear.
     * @return la tarea guardada con su identificador generado.
     */
    Tarea crear(TareaRequest request);

    /**
     * Actualiza el contenido de una tarea existente identificada por su ID.
     *
     * @param id      identificador de la tarea a actualizar.
     * @param request nuevos datos para la tarea.
     * @return un Optional con la tarea actualizada, o vacio si el ID no existe.
     */
    Optional<Tarea> actualizar(long id, TareaRequest request);

    /**
     * Elimina una tarea del sistema segun su identificador.
     *
     * @param id identificador de la tarea a eliminar.
     * @return true si la tarea existia y se elimino correctamente; false si no
     *         existia.
     */
    boolean eliminar(long id);
}
