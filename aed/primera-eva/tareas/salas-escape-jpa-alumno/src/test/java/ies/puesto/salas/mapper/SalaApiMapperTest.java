package ies.puesto.salas.mapper;

import ies.puesto.salas.api.SalaRequest;
import ies.puesto.salas.api.SalaResponse;
import org.junit.jupiter.api.Test;

import static ies.puesto.salas.soporte.SalasPrueba.datosValidos;
import static ies.puesto.salas.soporte.SalasPrueba.salaValido;
import static org.assertj.core.api.Assertions.assertThat;

class SalaApiMapperTest {

    @Test
    void debeConvertirLosSeisCamposDeLaPeticion() {
        var request = new SalaRequest("El laboratorio secreto", "Ciencia ficción", 2375, 2, 7, 43);

        assertThat(SalaApiMapper.toDomain(request)).isEqualTo(datosValidos());
    }

    @Test
    void debeConservarLosSieteCamposEnLaRespuesta() {
        var esperado = new SalaResponse(84L, "El laboratorio secreto", "Ciencia ficción", 2375, 2, 7, 43);

        assertThat(SalaApiMapper.toApi(salaValido(84L))).isEqualTo(esperado);
    }
}
