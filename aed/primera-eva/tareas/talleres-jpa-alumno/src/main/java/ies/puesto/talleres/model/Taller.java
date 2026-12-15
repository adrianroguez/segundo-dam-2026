package ies.puesto.talleres.model;

public class Taller {
    private final long identificador;
    private final String titulo;
    private final String categoriaCultural;
    private final int costeEnCentimos;
    private final int participantesMinimos;
    private final int participantesMaximos;
    private final int minutosDeSesion;

    public Taller(
            long identificador,
            String titulo,
            String categoriaCultural,
            int costeEnCentimos,
            int participantesMinimos,
            int participantesMaximos,
            int minutosDeSesion) {
        this.identificador = identificador;
        this.titulo = titulo;
        this.categoriaCultural = categoriaCultural;
        this.costeEnCentimos = costeEnCentimos;
        this.participantesMinimos = participantesMinimos;
        this.participantesMaximos = participantesMaximos;
        this.minutosDeSesion = minutosDeSesion;
    }

    public long getIdentificador() {
        return identificador;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getCategoriaCultural() {
        return categoriaCultural;
    }

    public int getCosteEnCentimos() {
        return costeEnCentimos;
    }

    public int getParticipantesMinimos() {
        return participantesMinimos;
    }

    public int getParticipantesMaximos() {
        return participantesMaximos;
    }

    public int getMinutosDeSesion() {
        return minutosDeSesion;
    }
}
