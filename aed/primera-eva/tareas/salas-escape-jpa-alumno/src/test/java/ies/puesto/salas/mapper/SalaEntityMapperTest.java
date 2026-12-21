package ies.puesto.salas.mapper;

import ies.puesto.salas.entity.SalaEntity;
import ies.puesto.salas.model.DatosSala;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static ies.puesto.salas.soporte.SalasPrueba.comprobarCampos;
import static ies.puesto.salas.soporte.SalasPrueba.datosValidos;
import static org.assertj.core.api.Assertions.assertThat;

class SalaEntityMapperTest {

    @Test
    void debeCrearUnaEntidadConLosSeisCamposYSinId() {
        var entidad = SalaEntityMapper.toEntity(datosValidos());

        assertThat(entidad.getId()).isNull();
        assertThat(entidad.getNombre()).isEqualTo("El laboratorio secreto");
        assertThat(entidad.getTematica()).isEqualTo("Ciencia ficción");
        assertThat(entidad.getPrecioCentimos()).isEqualTo(2375);
        assertThat(entidad.getMinJugadores()).isEqualTo(2);
        assertThat(entidad.getMaxJugadores()).isEqualTo(7);
        assertThat(entidad.getDuracionMinutos()).isEqualTo(43);
    }

    @Test
    void debeConservarLosSieteCamposAlConvertirAPojoDeDominio() {
        var entidad = new SalaEntity("El laboratorio secreto", "Ciencia ficción", 2375, 2, 7, 43);
        ReflectionTestUtils.setField(entidad, "id", 84L);

        comprobarCampos(SalaEntityMapper.toDomain(entidad), 84L, datosValidos());
    }

    @Test
    void debeActualizarLosSeisCamposSinTocarElId() {
        var entidad = new SalaEntity("El espejo maldito", "Terror", 830, 1, 4, 25);
        ReflectionTestUtils.setField(entidad, "id", 84L);
        DatosSala datosNuevos = datosValidos();

        SalaEntityMapper.actualizarEntidad(entidad, datosNuevos);

        comprobarCampos(SalaEntityMapper.toDomain(entidad), 84L, datosNuevos);
    }
}
