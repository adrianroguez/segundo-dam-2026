package ies.puesto.talleres.service;

import ies.puesto.talleres.model.DatosTaller;
import ies.puesto.talleres.model.Taller;

import java.util.List;
import java.util.Optional;

/**
 * Documenta las operaciones de la api que se pueden realizar sobre los talleres.
 * ITallerService
 * Contrato de la capa de servicio para gestionar talleres.
 */
public interface ITallerService {

    /**
     * Lista todos los talleres disponibles.
     *
     * @return lista completa de talleres
     */
    List<Taller> listar();

    /**
     * Obtiene un taller a partir de su identificador.
     *
     * @param id identificador del taller
     * @return taller encontrado o vacio si no existe
     */
    Optional<Taller> buscarPorId(long id);

    /**
     * Crea un nuevo taller con los datos proporcionados.
     *
     * @param datos datos de entrada del taller
     * @return taller creado con su identificador generado
     */
    Taller crear(DatosTaller datos);

    /**
     * Modifica un taller existente manteniendo su identificador.
     *
     * @param id identificador del taller a actualizar
     * @param datos nuevos datos del taller
     * @return taller actualizado o vacio si no existe
     */
    Optional<Taller> actualizar(long id, DatosTaller datos);

    /**
     * Borra un taller por su identificador.
     *
     * @param id identificador del taller a eliminar
     * @return true si el taller existia y fue eliminado, false si no existia
     */
    boolean eliminar(long id);

    /**
     * Busca talleres cuyo nombre contenga el texto literal indicado.
     *
     * @param texto texto literal a localizar en el nombre
     * @return lista de talleres coincidentes
     */
    List<Taller> buscarPorNombre(String texto);

    /**
     * Filtra talleres por categoria exacta y duracion maxima permitida.
     *
     * @param categoria categoria cultural a filtrar
     * @param maxMinutos limite maximo de duracion en minutos
     * @return lista de talleres que cumplen ambos criterios
     */
    List<Taller> buscarPorCategoriaYDuracion(String categoria, int maxMinutos);

    /**
     * Selecciona el taller mas barato apto para el grupo y la duracion maxima indicados.
     *
     * @param participantes tamano del grupo de participantes
     * @param maxMinutos duracion maxima aceptada en minutos
     * @return taller mas economico compatible o vacio si ninguno encaja
     */
    Optional<Taller> buscarMasBaratoParaGrupo(int participantes, int maxMinutos);
}
