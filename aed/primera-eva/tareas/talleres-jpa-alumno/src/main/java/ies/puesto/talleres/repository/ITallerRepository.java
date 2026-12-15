package ies.puesto.talleres.repository;

import ies.puesto.talleres.model.DatosTaller;
import ies.puesto.talleres.model.Taller;

import java.util.List;
import java.util.Optional;

/**
 * Documenta las operaciones de la interfaz que se pueden realizar sobre los talleres.
 * ITallerRepository
 * Contrato de acceso a datos del dominio de talleres.
 */
public interface ITallerRepository {

    /**
     * Obtiene todos los talleres registrados.
     *
     * @return lista de talleres existentes
     */
    List<Taller> listar();

    /**
     * Busca un taller por su identificador unico.
     *
     * @param id identificador del taller
     * @return taller encontrado o vacio si no existe
     */
    Optional<Taller> buscarPorId(long id);

    /**
     * Persiste un nuevo taller y devuelve su identificador generado.
     *
     * @param datos datos del taller a crear
     * @return identificador asignado al nuevo taller
     */
    long crear(DatosTaller datos);

    /**
     * Actualiza los datos de un taller existente.
     *
     * @param id identificador del taller a modificar
     * @param datos nuevos datos del taller
     * @return taller actualizado o vacio si el identificador no existe
     */
    Optional<Taller> actualizar(long id, DatosTaller datos);

    /**
     * Elimina un taller por su identificador.
     *
     * @param id identificador del taller a eliminar
     * @return true si se elimino algun registro, false en caso contrario
     */
    boolean eliminar(long id);

    /**
     * Busca talleres cuyo nombre contiene el texto literal indicado.
     *
     * @param texto fragmento literal a buscar en el nombre
     * @return lista de talleres coincidentes
     */
    List<Taller> buscarPorNombre(String texto);

    /**
     * Busca talleres de una categoria con duracion menor o igual al limite indicado.
     *
     * @param categoria categoria cultural exacta
     * @param maxMinutos duracion maxima en minutos
     * @return lista de talleres filtrados
     */
    List<Taller> buscarPorCategoriaYDuracion(String categoria, int maxMinutos);

    /**
     * Busca el taller mas economico valido para un grupo y una duracion maxima.
     *
     * @param participantes numero de participantes del grupo
     * @param maxMinutos duracion maxima en minutos
     * @return taller mas barato que cumple los filtros o vacio si no hay candidatos
     */
    Optional<Taller> buscarMasBaratoParaGrupo(int participantes, int maxMinutos);
}
