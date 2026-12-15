package ies.puesto.talleres.repository;

import ies.puesto.talleres.entity.TallerEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;


/**
 * Nota: Construye las query para cada una de las operaciones de busqueda especificas
 * TallerSpringDataRepository
 * Repositorio Spring Data JPA para consultar y eliminar entidades de talleres.
 */
public interface TallerSpringDataRepository extends JpaRepository<TallerEntity, Long> {

    /**
     * Busca talleres cuyo nombre contiene el fragmento literal indicado, distinguiendo mayusculas y tildes.
     *
     * @param texto fragmento literal a buscar dentro del nombre
     * @return lista de entidades coincidentes ordenadas por id ascendente
     */
    @Query("SELECT t FROM TallerEntity t WHERE LOCATE(:texto, t.nombre) > 0 ORDER BY t.id ASC")
    List<TallerEntity> buscarPorNombreLiteral(@Param("texto") String texto);

    /**
     * Busca talleres de una categoria exacta cuya duracion no supere el maximo indicado.
     *
     * @param categoria categoria cultural exacta del taller
     * @param maxMinutos duracion maxima permitida en minutos
     * @return lista de entidades filtradas ordenadas por duracion ascendente e id ascendente
     */
    @Query("SELECT t FROM TallerEntity t WHERE t.categoria = :categoria AND t.duracionMinutos <= :maxMinutos ORDER BY t.duracionMinutos ASC, t.id ASC")
    List<TallerEntity> buscarPorCategoriaYDuracion(@Param("categoria") String categoria, @Param("maxMinutos") int maxMinutos);

    /**
     * Busca talleres aptos para un grupo y duracion maxima, ordenados del mas barato al mas caro.
     *
     * @param participantes numero de participantes del grupo
     * @param maxMinutos duracion maxima permitida en minutos
     * @param pagina configuracion de paginacion para limitar resultados
     * @return lista paginada de entidades candidatas ordenadas por precio e id ascendentes
     */
    @Query("SELECT t FROM TallerEntity t WHERE t.minParticipantes <= :participantes AND t.maxParticipantes >= :participantes AND t.duracionMinutos <= :maxMinutos ORDER BY t.precioCentimos ASC, t.id ASC")
    List<TallerEntity> buscarCandidatosParaGrupo(@Param("participantes") int participantes, @Param("maxMinutos") int maxMinutos, Pageable pagina);

    /**
     * Elimina un taller por su identificador mediante una sentencia de borrado directa.
     *
     * @param id identificador del taller a eliminar
     * @return numero de filas eliminadas
     */
    @Modifying
    @Query("DELETE FROM TallerEntity t WHERE t.id = :id")
    int eliminarPorId(@Param("id") long id);
}
