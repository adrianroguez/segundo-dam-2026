package ies.puesto.salas.api;

public record SalaResponse(
                long id,
                String nombre,
                String tematica,
                int precioCentimos,
                int minJugadores,
                int maxJugadores,
                int duracionMinutos) {
}
