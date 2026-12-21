package ies.puesto.salas.service;

import ies.puesto.salas.model.DatosSala;
import ies.puesto.salas.model.Sala;

import java.util.List;
import java.util.Optional;

/**
 * Define las operaciones de negocio disponibles sobre el catalogo de salas.
 */
public interface ISalaService {

    /**
     * Lista todas las salas ordenadas por id ascendente.
     *
     * @return lista de salas o lista vacia si no hay registros
     */
    List<Sala> listar();

    /**
     * Consulta una sala por su identificador.
     *
     * @param id identificador positivo de la sala
     * @return sala encontrada o vacio si no existe
     */
    Optional<Sala> buscarPorId(long id);

    /**
     * Da de alta una nueva sala y devuelve el objeto creado con su id generado.
     *
     * @param datos datos validados de la sala a crear
     * @return sala creada con el identificador asignado
     */
    Sala crear(DatosSala datos);

    /**
     * Actualiza una sala existente conservando su identificador.
     *
     * @param id identificador de la sala a actualizar
     * @param datos nuevos datos completos de la sala
     * @return sala actualizada o vacio si no existe
     */
    Optional<Sala> actualizar(long id, DatosSala datos);

    /**
     * Elimina una sala existente por su identificador.
     *
     * @param id identificador de la sala a eliminar
     * @return true si fue eliminada, false si no existia
     */
    boolean eliminar(long id);

    /**
     * Busca salas cuyo nombre contiene literalmente el texto indicado,
     * respetando mayusculas, minusculas y tildes, ordenadas por id ascendente.
     *
     * @param texto fragmento literal a buscar
     * @return lista de salas coincidentes o lista vacia
     */
    List<Sala> buscarPorNombre(String texto);

    /**
     * Busca salas de la tematica exacta cuya duracion no supera el maximo,
     * ordenadas por duracion ascendente y luego por id ascendente.
     *
     * @param tematica tematica exacta de la sala
     * @param maxMinutos duracion maxima permitida en minutos
     * @return lista de salas coincidentes o lista vacia
     */
    List<Sala> buscarPorTematicaYDuracion(String tematica, int maxMinutos);

    /**
     * Selecciona la sala mas barata valida para el tamano del grupo y el
     * tiempo disponible, desempatando por id ascendente.
     *
     * @param jugadores numero de jugadores del grupo
     * @param maxMinutos duracion maxima disponible en minutos
     * @return sala seleccionada o vacio si ninguna cumple los filtros
     */
    Optional<Sala> buscarMasBarataParaGrupo(int jugadores, int maxMinutos);
}
