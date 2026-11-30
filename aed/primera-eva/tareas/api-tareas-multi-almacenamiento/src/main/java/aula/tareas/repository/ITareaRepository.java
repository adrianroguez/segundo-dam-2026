package aula.tareas.repository;

import aula.tareas.modelo.Tarea;
import java.util.List;
import java.util.Optional;

public interface ITareaRepository {

    /**
     * Obtiene todas las tareas persistidas.
     *
     * @return lista de tareas, vacia si no hay registros.
     */
    List<Tarea> findAll();

    /**
     * Localiza una tarea mediante su clave identificadora.
     *
     * @param id identificador de la tarea.
     * @return Optional con la tarea si existe, o vacio si no se encuentra.
     */
    Optional<Tarea> findById(long id);

    /**
     * Persiste una nueva tarea y le asigna un identificador.
     *
     * @param tarea datos de la tarea a crear.
     * @return la tarea persistida con su ID correspondiente.
     */
    Tarea create(Tarea tarea);

    /**
     * Actualiza los datos de una tarea preexistente.
     *
     * @param tarea tarea con los datos actualizados y su ID correspondiente.
     * @return Optional con la tarea actualizada, o vacio si no existia ningun
     *         registro previo con ese ID.
     */
    Optional<Tarea> update(Tarea tarea);

    /**
     * Suprime una tarea de la persistencia a partir de su ID.
     *
     * @param id identificador de la tarea a eliminar.
     * @return true si se elimino con exito, false si el ID no existia.
     */
    boolean delete(long id);
}
