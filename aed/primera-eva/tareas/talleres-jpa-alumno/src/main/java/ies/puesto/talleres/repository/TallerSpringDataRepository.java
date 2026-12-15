package ies.puesto.talleres.repository;

import ies.puesto.talleres.entity.TallerEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;


/**
 * Nota: Construye las query para cada una de las operaciones de busqueda especificas
 * TallerSpringDataRepository
 */

public interface TallerSpringDataRepository extends JpaRepository<TallerEntity, Long> {

    @Query
    List<TallerEntity> buscarPorNombreLiteral(String texto);

    @Query
    List<TallerEntity> buscarPorCategoriaYDuracion(String categoria, int maxMinutos);

    @Query
    List<TallerEntity> buscarCandidatosParaGrupo(int participantes, int maxMinutos, Pageable pagina);

    @Query("DELETE FROM TallerEntity t WHERE t.id = :id")
    int eliminarPorId(@Param("id") long id);
}
