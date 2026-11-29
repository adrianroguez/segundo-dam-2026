package ies.puesto.peliculas.repository;

import ies.puesto.peliculas.model.Pelicula;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz que define las operaciones de acceso a datos para las peliculas.
 */
public interface PeliculaRepository {

    /**
     * Recupera la lista con todas las peliculas registradas.
     *
     * @return lista de objetos Pelicula ordenadas por codigo
     */
    List<Pelicula> buscarTodas();

    /**
     * Busca una pelicula por su codigo identificador.
     *
     * @param identificador codigo unico de la pelicula
     * @return Optional con la pelicula si existe, o vacio si no se encuentra
     */
    Optional<Pelicula> buscarPorCodigo(String identificador);

    /**
     * Inserta una nueva pelicula en el repositorio solo si no existe previamente.
     *
     * @param pelicula objeto con los datos de la pelicula a registrar
     * @return true si la pelicula fue insertada, false si ya existia
     */
    boolean insertarSiAusente(Pelicula pelicula);

    /**
     * Actualiza los datos de una pelicula existente.
     *
     * @param pelicula objeto con los datos actualizados de la pelicula
     * @return true si se actualizo correctamente, false si no existia
     */
    boolean actualizarSiExiste(Pelicula pelicula);

    /**
     * Elimina una pelicula del repositorio a partir de su identificador.
     *
     * @param identificador codigo unico de la pelicula a eliminar
     * @return true si fue eliminada, false en caso contrario
     */
    boolean eliminar(String identificador);
}
