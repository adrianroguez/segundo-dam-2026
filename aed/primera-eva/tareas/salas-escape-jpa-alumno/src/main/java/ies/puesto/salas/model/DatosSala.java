package ies.puesto.salas.model;

public record DatosSala(
                String nombreSolicitado,
                String tematicaSolicitada,
                int precioSolicitado,
                int minJugadoresSolicitado,
                int maxJugadoresSolicitado,
                int duracionSolicitada) {
}
