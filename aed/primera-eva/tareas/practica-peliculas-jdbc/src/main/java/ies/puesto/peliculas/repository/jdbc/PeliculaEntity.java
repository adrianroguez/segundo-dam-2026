package ies.puesto.peliculas.repository.jdbc;

import java.util.Objects;

class PeliculaEntity {

    private final String codigoFila;
    private final String tituloFila;
    private final int anioFila;
    private final int minutosFila;

    PeliculaEntity(String codigoFila, String tituloFila, int anioFila, int minutosFila) {
        this.codigoFila = codigoFila;
        this.tituloFila = tituloFila;
        this.anioFila = anioFila;
        this.minutosFila = minutosFila;
    }

    String getCodigoFila() {
        return codigoFila;
    }

    String getTituloFila() {
        return tituloFila;
    }

    int getAnioFila() {
        return anioFila;
    }

    int getMinutosFila() {
        return minutosFila;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PeliculaEntity that = (PeliculaEntity) o;
        return anioFila == that.anioFila &&
                minutosFila == that.minutosFila &&
                Objects.equals(codigoFila, that.codigoFila) &&
                Objects.equals(tituloFila, that.tituloFila);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigoFila, tituloFila, anioFila, minutosFila);
    }
}
