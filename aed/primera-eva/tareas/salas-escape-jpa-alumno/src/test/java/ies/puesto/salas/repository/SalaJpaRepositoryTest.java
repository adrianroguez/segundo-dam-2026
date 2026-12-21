package ies.puesto.salas.repository;

import ies.puesto.salas.model.Sala;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Path;
import java.util.Map;

import static ies.puesto.salas.soporte.SalasPrueba.comprobarCampos;
import static ies.puesto.salas.soporte.SalasPrueba.datosValidos;
import static ies.puesto.salas.soporte.SalasPrueba.prepararBase;
import static ies.puesto.salas.soporte.SalasPrueba.urlSqlite;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(showSql = false)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(SalaJpaRepository.class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class SalaJpaRepositoryTest {

    @TempDir
    static Path directorio;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private SalaJpaRepository repository;

    @DynamicPropertySource
    static void usarSqliteTemporal(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", SalaJpaRepositoryTest::urlDePruebas);
    }

    @BeforeEach
    void restaurarBaseDePruebas() {
        prepararBase(urlDePruebas());
    }

    private static String urlDePruebas() {
        return urlSqlite(directorio.resolve("salas.sqlite3"));
    }

    @Test
    void debeListarPorIdAscendenteYDevolverListaVacia() {
        assertThat(repository.listar()).extracting(Sala::getIdentificador)
                .containsExactly(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L);

        jdbc.update("DELETE FROM salas");

        assertThat(repository.listar()).isEmpty();
    }

    @Test
    void debeRecuperarLosSieteCamposYDevolverOptionalVacio() {
        assertThat(repository.buscarPorId(3L)).hasValueSatisfying(sala -> {
            assertThat(sala.getIdentificador()).isEqualTo(3L);
            assertThat(sala.getTitulo()).isEqualTo("Expedición ártica");
            assertThat(sala.getTematicaDeEscape()).isEqualTo("Ciencia ficción");
            assertThat(sala.getCosteEnCentimos()).isEqualTo(2900);
            assertThat(sala.getJugadoresMinimos()).isEqualTo(1);
            assertThat(sala.getJugadoresMaximos()).isEqualTo(4);
            assertThat(sala.getMinutosDeJuego()).isEqualTo(45);
        });
        assertThat(repository.buscarPorId(9999L)).isEmpty();
    }

    @Test
    void debePersistirYDevolverElIdGenerado() {
        jdbc.update("UPDATE salas SET id = ? WHERE id = ?", 50L, 10L);

        long id = repository.crear(datosValidos());

        assertThat(id).isGreaterThan(50L);
        comprobarFilaGuardada(id);
        assertThat(numeroDeFilas()).isEqualTo(11);
    }

    @Test
    void debeActualizarLosSeisCamposSinCambiarElId() {
        var vecino = jdbc.queryForMap("SELECT * FROM salas WHERE id = 4");

        var resultado = repository.actualizar(3L, datosValidos());

        assertThat(resultado).hasValueSatisfying(sala -> comprobarCampos(sala, 3L, datosValidos()));
        comprobarFilaGuardada(3L);
        assertThat(jdbc.queryForMap("SELECT * FROM salas WHERE id = 4")).isEqualTo(vecino);
        assertThat(numeroDeFilas()).isEqualTo(10);
    }

    @Test
    void debeDevolverVacioAlActualizarUnIdAusenteSinInsertar() {
        assertThat(repository.actualizar(9999L, datosValidos())).isEmpty();

        assertThat(numeroDeFilas()).isEqualTo(10);
        assertThat(jdbc.queryForList("SELECT id FROM salas WHERE nombre = ?", "El laboratorio secreto")).isEmpty();
    }

    @Test
    void debeEliminarSoloElSalaIndicadoYDevolverFalseAlRepetir() {
        assertThat(repository.eliminar(3L)).isTrue();
        assertThat(jdbc.queryForList("SELECT id FROM salas WHERE id = 3")).isEmpty();
        assertThat(jdbc.queryForList("SELECT id FROM salas WHERE id = 4")).hasSize(1);
        assertThat(repository.eliminar(3L)).isFalse();
        assertThat(numeroDeFilas()).isEqualTo(9);
    }

    @Test
    void debeBuscarFragmentosLiteralesConMayusculasYTildes() {
        agregarSala(21, "Expedicion submarina", "Ciencia ficción", 100, 1, 4, 25);

        assertThat(repository.buscarPorNombre("Templo")).extracting(Sala::getIdentificador)
                .containsExactly(1L, 2L, 5L, 8L);
        assertThat(repository.buscarPorNombre("templo")).isEmpty();
        assertThat(repository.buscarPorNombre("pedición")).extracting(Sala::getIdentificador)
                .containsExactly(3L);
        assertThat(repository.buscarPorNombre("pedicion")).extracting(Sala::getIdentificador)
                .containsExactly(21L);
    }

    @Test
    void debeTratarPorcentajeYGuionBajoComoLiterales() {
        agregarSala(21, "Clave 100%_Oculta", "Espionaje", 100, 1, 4, 25);
        agregarSala(22, "Clave 100XA Oculta", "Espionaje", 100, 1, 4, 25);
        agregarSala(23, "L'enigma", "Espionaje", 100, 1, 4, 25);

        assertThat(repository.buscarPorNombre("%")).extracting(Sala::getIdentificador).containsExactly(21L);
        assertThat(repository.buscarPorNombre("_")).extracting(Sala::getIdentificador).containsExactly(21L);
        assertThat(repository.buscarPorNombre("'enigma")).extracting(Sala::getIdentificador)
                .containsExactly(23L);
    }

    @Test
    void debeIncluirElLimiteDeDuracionYDesempatarPorId() {
        agregarSala(21, "Variante", "arqueología", 100, 1, 4, 20);
        agregarSala(22, "Templo prolongado", "Arqueología", 100, 1, 4, 76);

        assertThat(repository.buscarPorTematicaYDuracion("Arqueología", 75))
                .extracting(Sala::getIdentificador).containsExactly(5L, 2L, 8L, 10L, 1L);
        assertThat(repository.buscarPorTematicaYDuracion("Fantasía", 60)).isEmpty();
    }

    @Test
    void debeElegirElMasBarataQueCumplaAmbasCotasYLaDuracion() {
        agregarSala(21, "Mínimo alto", "Espionaje", 1, 4, 6, 25);
        agregarSala(22, "Máximo bajo", "Espionaje", 2, 1, 2, 25);
        agregarSala(23, "Demasiado largo", "Espionaje", 3, 1, 4, 36);

        assertThat(repository.buscarMasBarataParaGrupo(3, 35))
                .hasValueSatisfying(sala -> assertThat(sala.getIdentificador()).isEqualTo(6L));
    }

    @Test
    void debeAceptarLosLimitesExactosYDevolverVacioSinCandidatos() {
        assertThat(repository.buscarMasBarataParaGrupo(6, 25))
                .hasValueSatisfying(sala -> assertThat(sala.getIdentificador()).isEqualTo(6L));
        assertThat(repository.buscarMasBarataParaGrupo(5, 24)).isEmpty();
    }

    @Test
    void debeExcluirElSalaMasBarataQueNoAdmiteAlGrupoYDesempatarPorId() {
        assertThat(repository.buscarMasBarataParaGrupo(6, 60))
                .hasValueSatisfying(sala -> assertThat(sala.getIdentificador()).isEqualTo(2L));
    }

    private void comprobarFilaGuardada(long id) {
        assertThat(jdbc.queryForMap("SELECT * FROM salas WHERE id = ?", id))
                .containsAllEntriesOf(Map.of(
                        "nombre", "El laboratorio secreto",
                        "tematica", "Ciencia ficción",
                        "precio_centimos", 2375,
                        "min_jugadores", 2,
                        "max_jugadores", 7,
                        "duracion_minutos", 43
                ));
    }

    private int numeroDeFilas() {
        return jdbc.queryForObject("SELECT count(*) FROM salas", Integer.class);
    }

    private void agregarSala(long id, String nombre, String tematica, int precio,
                              int minimo, int maximo, int duracion) {
        jdbc.update("""
                INSERT INTO salas
                (id, nombre, tematica, precio_centimos, min_jugadores, max_jugadores, duracion_minutos)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """, id, nombre, tematica, precio, minimo, maximo, duracion);
    }
}
