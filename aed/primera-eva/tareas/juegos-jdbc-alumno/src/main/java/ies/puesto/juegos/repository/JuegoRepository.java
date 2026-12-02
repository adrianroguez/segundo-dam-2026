package ies.puesto.juegos.repository;

import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.model.NuevoJuego;
import ies.puesto.juegos.model.ResumenCategoria;

import java.util.List;
import java.util.Optional;

public interface JuegoRepository {
    /** Lista todos los juegos ordenados por identificador ascendente. */
    List<Juego> listar();

    /** Busca un juego por su identificador. */
    Optional<Juego> buscarPorId(long id);

    /** Inserta un nuevo juego y devuelve el juego con el identificador generado. */
    Juego crear(NuevoJuego juego);

    /** Actualiza un juego existente y devuelve verdadero si se modifico alguna fila. */
    boolean actualizar(Juego juego);

    /** Elimina un juego por su identificador y devuelve verdadero si se elimino alguna fila. */
    boolean eliminar(long id);

    /** Busca juegos cuyo nombre contenga el texto dado, ordenados por nombre e identificador. */
    List<Juego> buscarPorNombre(String texto);

    /** Busca juegos por intervalo inclusivo de precio y duracion maxima, ordenados por precio e identificador. */
    List<Juego> buscarPorPrecioYDuracion(int desde, int hasta, int maxMinutos);

    /** Busca juegos aptos para la cantidad de jugadores indicada, ordenados por duracion e identificador. */
    List<Juego> buscarParaGrupo(int jugadores);

    /** Busca el juego de menor duracion de una categoria exacta, desempatando por identificador. */
    Optional<Juego> buscarMasCortoDeCategoria(String categoria);

    /** Agrupa los juegos por categoria con un minimo de registros, ordenados por cantidad descendente y categoria ascendente. */
    List<ResumenCategoria> buscarCategoriasConMinimoDeJuegos(int minimo);
}
