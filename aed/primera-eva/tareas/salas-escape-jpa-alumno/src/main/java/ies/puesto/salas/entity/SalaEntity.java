package ies.puesto.salas.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "salas")
public class SalaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false, length = 120)
    private String nombre;

    @Column(name = "tematica", nullable = false, length = 60)
    private String tematica;

    @Column(name = "precio_centimos", nullable = false)
    private int precioCentimos;

    @Column(name = "min_jugadores", nullable = false)
    private int minJugadores;

    @Column(name = "max_jugadores", nullable = false)
    private int maxJugadores;

    @Column(name = "duracion_minutos", nullable = false)
    private int duracionMinutos;

    protected SalaEntity() {
    }

    public SalaEntity(String nombre, String tematica, int precioCentimos,
            int minJugadores, int maxJugadores, int duracionMinutos) {
        this.nombre = nombre;
        this.tematica = tematica;
        this.precioCentimos = precioCentimos;
        this.minJugadores = minJugadores;
        this.maxJugadores = maxJugadores;
        this.duracionMinutos = duracionMinutos;
    }

    public void actualizarDatos(String nombre, String tematica, int precioCentimos,
            int minJugadores, int maxJugadores, int duracionMinutos) {
        this.nombre = nombre;
        this.tematica = tematica;
        this.precioCentimos = precioCentimos;
        this.minJugadores = minJugadores;
        this.maxJugadores = maxJugadores;
        this.duracionMinutos = duracionMinutos;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getTematica() {
        return tematica;
    }

    public int getPrecioCentimos() {
        return precioCentimos;
    }

    public int getMinJugadores() {
        return minJugadores;
    }

    public int getMaxJugadores() {
        return maxJugadores;
    }

    public int getDuracionMinutos() {
        return duracionMinutos;
    }

    
}
