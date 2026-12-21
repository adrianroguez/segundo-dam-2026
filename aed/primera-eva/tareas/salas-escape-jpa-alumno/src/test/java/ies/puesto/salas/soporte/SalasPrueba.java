package ies.puesto.salas.soporte;

import ies.puesto.salas.model.DatosSala;
import ies.puesto.salas.model.Sala;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.core.io.ClassPathResource;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

public final class SalasPrueba {

    private SalasPrueba() {
    }

    public static DatosSala datosValidos() {
        return new DatosSala("El laboratorio secreto", "Ciencia ficción", 2375, 2, 7, 43);
    }

    public static Sala salaValido(long id) {
        return new Sala(id, "El laboratorio secreto", "Ciencia ficción", 2375, 2, 7, 43);
    }

    public static void comprobarCampos(Sala sala, long id, DatosSala datos) {
        assertThat(sala).isNotNull();
        assertThat(sala.getIdentificador()).isEqualTo(id);
        assertThat(sala.getTitulo()).isEqualTo(datos.nombreSolicitado());
        assertThat(sala.getTematicaDeEscape()).isEqualTo(datos.tematicaSolicitada());
        assertThat(sala.getCosteEnCentimos()).isEqualTo(datos.precioSolicitado());
        assertThat(sala.getJugadoresMinimos()).isEqualTo(datos.minJugadoresSolicitado());
        assertThat(sala.getJugadoresMaximos()).isEqualTo(datos.maxJugadoresSolicitado());
        assertThat(sala.getMinutosDeJuego()).isEqualTo(datos.duracionSolicitada());
    }

    public static String urlSqlite(Path archivo) {
        return "jdbc:sqlite:" + archivo.toAbsolutePath();
    }

    public static DriverManagerDataSource prepararBase(String url) {
        var dataSource = new DriverManagerDataSource(url);
        new ResourceDatabasePopulator(new ClassPathResource("salas-prueba.sql")).execute(dataSource);
        return dataSource;
    }
}
