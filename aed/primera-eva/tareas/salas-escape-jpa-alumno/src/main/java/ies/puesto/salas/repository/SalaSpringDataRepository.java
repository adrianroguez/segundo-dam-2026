package ies.puesto.salas.repository;

import ies.puesto.salas.entity.SalaEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Repositorio Spring Data JPA con las consultas especificas del catalogo de salas.
 */
public interface SalaSpringDataRepository extends JpaRepository<SalaEntity, Long> {

    @Query("SELECT s FROM SalaEntity s WHERE LOCATE(:texto, s.nombre) > 0 ORDER BY s.id ASC")
    List<SalaEntity> buscarPorNombreLiteral(@Param("texto") String texto);

    @Query("SELECT s FROM SalaEntity s WHERE s.tematica = :tematica AND s.duracionMinutos <= :maxMinutos ORDER BY s.duracionMinutos ASC, s.id ASC")
    List<SalaEntity> buscarPorTematicaYDuracion(@Param("tematica") String tematica, @Param("maxMinutos") int maxMinutos);

    @Query("SELECT s FROM SalaEntity s WHERE s.minJugadores <= :jugadores AND s.maxJugadores >= :jugadores AND s.duracionMinutos <= :maxMinutos ORDER BY s.precioCentimos ASC, s.id ASC")
    List<SalaEntity> buscarCandidatosParaGrupo(@Param("jugadores") int jugadores, @Param("maxMinutos") int maxMinutos, Pageable pagina);

    @Modifying
    @Query("DELETE FROM SalaEntity s WHERE s.id = :id")
    int eliminarPorId(@Param("id") long id);
}
