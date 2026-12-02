package ies.puesto.juegos.service;

import ies.puesto.juegos.model.DatosJuego;
import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.model.ResumenCategoria;

import java.util.List;
import java.util.Optional;

public interface IJuegoService {
    /** Obtiene el catalogo completo de juegos ordenados por identificador ascendente. */
    List<Juego> listar();

    /** Obtiene un juego por su identificador si existe. */
    Optional<Juego> buscarPorId(long id);

    /** Crea un nuevo juego a partir de los datos validados y devuelve el resultado persistido. */
    Juego crear(DatosJuego datos);

    /** Actualiza los datos de un juego existente y devuelve el juego actualizado si existia. */
    Optional<Juego> actualizar(long id, DatosJuego datos);

    /** Elimina un juego por su identificador e indica si la operacion afecto a un registro. */
    boolean eliminar(long id);

    /** Busca juegos por coincidencia parcial en el nombre, ordenados por nombre e identificador. */
    List<Juego> buscarPorNombre(String texto);

    /** Busca juegos dentro de un rango de precio y con una duracion maxima, ordenados por precio e identificador. */
    List<Juego> buscarPorPrecioYDuracion(int desde, int hasta, int maxMinutos);

    /** Busca juegos que admiten el numero de jugadores indicado, ordenados por duracion e identificador. */
    List<Juego> buscarParaGrupo(int jugadores);

    /** Busca el juego mas corto de una categoria exacta, devolviendo vacio si no hay resultados. */
    Optional<Juego> buscarMasCortoDeCategoria(String categoria);

    /** Devuelve el resumen de categorias que alcanzan al menos el minimo de juegos indicado. */
    List<ResumenCategoria> buscarCategoriasConMinimoDeJuegos(int minimo);
}
