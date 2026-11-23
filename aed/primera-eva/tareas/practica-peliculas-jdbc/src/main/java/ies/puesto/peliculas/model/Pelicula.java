package ies.puesto.peliculas.model;

import java.util.Objects;

public class Pelicula {

    private final String identificador;
    private final String nombre;
    private final int anioLanzamiento;
    private final int minutosProyeccion;

    public Pelicula(String identificador, String nombre, int anioLanzamiento, int minutosProyeccion) {
        this.identificador = identificador;
        this.nombre = nombre;
        this.anioLanzamiento = anioLanzamiento;
        this.minutosProyeccion = minutosProyeccion;
    }

    public String getIdentificador() {
        return identificador;
    }

    public String getNombre() {
        return nombre;
    }

    public int getAnioLanzamiento() {
        return anioLanzamiento;
    }

    public int getMinutosProyeccion() {
        return minutosProyeccion;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Pelicula pelicula = (Pelicula) o;
        return anioLanzamiento == pelicula.anioLanzamiento &&
               minutosProyeccion == pelicula.minutosProyeccion &&
               Objects.equals(identificador, pelicula.identificador) &&
               Objects.equals(nombre, pelicula.nombre);
    }

    @Override
    public int hashCode() {
        return Objects.hash(identificador, nombre, anioLanzamiento, minutosProyeccion);
    }
}
