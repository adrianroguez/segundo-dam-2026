package ies.puesto.juegos.controller.api;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record JuegoRequest(
        @Schema(description = "Nombre del juego", example = "Isla de Bruma", maxLength = 120)
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 120, message = "El nombre no puede superar 120 caracteres")
        String nombre,

        @Schema(description = "Categoria del juego", example = "Estrategia", maxLength = 60)
        @NotBlank(message = "La categoria es obligatoria")
        @Size(max = 60, message = "La categoria no puede superar 60 caracteres")
        String categoria,

        @Schema(description = "Precio en centimos", example = "3500", minimum = "0", maximum = "1000000")
        @NotNull(message = "El precio es obligatorio")
        @Min(value = 0, message = "El precio minimo es 0")
        @Max(value = 1_000_000, message = "El precio maximo es 1000000")
        Integer precioCentimos,

        @Schema(description = "Minimo de jugadores", example = "2", minimum = "1", maximum = "20")
        @NotNull(message = "El minimo de jugadores es obligatorio")
        @Min(value = 1, message = "El minimo de jugadores debe ser al menos 1")
        @Max(value = 20, message = "El minimo de jugadores no puede superar 20")
        Integer minJugadores,

        @Schema(description = "Maximo de jugadores", example = "4", minimum = "1", maximum = "20")
        @NotNull(message = "El maximo de jugadores es obligatorio")
        @Min(value = 1, message = "El maximo de jugadores debe ser al menos 1")
        @Max(value = 20, message = "El maximo de jugadores no puede superar 20")
        Integer maxJugadores,

        @Schema(description = "Duracion en minutos", example = "75", minimum = "1", maximum = "600")
        @NotNull(message = "La duracion es obligatoria")
        @Min(value = 1, message = "La duracion minima es 1 minuto")
        @Max(value = 600, message = "La duracion maxima es 600 minutos")
        Integer duracionMinutos) {

    @JsonIgnore
    @Schema(hidden = true)
    @AssertTrue(message = "El maximo de jugadores debe ser mayor o igual que el minimo")
    public boolean isRangoJugadoresValido() {
        return minJugadores == null || maxJugadores == null || maxJugadores >= minJugadores;
    }
}
