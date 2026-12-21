package ies.puesto.salas.mapper;

import org.junit.jupiter.api.Test;

import static ies.puesto.salas.soporte.SalasPrueba.comprobarCampos;
import static ies.puesto.salas.soporte.SalasPrueba.datosValidos;

class SalaDominioMapperTest {

    @Test
    void debeConstruirElSalaConElIdGenerado() {
        var sala = SalaDominioMapper.aSala(84L, datosValidos());

        comprobarCampos(sala, 84L, datosValidos());
    }
}
