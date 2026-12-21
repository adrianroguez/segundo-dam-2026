package ies.puesto.salas.repository;

import ies.puesto.salas.model.DatosSala;
import ies.puesto.salas.model.Sala;

import java.util.List;
import java.util.Optional;

/**
 * Define las operaciones de persistencia disponibles sobre las salas.
 */
public interface ISalaRepository {

    /**
     * Lista todas las salas ordenadas por id ascendente.
     *
     * @return lista de salas o lista vacia si no hay registros
     */
    List<Sala> listar();

    /**
     * Busca una sala por su identificador.
     *
     * @param id identificador positivo de la sala
     * @return sala encontrada o vacio si no existe
     */
    Optional<Sala> buscarPorId(long id);

    /**
     * Crea una nueva sala con los datos indicados.
     *
     * @param datos datos de la sala a guardar
     * @return identificador generado en persistencia
     */
    long crear(DatosSala datos);

    /**
     * Actualiza los datos de una sala existente conservando su id.
     *
     * @param id identificador de la sala a modificar
     * @param datos nuevos datos completos de la sala
     * @return sala actualizada o vacio si no existe
     */
    Optional<Sala> actualizar(long id, DatosSala datos);

    /**
     * Elimina una sala por su identificador.
     *
     * @param id identificador de la sala a eliminar
     * @return true si se elimino una fila, false si no existia
     */
    boolean eliminar(long id);

    /**
     * Busca salas cuyo nombre contiene literalmente el texto dado,
     * distinguiendo mayusculas, minusculas y tildes, ordenadas por id ascendente.
     *
     * @param texto fragmento literal a buscar en el nombre
     * @return lista de salas coincidentes o lista vacia
     */
    List<Sala> buscarPorNombre(String texto);

    /**
     * Busca salas de una tematica exacta con duracion menor o igual al limite,
     * ordenadas por duracion ascendente y luego por id ascendente.
     *
     * @param tematica tematica exacta de la sala
     * @param maxMinutos duracion maxima permitida en minutos
     * @return lista de salas coincidentes o lista vacia
     */
    List<Sala> buscarPorTematicaYDuracion(String tematica, int maxMinutos);

    /**
     * Busca la sala mas barata que admite al numero de jugadores y cabe en el
     * tiempo maximo, desempatando por id ascendente.
     *
     * @param jugadores numero de integrantes del grupo
     * @param maxMinutos duracion maxima disponible en minutos
     * @return sala elegida o vacio si ninguna cumple los filtros
     */
    Optional<Sala> buscarMasBarataParaGrupo(int jugadores, int maxMinutos);
}
