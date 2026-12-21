package ies.puesto.salas.model;

public class Sala {
    private final long identificador;
    private final String titulo;
    private final String tematicaDeEscape;
    private final int costeEnCentimos;
    private final int jugadoresMinimos;
    private final int jugadoresMaximos;
    private final int minutosDeJuego;

    public Sala(
            long identificador,
            String titulo,
            String tematicaDeEscape,
            int costeEnCentimos,
            int jugadoresMinimos,
            int jugadoresMaximos,
            int minutosDeJuego) {
        this.identificador = identificador;
        this.titulo = titulo;
        this.tematicaDeEscape = tematicaDeEscape;
        this.costeEnCentimos = costeEnCentimos;
        this.jugadoresMinimos = jugadoresMinimos;
        this.jugadoresMaximos = jugadoresMaximos;
        this.minutosDeJuego = minutosDeJuego;
    }

    public long getIdentificador() {
        return identificador;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getTematicaDeEscape() {
        return tematicaDeEscape;
    }

    public int getCosteEnCentimos() {
        return costeEnCentimos;
    }

    public int getJugadoresMinimos() {
        return jugadoresMinimos;
    }

    public int getJugadoresMaximos() {
        return jugadoresMaximos;
    }

    public int getMinutosDeJuego() {
        return minutosDeJuego;
    }

}
